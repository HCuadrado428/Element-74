package com.dougg865.element74.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

import java.util.UUID;

/** Proyectil que recuerda a su dueño aunque esté lejos y que puede volver a ser objeto. */
public abstract class OwnedProjectile extends Projectile {
    private UUID ownerId;
    /** Falso si se lanzó en creativo: no devuelve objeto. */
    protected boolean recoverable = true;

    protected OwnedProjectile(EntityType<? extends OwnedProjectile> type, Level level) {
        super(type, level);
    }

    @Override
    public void setOwner(Entity owner) {
        super.setOwner(owner);
        if (owner != null) ownerId = owner.getUUID();
    }

    public UUID ownerId() {
        return ownerId;
    }

    public boolean isOwnedBy(UUID id) {
        return ownerId != null && ownerId.equals(id);
    }

    protected abstract Item asItem();

    public void dropAsItem() {
        if (level().isClientSide || isRemoved()) return;
        if (recoverable) spawnAtLocation(asItem());
        discard();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (ownerId != null) tag.putUUID("E74Owner", ownerId);
        tag.putBoolean("Recoverable", recoverable);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        ownerId = tag.hasUUID("E74Owner") ? tag.getUUID("E74Owner") : null;
        recoverable = tag.getBoolean("Recoverable");
    }
}
