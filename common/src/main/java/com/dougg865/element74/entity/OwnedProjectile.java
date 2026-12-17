package com.dougg865.element74.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

import java.util.UUID;

/** Proyectil que recuerda a su dueño aunque esté lejos y que puede volver a ser objeto. */
public abstract class OwnedProjectile extends Entity implements TraceableEntity {
    private UUID ownerId;
    /** Falso si se lanzó en creativo: no devuelve objeto. */
    protected boolean recoverable = true;

    protected OwnedProjectile(EntityType<? extends OwnedProjectile> type, Level level) {
        super(type, level);
    }

    public void setOwner(Entity owner) {
        ownerId = owner == null ? null : owner.getUUID();
    }

    /** Solo en el servidor. Null si el dueño no está en esta dimensión. */
    @Override
    public Entity getOwner() {
        return ownerId != null && level() instanceof ServerLevel server ? server.getEntity(ownerId) : null;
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
    public void recreateFromPacket(ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        setDeltaMovement(packet.getXa(), packet.getYa(), packet.getZa());
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (ownerId != null) tag.putUUID("Owner", ownerId);
        tag.putBoolean("Recoverable", recoverable);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        ownerId = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        recoverable = tag.getBoolean("Recoverable");
    }
}
