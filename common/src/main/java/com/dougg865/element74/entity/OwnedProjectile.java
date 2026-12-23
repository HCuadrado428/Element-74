package com.dougg865.element74.entity;

import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/** Proyectil que recuerda a su dueño aunque esté lejos y que puede volver a ser objeto. */
public abstract class OwnedProjectile extends Entity implements TraceableEntity {
    private static final double PICK_UP_RANGE = 2;
    private static final int SEEK_TICKS = 40;
    private static final float RETURN_POWER = 1.5F;

    private UUID ownerId;
    /** Falso si se lanzó en creativo: no devuelve objeto. */
    protected boolean recoverable = true;
    /** Multiplicador de daño; sube al rebotar en monedas. */
    public float power = 1;
    public int tokenHits;

    /** Desviado por una moneda: persigue a su objetivo, se mueva lo que se mueva. */
    private Entity seeking;
    private int seekTicks;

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

    /** Verdadero si va por el aire y un puñetazo de otro lo puede devolver. */
    protected boolean isInFlight() {
        return false;
    }

    public final boolean canBeReturnedBy(Player player) {
        return isAlive() && isInFlight() && !isOwnedBy(player.getUUID());
    }

    /** Un puñetazo lo devuelve: pasa a ser de quien lo golpea, sale recto hacia su mira y pega más. */
    public void returnBy(Player player) {
        setOwner(player);
        seek(null);
        power *= RETURN_POWER;
        tickCount = 0;
        setPos(player.getEyePosition().add(player.getLookAngle().scale(0.8)));
        relaunch(player.getLookAngle());
    }

    protected void relaunch(Vec3 direction) {
        setDeltaMovement(direction.normalize());
    }

    /** Quieto en el borde de un escudo que lo ha parado: no se mueve ni caduca. */
    public boolean heldByShield;

    public void seek(Entity target) {
        seeking = target;
        seekTicks = SEEK_TICKS;
    }

    protected Entity seeking() {
        return seeking;
    }

    /** Corrige el rumbo hacia el objetivo. Falso si no persigue a nadie. */
    protected boolean steer() {
        if (seeking == null) return false;
        if (!seeking.isAlive() || seeking.level() != level() || --seekTicks < 0) {
            seeking = null;
            return false;
        }
        Vec3 path = seeking.getBoundingBox().getCenter().subtract(position());
        if (path.lengthSqr() < 0.01) return false;
        setDeltaMovement(path.normalize().scale(getDeltaMovement().length()));
        hasImpulse = true;
        return true;
    }

    public UUID ownerId() {
        return ownerId;
    }

    public boolean isOwnedBy(UUID id) {
        return ownerId != null && ownerId.equals(id);
    }

    protected BlockHitResult clip(Vec3 from, Vec3 to) {
        return level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
    }

    public boolean isClear(Vec3 from, Vec3 to) {
        return clip(from, to).getType() == HitResult.Type.MISS;
    }

    protected abstract Item asItem();

    public void dropAsItem() {
        if (level().isClientSide || isRemoved()) return;
        if (recoverable) spawnAtLocation(asItem());
        discard();
    }

    /** El cliente recibe quién es el dueño, para marcarle lo suyo. */
    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity tracker) {
        Entity owner = getOwner();
        return new ClientboundAddEntityPacket(this, tracker, owner == null ? 0 : owner.getId());
    }

    /** Color del contorno. */
    @Override
    public int getTeamColor() {
        return 0xF08A32;
    }

    @Override
    public void recreateFromPacket(ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        if (level().getEntity(packet.getData()) instanceof Player owner) ownerId = owner.getUUID();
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

    /** Clavado, lo recoge su dueño con pasar cerca: no hace falta pisarlo justo. */
    protected void pickUpNearby() {
        if (tickCount % 4 != 0 || !(getOwner() instanceof Player owner) || owner.isSpectator() || !owner.isAlive()) return;
        if (owner.getBoundingBox().inflate(PICK_UP_RANGE).contains(position())) playerTouch(owner);
    }
}
