package com.dougg865.element74.entity;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.particles.ParticleTypes;
import com.dougg865.element74.registry.ModEffects;
import com.dougg865.element74.combat.Friendly;
import com.dougg865.element74.Feats;
import com.dougg865.element74.Element74;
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
    /** Con cabeza de persona, para que encaje. */
    private static final TagKey<EntityType<?>> FITS = TagKey.create(Registries.ENTITY_TYPE, Element74.id("fits_in_tube"));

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

    /** Si le da en la cabeza y no lleva nada puesto, se le queda encajado. */
    private boolean onHead(LivingEntity target, Vec3 motion) {
        if (!target.isAlive() || !target.getType().is(FITS) || !target.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) return false;
        AABB box = target.getBoundingBox();
        double neck = target.getEyeY() - target.getBbHeight() * 0.15;
        AABB head = new AABB(box.minX, neck, box.minZ, box.maxX, box.maxY, box.maxZ).inflate(0.2);
        if (!head.contains(position()) && head.clip(position().subtract(motion), position().add(motion)).isEmpty()) return false;
        target.setItemSlot(EquipmentSlot.HEAD, new ItemStack(asItem()));
        if (target instanceof Mob mob) mob.setGuaranteedDrop(EquipmentSlot.HEAD);
        int ticks = Config.get().tubeOnHeadSeconds * 20;
        target.addEffect(new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.TUBED), ticks));
        if (target instanceof Player) target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, ticks, 0, false, false));
        Feats.award(getOwner(), Feats.NEW_HAT);
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 motion = getDeltaMovement();
        BlockHitResult hit = clip(position(), position().add(motion));
        setPos(hit.getLocation());
        if (level() instanceof ServerLevel server) {
            for (LivingEntity target : server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().expandTowards(motion).inflate(0.1), e -> e.isAlive() && e.isPickable() && !isOwnedBy(e.getUUID()) && !Friendly.isPetOf(ownerId(), e))) {
                target.hurt(ModDamage.source(server, ModDamage.TUBE, this, getOwner()), Config.get().tubeDamage);
                playSound(ModSounds.TUBE_BONK, 1, 0.9F + random.nextFloat() * 0.2F);
                server.sendParticles(ParticleTypes.CRIT, getX(), getY(), getZ(), 14, 0.2, 0.2, 0.2, 0.5);
                if (onHead(target, motion)) {
                    discard();
                    return;
                }
                // Rebota hacia arriba antes de caer.
                ItemEntity item = recoverable ? spawnAtLocation(asItem()) : null;
                if (item != null) item.setDeltaMovement(-motion.x * 0.2, 0.35, -motion.z * 0.2);
                discard();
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
