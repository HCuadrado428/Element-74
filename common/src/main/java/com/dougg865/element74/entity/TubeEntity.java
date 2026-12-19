package com.dougg865.element74.entity;

import com.dougg865.element74.Config;
import com.dougg865.element74.registry.ModDamage;
import com.dougg865.element74.registry.ModItems;
import com.dougg865.element74.registry.ModSounds;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Tubo vacío, a la cabeza. */
public class TubeEntity extends OwnedProjectile {
    private static final double SPEED = 1.1;
    private static final double GRAVITY = 0.05;

    public TubeEntity(EntityType<? extends TubeEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    protected Item asItem() {
        return ModItems.EMPTY_TUBE;
    }

    public void throwFrom(Player player, boolean recoverable) {
        setOwner(player);
        this.recoverable = recoverable;
        setPos(player.getX(), player.getEyeY() - 0.1, player.getZ());
        setYRot(player.getYRot());
        setDeltaMovement(player.getLookAngle().scale(SPEED).add(0, 0.08, 0));
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 motion = getDeltaMovement();
        BlockHitResult hit = clip(position(), position().add(motion));
        setPos(hit.getLocation());
        if (level() instanceof ServerLevel server) {
            for (LivingEntity target : server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().expandTowards(motion).inflate(0.1), e -> e.isAlive() && e.isPickable() && !isOwnedBy(e.getUUID()))) {
                target.hurt(ModDamage.source(server, ModDamage.TUBE, this, getOwner()), Config.get().tubeDamage);
                playSound(ModSounds.TUBE_BONK, 1, 1);
                dropAsItem();
                return;
            }
            if (hit.getType() != HitResult.Type.MISS || tickCount > 200) {
                dropAsItem();
                return;
            }
        }
        setDeltaMovement(motion.x * 0.98, motion.y - GRAVITY, motion.z * 0.98);
    }
}
