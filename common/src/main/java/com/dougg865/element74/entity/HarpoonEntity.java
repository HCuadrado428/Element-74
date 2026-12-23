package com.dougg865.element74.entity;

import com.dougg865.element74.combat.Ricochet;
import com.dougg865.element74.Config;
import com.dougg865.element74.combat.Friendly;
import com.dougg865.element74.combat.NailPins;
import com.dougg865.element74.registry.ModDamage;
import com.dougg865.element74.registry.ModEffects;
import com.dougg865.element74.registry.ModItems;
import com.dougg865.element74.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Arpón: se lleva por delante al primero que pilla hasta clavarlo en algo, y ahí suelta el gas. */
public class HarpoonEntity extends OwnedProjectile {
    public static final double SPEED = 2.6;
    private static final double CARRY_SPEED = 1.5;
    private static final double GRAVITY = 0.03;
    private static final int FLY_TICKS = 100;
    private static final int CARRY_TICKS = 14;
    private static final int STUCK_TICKS = 6000;
    private static final int PIN_TICKS = 60;
    /** Más ancho que esto no hay quien lo mueva. */
    private static final float HEAVY = 1.9F;
    private static final byte FLYING = 0, CARRYING = 1, STUCK = 2;
    private static final EntityDataAccessor<Byte> STATE = SynchedEntityData.defineId(HarpoonEntity.class, EntityDataSerializers.BYTE);

    /** Golpes que admite antes de no dar más de sí. */
    private static final int MAX_DRIVES = 3;
    private static final double DRIVE_DEPTH = 0.12;
    private LivingEntity carried;
    /** A quien tiene clavado en la pared. */
    private LivingEntity pinned;
    private int drives;
    private Vec3 heading = Vec3.ZERO;
    private int carryTicks;
    private BlockPos stuckIn;
    private int stuckTicks;
    private boolean spent;

    public HarpoonEntity(EntityType<? extends HarpoonEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(STATE, FLYING);
    }

    @Override
    protected Item asItem() {
        return ModItems.HARPOON;
    }

    public void shootFrom(Player player, boolean recoverable) {
        setOwner(player);
        this.recoverable = recoverable;
        setPos(player.getX(), player.getEyeY() - 0.2, player.getZ());
        launch(player.getLookAngle());
        Ricochet.aimAtCoin(this, player);
    }

    public void launch(Vec3 direction) {
        setDeltaMovement(direction.normalize().scale(SPEED));
        face(getDeltaMovement());
        hasImpulse = true;
    }

    private void face(Vec3 v) {
        if (v.lengthSqr() < 1.0E-4) return;
        setYRot((float) Math.toDegrees(Math.atan2(v.x, v.z)));
        setXRot((float) Math.toDegrees(Math.atan2(v.y, v.horizontalDistance())));
    }

    public boolean isStuck() {
        return entityData.get(STATE) == STUCK;
    }

    public boolean isCarrying() {
        return entityData.get(STATE) == CARRYING;
    }

    @Override
    protected boolean isInFlight() {
        return !isStuck() && !isCarrying();
    }

    @Override
    protected void relaunch(Vec3 direction) {
        launch(direction);
    }

    @Override
    public void tick() {
        super.tick();
        if (heldByShield) return;
        if (isStuck()) {
            if (!level().isClientSide) stayStuck();
            return;
        }
        if (isCarrying()) {
            if (!level().isClientSide) carry();
            return;
        }
        if (steer()) face(getDeltaMovement());
        Vec3 from = position();
        BlockHitResult hit = clip(from, from.add(getDeltaMovement()));
        Vec3 to = hit.getLocation();
        if (level().isClientSide) {
            Vec3 middle = from.lerp(to, 0.5);
            level().addParticle(ParticleTypes.CRIT, middle.x, middle.y, middle.z, 0, 0, 0);
        } else {
            if (tickCount > FLY_TICKS) {
                dropAsItem();
                return;
            }
            if (Ricochet.redirect(this, from, to)) {
                face(getDeltaMovement());
                return;
            }
            if (hitEntity(from, to)) return;
        }
        setPos(to);
        if (hit.getType() != HitResult.Type.MISS) {
            if (!level().isClientSide) stick(hit);
            setDeltaMovement(Vec3.ZERO);
            return;
        }
        if (power == 1) setDeltaMovement(getDeltaMovement().add(0, -GRAVITY, 0));
        face(getDeltaMovement());
    }

    private void stayStuck() {
        boolean gone = stuckIn == null || level().getBlockState(stuckIn).getCollisionShape(level(), stuckIn).isEmpty();
        if (gone || ++stuckTicks > STUCK_TICKS) dropAsItem();
        else pickUpNearby();
    }

    private void stick(BlockHitResult hit) {
        Vec3 direction = Vec3.directionFromRotation(-getXRot(), -getYRot());
        stuckIn = hit.getBlockPos();
        setPos(hit.getLocation().subtract(direction.scale(0.45)));
        entityData.set(STATE, STUCK);
        setDeltaMovement(Vec3.ZERO);
        playSound(ModSounds.HARPOON_HIT, 1.2F, 1);
        release(hit.getLocation().add(Vec3.atLowerCornerOf(hit.getDirection().getNormal()).scale(0.5)));
    }

    private void release(Vec3 at) {
        if (spent) return;
        spent = true;
        GasCloudEntity.release((ServerLevel) level(), at, getOwner());
    }

    private boolean hitEntity(Vec3 from, Vec3 to) {
        LivingEntity first = null;
        double best = Double.MAX_VALUE;
        for (LivingEntity target : level().getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(1), e -> e.isAlive() && e.isPickable() && !isOwnedBy(e.getUUID()) && !Friendly.isPetOf(ownerId(), e))) {
            AABB box = target.getBoundingBox().inflate(0.25);
            Vec3 contact = box.contains(from) ? from : box.clip(from, to).orElse(null);
            if (contact != null && contact.distanceToSqr(from) < best) {
                best = contact.distanceToSqr(from);
                first = target;
            }
        }
        if (first == null) return false;
        first.stopRiding();
        boolean hurt = first.hurt(ModDamage.source(level(), ModDamage.HARPOON, this, getOwner()), Config.get().harpoonDamage * power);
        playSound(ModSounds.HARPOON_PIN, 1.2F, 1);
        Vec3 center = first.getBoundingBox().getCenter();
        setPos(center);
        if (!hurt || !first.isAlive() || first.getBbWidth() > HEAVY || first.getType().is(NailPins.IMMUNE)) {
            release(center);
            dropAsItem();
            return true;
        }
        carried = first;
        heading = getDeltaMovement().normalize();
        setDeltaMovement(Vec3.ZERO);
        entityData.set(STATE, CARRYING);
        return true;
    }

    /** El enemigo va ensartado en la punta hasta que algo lo para. */
    private void carry() {
        if (carried == null || !carried.isAlive() || carried.level() != level()) {
            release(position());
            dropAsItem();
            return;
        }
        Vec3 center = carried.getBoundingBox().getCenter();
        setPos(center);
        double half = carried.getBbWidth() / 2;
        BlockHitResult wall = clip(center, center.add(heading.scale(half + 1)));
        boolean blocked = carryTicks > 0 && (wall.getType() != HitResult.Type.MISS || carried.horizontalCollision);
        if (blocked) {
            pin(wall.getType() != HitResult.Type.MISS ? wall : clip(center, center.add(heading.scale(half + 2))));
            return;
        }
        if (++carryTicks > CARRY_TICKS) {
            release(center);
            dropAsItem();
            return;
        }
        // Un pelín hacia arriba, para que no lo frenen los bordillos.
        carried.setDeltaMovement(heading.x * CARRY_SPEED, Math.max(heading.y * CARRY_SPEED, 0.08), heading.z * CARRY_SPEED);
        carried.hurtMarked = true;
        carried.resetFallDistance();
    }

    private void pin(BlockHitResult wall) {
        carried.setDeltaMovement(Vec3.ZERO);
        carried.hurtMarked = true;
        carried.invulnerableTime = 0;
        carried.hurt(ModDamage.source(level(), ModDamage.HARPOON, this, getOwner()), Config.get().harpoonWallDamage);
        carried.addEffect(new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.NAILED), PIN_TICKS));
        carried.addEffect(new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.HUNG), PIN_TICKS));
        if (wall.getType() == HitResult.Type.MISS) {
            release(position());
            dropAsItem();
        } else {
            stick(wall);
            pinned = carried;
        }
    }

    /** El arpón que tiene a alguien clavado, o null. */
    public static HarpoonEntity holding(LivingEntity target) {
        if (!target.hasEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.HUNG))) return null;
        for (HarpoonEntity harpoon : target.level().getEntitiesOfClass(HarpoonEntity.class, target.getBoundingBox().inflate(2), h -> h.isStuck() && h.pinned == target)) return harpoon;
        return null;
    }

    /** Un puñetazo al ensartado se lo hunde más: más daño y más rato colgado. Falso si ya no entra más. */
    public boolean drive(float charge) {
        if (drives >= MAX_DRIVES || !(level() instanceof ServerLevel server)) return false;
        drives++;
        setPos(position().add(Vec3.directionFromRotation(-getXRot(), -getYRot()).scale(DRIVE_DEPTH)));
        pinned.hurt(ModDamage.source(server, ModDamage.HARPOON, this, getOwner()), Config.get().harpoonWallDamage * (0.5F + 0.5F * charge));
        Vec3 at = pinned.getBoundingBox().getCenter();
        server.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 16, 0.2, 0.3, 0.2, 0.5);
        playSound(ModSounds.HARPOON_PIN, 1.3F, 0.8F - drives * 0.1F);
        if (!pinned.isAlive()) return true;
        pinned.addEffect(new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.NAILED), PIN_TICKS));
        pinned.addEffect(new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.HUNG), PIN_TICKS));
        return true;
    }

    @Override
    public void playerTouch(Player player) {
        if (level().isClientSide || !isStuck() || isRemoved()) return;
        if (!recoverable) {
            if (player.getAbilities().instabuild) discard();
        } else if (player.getInventory().add(new ItemStack(asItem()))) {
            player.take(this, 1);
            discard();
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("StuckTicks", stuckTicks);
        tag.putBoolean("Spent", spent);
        if (stuckIn != null) tag.putLong("StuckIn", stuckIn.asLong());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        stuckTicks = tag.getInt("StuckTicks");
        spent = tag.getBoolean("Spent");
        if (tag.contains("StuckIn")) {
            stuckIn = BlockPos.of(tag.getLong("StuckIn"));
            entityData.set(STATE, STUCK);
        }
    }
}
