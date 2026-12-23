package com.dougg865.element74.combat;

import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;
import com.dougg865.element74.Feats;
import com.dougg865.element74.entity.OwnedProjectile;
import com.dougg865.element74.entity.TokenEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.stream.Stream;

/** Disparo que toca una moneda: salta a otra moneda o al enemigo más cercano, con más fuerza. */
public final class Ricochet {
    private static final double RANGE = 24;
    private static final float BOOST = 2;
    private static final float MAX_POWER = 8;

    /** Lo que se perdona al apuntar a una moneda, en grados. */
    private static final double AIM_ASSIST = 7;
    private static final double AIM_RANGE = 40;

    private Ricochet() {}

    /** Al disparar con una moneda tuya cerca de la mira, el tiro va derecho a ella. */
    public static void aimAtCoin(OwnedProjectile shot, Player shooter) {
        Vec3 eye = shooter.getEyePosition();
        Vec3 look = shooter.getLookAngle();
        double best = Math.cos(Math.toRadians(AIM_ASSIST));
        TokenEntity aimed = null;
        for (TokenEntity token : shooter.level().getEntitiesOfClass(TokenEntity.class, shooter.getBoundingBox().inflate(AIM_RANGE), t -> t.isAlive() && t.isOwnedBy(shooter.getUUID()))) {
            Vec3 to = token.getBoundingBox().getCenter().subtract(eye);
            double dot = to.normalize().dot(look);
            if (dot <= best || to.lengthSqr() > AIM_RANGE * AIM_RANGE || !shot.isClear(eye, token.getBoundingBox().getCenter())) continue;
            best = dot;
            aimed = token;
        }
        if (aimed == null) return;
        shot.setDeltaMovement(aimed.getBoundingBox().getCenter().subtract(shot.position()).normalize().scale(shot.getDeltaMovement().length()));
        shot.seek(aimed);
    }

    public static boolean redirect(OwnedProjectile shot, Vec3 from, Vec3 to) {
        if (shot.ownerId() == null) return false;
        for (TokenEntity token : shot.level().getEntitiesOfClass(TokenEntity.class, new AABB(from, to).inflate(1), t -> t.relays(shot))) {
            AABB box = token.getBoundingBox().inflate(0.8);
            if (!box.contains(from) && box.clip(from, to).isEmpty()) continue;
            Vec3 center = token.getBoundingBox().getCenter();
            Entity target = nextTarget(shot, token, center);
            Vec3 way = target == null ? stray(shot) : target.getBoundingBox().getCenter().subtract(center).normalize();

            double speed = shot.getDeltaMovement().length();
            shot.setPos(center);
            shot.setDeltaMovement(way.scale(speed));
            shot.hasImpulse = true;
            shot.power = Math.min(MAX_POWER, shot.power * BOOST);
            shot.tokenHits++;
            shot.seek(target);
            token.onRelay(shot);
            if (target != null) trail(shot, center, target.getBoundingBox().getCenter());
            if (shot.tokenHits >= 3) Feats.award(shot.getOwner(), Feats.CAROM);
            return true;
        }
        return false;
    }

    private static Entity nextTarget(OwnedProjectile shot, Entity used, Vec3 center) {
        AABB area = new AABB(center, center).inflate(RANGE);
        // Primero otra moneda en el aire, para encadenar.
        Entity token = nearest(shot, center, shot.level().getEntitiesOfClass(TokenEntity.class, area, t -> t != used && t.relays(shot)).stream());
        if (token != null) return token;
        Entity enemy = nearestEnemy(shot, center);
        if (enemy != null) return enemy;
        // Sin enemigos vale cualquier bicho que no sea de nadie.
        return nearest(shot, center, shot.level().getEntitiesOfClass(Mob.class, area, e -> isFairGame(shot, e)).stream());
    }

    public static LivingEntity nearestEnemy(OwnedProjectile shot, Vec3 center) {
        AABB area = new AABB(center, center).inflate(RANGE);
        return (LivingEntity) nearest(shot, center, shot.level().getEntitiesOfClass(LivingEntity.class, area, e -> isEnemy(shot, e)).stream());
    }

    private static Entity nearest(OwnedProjectile shot, Vec3 center, Stream<? extends Entity> options) {
        return options.filter(e -> e.distanceToSqr(center) <= RANGE * RANGE && shot.isClear(center, e.getBoundingBox().getCenter()))
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(center))).orElse(null);
    }

    private static boolean isFairGame(OwnedProjectile shot, Mob e) {
        return e.isAlive() && e.isPickable() && !e.hasCustomName() && !e.isLeashed() && !(e instanceof AbstractVillager) && !(e instanceof AbstractGolem)
                && !(e instanceof OwnableEntity pet && pet.getOwnerUUID() != null) && !Friendly.isPetOf(shot.ownerId(), e);
    }

    /** Sin nadie a quien dar, sale disparado hacia arriba, a cualquier lado. */
    private static Vec3 stray(OwnedProjectile shot) {
        double angle = shot.level().random.nextDouble() * Math.PI * 2;
        return new Vec3(Math.cos(angle) * 0.6, 0.8, Math.sin(angle) * 0.6);
    }

    private static void trail(OwnedProjectile shot, Vec3 from, Vec3 to) {
        if (!(shot.level() instanceof ServerLevel server)) return;
        int steps = (int) Math.min(40, from.distanceTo(to) * 2);
        for (int i = 1; i < steps; i++) {
            Vec3 at = from.lerp(to, (double) i / steps);
            server.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 1, 0, 0, 0, 0);
        }
    }

    /** No apunta a mascotas, aldeanos ni animales: solo a lo hostil y a jugadores con PvP. */
    private static boolean isEnemy(OwnedProjectile shot, LivingEntity e) {
        if (!e.isAlive() || e.isSpectator() || shot.isOwnedBy(e.getUUID())) return false;
        if (e instanceof Player player) return !player.isCreative() && shot.getOwner() instanceof Player owner && owner.canHarmPlayer(player);
        return e instanceof Enemy || e instanceof Mob mob && mob.getTarget() != null && shot.isOwnedBy(mob.getTarget().getUUID());
    }
}
