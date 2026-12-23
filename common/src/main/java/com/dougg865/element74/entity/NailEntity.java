package com.dougg865.element74.entity;

import com.dougg865.element74.registry.ModSounds;
import com.dougg865.element74.registry.ModEnchantments;
import net.minecraft.core.particles.ParticleTypes;
import com.dougg865.element74.combat.Friendly;
import com.dougg865.element74.Config;
import com.dougg865.element74.combat.NailPins;
import com.dougg865.element74.combat.Ricochet;
import com.dougg865.element74.registry.ModDamage;
import com.dougg865.element74.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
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

/** Clavo: rápido, se queda en los bloques y al tercer impacto clava al enemigo en el sitio. */
public class NailEntity extends OwnedProjectile {
    public static final double SPEED = 3;
    private static final double GRAVITY = 0.02;
    private static final int STUCK_TICKS = 1200;
    private static final int FLY_TICKS = 100;
    private static final EntityDataAccessor<Boolean> STUCK = SynchedEntityData.defineId(NailEntity.class, EntityDataSerializers.BOOLEAN);
    /** Mina que lo ha atrapado, o -1. */
    private static final EntityDataAccessor<Integer> MINE = SynchedEntityData.defineId(NailEntity.class, EntityDataSerializers.INT);
    /** Alcance del imán de una mina sobre un clavo que pasa. */
    public static final double MAGNET_RANGE = 5;
    public static final int SPIN_TICKS = 30;
    private static final double SPIN_SPEED = 1.4;
    private static final double SPIN_RADIUS = 1.6;

    private BlockPos stuckIn;
    private int stuckTicks;
    private boolean conductive;
    private boolean fiery;
    /** Cada clavo solo se deja atrapar una vez. */
    private boolean pulled;
    private int spinTicks;

    public NailEntity(EntityType<? extends NailEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(STUCK, false);
        builder.define(MINE, -1);
    }

    @Override
    protected Item asItem() {
        return ModItems.NAIL;
    }

    public void shootFrom(Player player, boolean recoverable) {
        setOwner(player);
        this.recoverable = recoverable;
        setPos(player.getX(), player.getEyeY() - 0.15, player.getZ());
        launch(player.getLookAngle().add(random.nextGaussian() * 0.012, random.nextGaussian() * 0.012, random.nextGaussian() * 0.012));
        Ricochet.aimAtCoin(this, player);
    }

    public void applyEnchantments(ItemStack gun) {
        conductive = ModEnchantments.has(level(), ModEnchantments.CONDUCTOR, gun);
        fiery = ModEnchantments.has(level(), ModEnchantments.RED_HOT, gun);
    }

    public void launch(Vec3 direction) {
        setDeltaMovement(direction.normalize().scale(SPEED));
        faceMotion();
        hasImpulse = true;
    }

    private void faceMotion() {
        Vec3 v = getDeltaMovement();
        if (v.lengthSqr() < 1.0E-4) return;
        setYRot((float) Math.toDegrees(Math.atan2(v.x, v.z)));
        setXRot((float) Math.toDegrees(Math.atan2(v.y, v.horizontalDistance())));
    }

    public boolean isStuck() {
        return entityData.get(STUCK);
    }

    @Override
    protected boolean isInFlight() {
        return !isStuck();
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
            if (level().isClientSide) return;
            boolean gone = stuckIn == null || level().getBlockState(stuckIn).getCollisionShape(level(), stuckIn).isEmpty();
            if (gone) dropAsItem();
            else if (++stuckTicks > STUCK_TICKS) discard();
            else pickUpNearby();
            return;
        }
        if (steer()) faceMotion();
        else if (!level().isClientSide && !pulled) pull();
        if (spin()) faceMotion();
        Vec3 from = position();
        BlockHitResult hit = clip(from, from.add(getDeltaMovement()));
        boolean blocked = hit.getType() != HitResult.Type.MISS;
        Vec3 to = hit.getLocation();
        if (level().isClientSide) {
            // Estela, para seguirlos con la vista.
            Vec3 middle = from.add(to).scale(0.5);
            level().addParticle(ParticleTypes.CRIT, middle.x, middle.y, middle.z, 0, 0, 0);
        } else {
            if (tickCount > FLY_TICKS) {
                dropAsItem();
                return;
            }
            if (Ricochet.redirect(this, from, to)) {
                faceMotion();
                return;
            }
            if (hitEntity(from, to)) {
                discard();
                return;
            }
        }
        setPos(to);
        if (blocked) {
            if (!level().isClientSide) {
                stuckIn = hit.getBlockPos();
                // Asoma del bloque: se ve mejor y toma la luz de fuera.
                setPos(to.subtract(getDeltaMovement().normalize().scale(0.2)));
                entityData.set(STUCK, true);
                playSound(ModSounds.NAIL_HIT, 0.4F, 0.9F + random.nextFloat() * 0.2F);
            }
            setDeltaMovement(Vec3.ZERO);
            return;
        }
        if (power == 1 && spinner() == null) setDeltaMovement(getDeltaMovement().add(0, -GRAVITY, 0));
        faceMotion();
    }

    public StickyMineEntity spinner() {
        int id = entityData.get(MINE);
        return id >= 0 && level().getEntity(id) instanceof StickyMineEntity mine && mine.isAlive() ? mine : null;
    }

    /** Una mina tuya cerca lo atrapa: el clavo se tuerce hacia ella y la rodea un momento. */
    private void pull() {
        if (ownerId() == null) return;
        StickyMineEntity best = null;
        for (StickyMineEntity mine : level().getEntitiesOfClass(StickyMineEntity.class, getBoundingBox().inflate(MAGNET_RANGE),
                m -> m.isAttached() && !m.isHidden() && m.isOwnedBy(ownerId()) && m.position().closerThan(position(), MAGNET_RANGE) && isClear(position(), spinCenter(m)))) {
            if (best == null || mine.distanceToSqr(this) < best.distanceToSqr(this)) best = mine;
        }
        if (best == null) return;
        pulled = true;
        spinTicks = 0;
        entityData.set(MINE, best.getId());
    }

    private static Vec3 spinCenter(StickyMineEntity mine) {
        LivingEntity host = mine.host();
        return host != null ? host.getBoundingBox().getCenter() : mine.center().add(Vec3.atLowerCornerOf(mine.face().getNormal()).scale(0.6));
    }

    /** Da vueltas a la mina. Al acabar sale por la tangente, como de una honda. */
    private boolean spin() {
        StickyMineEntity mine = spinner();
        if (mine == null) return false;
        if (++spinTicks > SPIN_TICKS) {
            entityData.set(MINE, -1);
            launch(getDeltaMovement());
            tickCount = 0;
            return false;
        }
        Vec3 center = spinCenter(mine);
        LivingEntity host = mine.host();
        Vec3 normal = host != null ? new Vec3(0, 1, 0) : Vec3.atLowerCornerOf(mine.face().getNormal());
        Vec3 offset = position().subtract(center);
        Vec3 flat = offset.subtract(normal.scale(offset.dot(normal)));
        if (flat.lengthSqr() < 1.0E-4) flat = normal.cross(new Vec3(1, 0, 0)).lengthSqr() > 0.1 ? normal.cross(new Vec3(1, 0, 0)) : normal.cross(new Vec3(0, 0, 1));
        double radius = host != null ? host.getBbWidth() / 2 + 0.5 : SPIN_RADIUS;
        double now = flat.length();
        double next = now + (radius - now) * 0.35;
        Vec3 spoke = flat.normalize();
        Vec3 side = normal.cross(spoke);
        // Gira siempre hacia el lado al que ya iba: entra en la órbita sin dar media vuelta.
        if (getDeltaMovement().dot(side) < 0) side = side.scale(-1);
        double turn = SPIN_SPEED / Math.max(0.5, next);
        Vec3 target = center.add(spoke.scale(next * Math.cos(turn))).add(side.scale(next * Math.sin(turn)));
        setDeltaMovement(target.subtract(position()));
        return true;
    }

    private boolean hitEntity(Vec3 from, Vec3 to) {
        LivingEntity first = null;
        double best = Double.MAX_VALUE;
        for (LivingEntity target : level().getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(1), e -> e.isAlive() && e.isPickable() && !isOwnedBy(e.getUUID()) && !Friendly.isPetOf(ownerId(), e))) {
            AABB box = target.getBoundingBox().inflate(0.15);
            Vec3 contact = box.contains(from) ? from : box.clip(from, to).orElse(null);
            if (contact != null && contact.distanceToSqr(from) < best) {
                best = contact.distanceToSqr(from);
                first = target;
            }
        }
        if (first == null) return false;
        if (first.hurt(ModDamage.source(level(), ModDamage.NAIL, this, getOwner()), Config.get().nailDamage * power)) {
            if (fiery) first.igniteForSeconds(3);
            NailPins.hit(first, conductive);
        }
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
        if (stuckIn != null) tag.putLong("StuckIn", stuckIn.asLong());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        stuckTicks = tag.getInt("StuckTicks");
        if (tag.contains("StuckIn")) {
            stuckIn = BlockPos.of(tag.getLong("StuckIn"));
            entityData.set(STUCK, true);
        }
    }
}
