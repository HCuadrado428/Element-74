package com.dougg865.element74.entity;

import com.dougg865.element74.registry.ModSounds;
import net.minecraft.world.phys.AABB;
import com.dougg865.element74.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Moneda en el aire: los disparos de su dueño rebotan en ella hacia un enemigo. */
public class TokenEntity extends OwnedProjectile implements Relay {
    private static final double GRAVITY = 0.025;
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
        // Sube poco y se queda delante, cerca de la mira. Lleva tu velocidad: corriendo no la adelantas.
        Vec3 own = player.getKnownMovement();
        setDeltaMovement(look.scale(0.42).add(own.x, 0.2 + Math.max(0, own.y) * 0.5, own.z));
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
    public void onRelay(OwnedProjectile shot) {
        if (level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 0.2, getZ(), 12, 0.1, 0.1, 0.1, 0.4);
            // Cada rebote de la cadena suena más agudo.
            playSound(ModSounds.RELAY, 1.2F, Math.min(1.8F, 1 + shot.tokenHits * 0.2F));
        }
        dropAsItem();
    }
}
