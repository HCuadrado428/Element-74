package com.dougg865.element74.combat;

import net.minecraft.world.entity.EquipmentSlot;
import com.dougg865.element74.registry.ModEnchantments;
import com.dougg865.element74.Config;
import com.dougg865.element74.Feats;
import com.dougg865.element74.network.ImpactPayload;
import com.dougg865.element74.registry.ModDamage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Caída en picado con la mochila: onda al tocar el suelo, más fuerte cuanto más alto empezó. */
public final class GroundSlam {
    private static final double MIN_HEIGHT = 2;
    private static final double FULL_HEIGHT = 20;

    private GroundSlam() {}

    public static void land(ServerPlayer player, double height) {
        if (height < MIN_HEIGHT) return;
        float power = (float) Math.min(1, height / FULL_HEIGHT);
        int crater = ModEnchantments.level(player.level(), ModEnchantments.CRATER, player.getItemBySlot(EquipmentSlot.CHEST));
        double radius = 3 + 3 * power + crater;
        ServerLevel level = player.serverLevel();
        Config config = Config.get();
        float damage = config.slamMinDamage + (config.slamMaxDamage - config.slamMinDamage) * power;
        damage *= 1 + 0.15F * crater;
        int hits = 0;
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius, 1.5, radius),
                e -> e != player && !Friendly.isPetOf(player.getUUID(), e) && e.isAlive() && e.isPickable() && e.distanceToSqr(player) <= radius * radius)) {
            double near = 1 - 0.5 * Math.sqrt(target.distanceToSqr(player)) / radius;
            if (!target.hurt(ModDamage.source(level, ModDamage.SLAM, player, player), (float) (damage * near))) continue;
            hits++;
            Vec3 out = new Vec3(target.getX() - player.getX(), 0, target.getZ() - player.getZ());
            out = out.lengthSqr() < 0.01 ? Vec3.ZERO : out.normalize().scale(0.35);
            double grip = Math.max(0, 1 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
            target.setDeltaMovement(new Vec3(out.x, 0.45 + 0.45 * power, out.z).scale(grip));
            target.hurtMarked = true;
        }
        if (hits >= 3 && power >= 0.5F) Feats.award(player, Feats.METEOR);

        BlockPos ground = BlockPos.containing(player.getX(), player.getY() - 0.2, player.getZ());
        BlockState state = level.getBlockState(ground);
        for (int i = 0; i < 24; i++) {
            double angle = i * Math.PI / 12;
            double x = player.getX() + Math.cos(angle) * radius * 0.6;
            double z = player.getZ() + Math.sin(angle) * radius * 0.6;
            if (!state.isAir()) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), x, player.getY() + 0.1, z, 4, 0.2, 0.1, 0.2, 0.15);
            level.sendParticles(ParticleTypes.CLOUD, x, player.getY() + 0.1, z, 0, Math.cos(angle), 0.1, Math.sin(angle), 0.25 + 0.2 * power);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.6F + power, 1.5F - 0.6F * power);
        level.playSound(null, player.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.4F, 0.5F);
        ImpactPayload.send(player, 0.6F + 0.8F * power);
    }
}
