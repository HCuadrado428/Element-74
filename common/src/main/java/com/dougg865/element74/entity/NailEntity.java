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

    private BlockPos stuckIn;
    private int stuckTicks;
    private boolean conductive;
    private boolean fiery;

    public NailEntity(EntityType<? extends NailEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(STUCK, false);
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
        if (isStuck()) {
            if (level().isClientSide) return;
            boolean gone = stuckIn == null || level().getBlockState(stuckIn).getCollisionShape(level(), stuckIn).isEmpty();
            if (gone) dropAsItem();
            else if (++stuckTicks > STUCK_TICKS) discard();
            else pickUpNearby();
            return;
        }
        if (steer()) faceMotion();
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
        if (power == 1) setDeltaMovement(getDeltaMovement().add(0, -GRAVITY, 0));
        faceMotion();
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
