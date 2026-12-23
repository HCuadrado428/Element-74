package com.dougg865.element74.entity;

import com.dougg865.element74.Config;
import com.dougg865.element74.block.NapalmFireBlock;
import com.dougg865.element74.combat.Friendly;
import com.dougg865.element74.registry.ModBlocks;
import com.dougg865.element74.registry.ModDamage;
import com.dougg865.element74.registry.ModEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Gota de napalm: donde cae, se queda ardiendo. Suelo, pared, techo o persona. */
public class NapalmGlobEntity extends OwnedProjectile implements ItemSupplier {
    private static final double GRAVITY = 0.04;
    private static final int MAX_TICKS = 120;
    /** Recién salida no se pega a quien acaba de recibir el cohete. */
    private static final int GRACE = 3;

    public NapalmGlobEntity(EntityType<? extends NapalmGlobEntity> type, Level level) {
        super(type, level);
        recoverable = false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    protected Item asItem() {
        return Items.FIRE_CHARGE;
    }

    @Override
    public ItemStack getItem() {
        return new ItemStack(Items.FIRE_CHARGE);
    }

    static void stickTo(LivingEntity target) {
        if (target.fireImmune() || target instanceof Player player && player.getAbilities().invulnerable) return;
        target.igniteForSeconds(4);
        target.addEffect(new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.NAPALM), Config.get().napalmStickSeconds * 20));
    }

    @Override
    protected void relaunch(Vec3 direction) {
        setDeltaMovement(direction.normalize().scale(1.2));
    }

    @Override
    public void tick() {
        super.tick();
        if (heldByShield) return;
        Vec3 motion = getDeltaMovement();
        BlockHitResult hit = clip(position(), position().add(motion));
        if (level() instanceof ServerLevel server) {
            if (isInWater() || tickCount > MAX_TICKS) {
                server.sendParticles(ParticleTypes.SMOKE, getX(), getY(), getZ(), 4, 0.1, 0.1, 0.1, 0.02);
                discard();
                return;
            }
            if (tickCount > GRACE) {
                for (LivingEntity target : server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().expandTowards(motion).inflate(0.15), e -> e.isAlive() && !e.isSpectator() && !Friendly.isPetOf(ownerId(), e))) {
                    target.hurt(ModDamage.source(server, ModDamage.NAPALM, this, getOwner()), 2);
                    stickTo(target);
                    discard();
                    return;
                }
            }
            if (hit.getType() != HitResult.Type.MISS) {
                splash(server, hit);
                discard();
                return;
            }
        } else {
            level().addParticle(ParticleTypes.FLAME, getX(), getY(), getZ(), 0, 0, 0);
        }
        setPos(hit.getLocation());
        setDeltaMovement(motion.x * 0.98, motion.y - GRAVITY, motion.z * 0.98);
    }

    private void splash(ServerLevel server, BlockHitResult hit) {
        Direction side = hit.getDirection().getOpposite();
        BlockPos pos = hit.getBlockPos().relative(hit.getDirection());
        NapalmFireBlock.place(server, pos, side, ModBlocks.NAPALM_FIRE);
        // Salpica a una de las casillas de al lado.
        Direction next = Direction.getRandom(random);
        if (next.getAxis() != side.getAxis()) NapalmFireBlock.place(server, pos.relative(next), side, ModBlocks.NAPALM_FIRE);
    }
}
