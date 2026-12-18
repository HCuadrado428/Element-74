package com.dougg865.element74.combat;

import com.dougg865.element74.item.GauntletItem;
import com.dougg865.element74.network.FistPayload;
import com.dougg865.element74.registry.ModSounds;
import com.dougg865.element74.Config;
import com.dougg865.element74.Feats;
import com.dougg865.element74.network.ImpactPayload;
import com.dougg865.element74.registry.ModDamage;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/** Puñetazo justo después de un impulso de la mochila: sales disparado y te llevas por delante a quien pilles. */
public final class RocketPunch {
    private static final int DASH_TICKS = 9;
    private static final double SPEED = 1.7;
    private static final double REACH = 2.6;

    private static final class Dash {
        Vec3 direction;
        int ticks;
        long updated;
        final Set<LivingEntity> carried = new HashSet<>();
    }

    private static final Map<ServerPlayer, Dash> DASHES = new WeakHashMap<>();

    private RocketPunch() {}

    public static void start(ServerPlayer player) {
        Dash dash = new Dash();
        dash.direction = player.getLookAngle();
        dash.updated = player.level().getGameTime();
        DASHES.put(player, dash);
        push(player, dash.direction);
        player.level().playSound(null, player.blockPosition(), ModSounds.JET_DASH, SoundSource.PLAYERS, 1, 1);
        ImpactPayload.send(player, 0.4F);
        FistPayload.dash(player, !(player.getMainHandItem().getItem() instanceof GauntletItem), DASH_TICKS);
        sweep(player, dash);
    }

    public static boolean isDashing(ServerPlayer player) {
        return DASHES.containsKey(player);
    }

    private static void push(ServerPlayer player, Vec3 direction) {
        player.setDeltaMovement(direction.scale(SPEED));
        player.hurtMarked = true;
        player.resetFallDistance();
    }

    public static void tick(ServerPlayer player) {
        Dash dash = DASHES.get(player);
        long now = player.level().getGameTime();
        if (dash == null || dash.updated == now) return;
        dash.updated = now;
        if (++dash.ticks > DASH_TICKS || !player.isAlive()) {
            DASHES.remove(player);
            return;
        }
        player.resetFallDistance();
        player.serverLevel().sendParticles(ParticleTypes.FLAME, player.getX(), player.getY(0.5), player.getZ(), 4, 0.1, 0.2, 0.1, 0.02);
        sweep(player, dash);
    }

    private static void sweep(ServerPlayer player, Dash dash) {
        Vec3 from = player.getBoundingBox().getCenter();
        AABB area = new AABB(from, from.add(dash.direction.scale(REACH))).inflate(0.9);
        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class, area, e -> !Rivals.isFriend(player, e) && e.isAlive() && e.isPickable())) {
            if (dash.carried.contains(target) || !player.hasLineOfSight(target)) continue;
            if (!target.hurt(ModDamage.source(player.level(), ModDamage.GAUNTLET, player, player), Config.get().rocketPunchDamage)) continue;
            dash.carried.add(target);
            player.serverLevel().sendParticles(ParticleTypes.CRIT, target.getX(), target.getY(0.6), target.getZ(), 15, 0.2, 0.2, 0.2, 0.5);
            player.level().playSound(null, target.blockPosition(), ModSounds.GAUNTLET_HIT, SoundSource.PLAYERS, 1, 1.1F);
            ImpactPayload.send(player, 0.9F);
            Feats.award(player, Feats.ROCKET_PUNCH);
            LaunchedTargets.launch(player, target, dash.direction.scale(SPEED));
        }
        for (LivingEntity target : dash.carried) {
            double grip = Math.max(0, 1 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
            // Un poco más rápido que tú, para que vaya siempre por delante del puño.
            target.setDeltaMovement(dash.direction.scale(SPEED * 1.1 * grip).add(0, 0.08 * grip, 0));
            target.hurtMarked = true;
        }
    }
}
