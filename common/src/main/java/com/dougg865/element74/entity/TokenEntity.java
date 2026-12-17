package com.dougg865.element74.entity;

import net.minecraft.world.phys.AABB;
import com.dougg865.element74.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Ficha en el aire: los clavos y discos de su dueño rebotan en ella hacia un enemigo. */
public class TokenEntity extends OwnedProjectile implements Relay {
    private static final double GRAVITY = 0.04;
    private static final int MAX_TICKS = 200;

    public TokenEntity(EntityType<? extends TokenEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    protected Item asItem() {
        return ModItems.WOLFRAM_TOKEN;
    }

    public void tossFrom(Player player, boolean recoverable) {
        setOwner(player);
        this.recoverable = recoverable;
        Vec3 look = player.getLookAngle();
        setPos(player.getX() + look.x * 0.5, player.getEyeY() - 0.2, player.getZ() + look.z * 0.5);
        setDeltaMovement(look.x * 0.3, 0.42 + Math.max(0, look.y) * 0.3, look.z * 0.3);
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 motion = getDeltaMovement();
        BlockHitResult hit = clip(position(), position().add(motion));
        if (hit.getType() != HitResult.Type.MISS || tickCount > MAX_TICKS) {
            dropAsItem();
            return;
        }
        setPos(position().add(motion));
        setDeltaMovement(motion.x * 0.98, motion.y - GRAVITY, motion.z * 0.98);
    }

    @Override
    public boolean relays(OwnedProjectile shot) {
        return isAlive() && isOwnedBy(shot.ownerId());
    }

    @Override
    public AABB relayBox() {
        return getBoundingBox();
    }

    /** Destello y al suelo, para recogerla. */
    @Override
    public void onRelay() {
        if (level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 0.2, getZ(), 12, 0.1, 0.1, 0.1, 0.4);
            playSound(SoundEvents.NOTE_BLOCK_BELL.value(), 1.2F, 1.8F);
        }
        dropAsItem();
    }
}
