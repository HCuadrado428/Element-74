package com.dougg865.element74.entity;

import com.dougg865.element74.Config;
import com.dougg865.element74.combat.Friendly;
import com.dougg865.element74.network.ImpactPayload;
import com.dougg865.element74.registry.ModDamage;
import com.dougg865.element74.registry.ModEntities;
import com.dougg865.element74.registry.ModItems;
import com.dougg865.element74.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** El cohete de los lanzadores desechables. Lo que hace al llegar depende de la carga. */
public class RocketEntity extends OwnedProjectile {
    public enum Load {NAPALM, FOAM}

    private static final double SPEED = 1.7;
    private static final double GRAVITY = 0.02;
    private static final int FLY_TICKS = 80;
    private static final EntityDataAccessor<Byte> LOAD = SynchedEntityData.defineId(RocketEntity.class, EntityDataSerializers.BYTE);

    public RocketEntity(EntityType<? extends RocketEntity> type, Level level) {
        super(type, level);
        recoverable = false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(LOAD, (byte) 0);
    }

    @Override
    protected Item asItem() {
        return ModItems.TUBE_PART;
    }

    public Load load() {
        return Load.values()[entityData.get(LOAD)];
    }

    public void shootFrom(Player player, Load load) {
        setOwner(player);
        entityData.set(LOAD, (byte) load.ordinal());
        Vec3 look = player.getLookAngle();
        setPos(player.getEyePosition().add(look.scale(0.8)).subtract(0, 0.15, 0));
        launch(look);
    }

    public void launch(Vec3 direction) {
        setDeltaMovement(direction.normalize().scale(SPEED));
        face();
        hasImpulse = true;
    }

    private void face() {
        Vec3 v = getDeltaMovement();
        setYRot((float) Math.toDegrees(Math.atan2(v.x, v.z)));
        setXRot((float) Math.toDegrees(Math.atan2(v.y, v.horizontalDistance())));
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 from = position();
        BlockHitResult hit = clip(from, from.add(getDeltaMovement()));
        Vec3 to = hit.getLocation();
        if (level() instanceof ServerLevel server) {
            LivingEntity target = firstHit(from, to);
            if (target != null) {
                setPos(target.getBoundingBox().getCenter());
                target.hurt(ModDamage.source(server, load() == Load.NAPALM ? ModDamage.NAPALM : ModDamage.FOAM, this, getOwner()), load() == Load.NAPALM ? Config.get().napalmDamage : Config.get().foamDamage);
                if (load() == Load.NAPALM) NapalmGlobEntity.stickTo(target);
                burst(server, getDeltaMovement().normalize().scale(-1), position());
                return;
            }
            if (hit.getType() != HitResult.Type.MISS || tickCount > FLY_TICKS) {
                Vec3 normal = hit.getType() == HitResult.Type.MISS ? new Vec3(0, 1, 0) : Vec3.atLowerCornerOf(hit.getDirection().getNormal());
                burst(server, normal, to.add(normal.scale(0.3)));
                return;
            }
        } else if (tickCount > 2) {
            for (int i = 0; i < 3; i++) {
                Vec3 at = from.lerp(to, i / 3.0);
                level().addParticle(load() == Load.NAPALM ? ParticleTypes.FLAME : ParticleTypes.CLOUD, at.x, at.y, at.z, 0, 0, 0);
                level().addParticle(ParticleTypes.SMOKE, at.x, at.y, at.z, 0, 0.02, 0);
            }
        }
        setPos(to);
        setDeltaMovement(getDeltaMovement().add(0, -GRAVITY, 0));
        face();
    }

    private LivingEntity firstHit(Vec3 from, Vec3 to) {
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
        return first;
    }

    private void burst(ServerLevel server, Vec3 normal, Vec3 at) {
        discard();
        if (load() == Load.FOAM) {
            FoamBlobEntity.burst(server, at.add(normal.scale(0.9)), at, getOwner());
            return;
        }
        server.sendParticles(ParticleTypes.LAVA, at.x, at.y, at.z, 30, 0.4, 0.4, 0.4, 0);
        server.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y, at.z, 3, 0.6, 0.6, 0.6, 0);
        server.playSound(null, at.x, at.y, at.z, ModSounds.NAPALM_BURST, getSoundSource(), 3, 1);
        Vec3 forward = getDeltaMovement().normalize();
        // La mitad sigue un poco hacia donde iba el cohete, sin meterse en la pared.
        Vec3 slide = forward.subtract(normal.scale(forward.dot(normal))).scale(0.18);
        for (int i = 0; i < Config.get().napalmGlobs; i++) {
            Vec3 spread = new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()).normalize().scale(0.16 + random.nextDouble() * 0.28);
            double in = spread.dot(normal);
            if (in < 0) spread = spread.subtract(normal.scale(2 * in));
            NapalmGlobEntity glob = new NapalmGlobEntity(ModEntities.NAPALM_GLOB, server);
            glob.setOwner(getOwner());
            glob.setPos(at);
            glob.setDeltaMovement(spread.add(slide).add(normal.scale(0.08)).add(0, 0.12, 0));
            server.addFreshEntity(glob);
        }
        GasCloudEntity.igniteNear(server, at, 2);
        for (ServerPlayer player : server.getPlayers(p -> p.position().closerThan(at, 8))) ImpactPayload.send(player, 0.4F);
    }
}
