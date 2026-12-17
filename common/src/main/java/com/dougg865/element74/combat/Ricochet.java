package com.dougg865.element74.combat;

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

/** Disparo que toca una ficha: salta a otra ficha o al enemigo más cercano, con más fuerza. */
public final class Ricochet {
    private static final double RANGE = 24;
    private static final float BOOST = 1.5F;
    private static final float MAX_POWER = 4;

    private Ricochet() {}

    public static boolean redirect(OwnedProjectile shot, Vec3 from, Vec3 to) {
        if (shot.ownerId() == null) return false;
        for (TokenEntity token : shot.level().getEntitiesOfClass(TokenEntity.class, new AABB(from, to).inflate(1),
                t -> t.isAlive() && t.isOwnedBy(shot.ownerId()))) {
            AABB box = token.getBoundingBox().inflate(0.35);
            if (!box.contains(from) && box.clip(from, to).isEmpty()) continue;
            Vec3 center = token.getBoundingBox().getCenter();
            Entity target = nextTarget(shot, token, center);
            if (target == null) continue;

            double speed = shot.getDeltaMovement().length();
            shot.setPos(center);
            shot.setDeltaMovement(target.getBoundingBox().getCenter().subtract(center).normalize().scale(speed));
            shot.hasImpulse = true;
            shot.power = Math.min(MAX_POWER, shot.power * BOOST);
            token.spend();
            if (++shot.tokenHits >= 3) Feats.award(shot.getOwner(), Feats.CAROM);
            return true;
        }
        return false;
    }

    private static Entity nextTarget(OwnedProjectile shot, TokenEntity used, Vec3 center) {
        AABB area = new AABB(center, center).inflate(RANGE);
        Stream<? extends Entity> tokens = shot.level().getEntitiesOfClass(TokenEntity.class, area,
                t -> t != used && t.isAlive() && t.isOwnedBy(shot.ownerId())).stream();
        Entity token = nearest(shot, center, tokens);
        if (token != null) return token;
        return nearestEnemy(shot, center);
    }

    public static LivingEntity nearestEnemy(OwnedProjectile shot, Vec3 center) {
        AABB area = new AABB(center, center).inflate(RANGE);
        return (LivingEntity) nearest(shot, center, shot.level().getEntitiesOfClass(LivingEntity.class, area, e -> isEnemy(shot, e)).stream());
    }

    private static Entity nearest(OwnedProjectile shot, Vec3 center, Stream<? extends Entity> options) {
        return options.filter(e -> e.distanceToSqr(center) <= RANGE * RANGE && shot.isClear(center, e.getBoundingBox().getCenter()))
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(center))).orElse(null);
    }

    /** No apunta a mascotas, aldeanos ni animales: solo a lo hostil y a jugadores con PvP. */
    private static boolean isEnemy(OwnedProjectile shot, LivingEntity e) {
        if (!e.isAlive() || e.isSpectator() || shot.isOwnedBy(e.getUUID())) return false;
        if (e instanceof Player player) return !player.isCreative() && shot.getOwner() instanceof Player owner && owner.canHarmPlayer(player);
        return e instanceof Enemy || e instanceof Mob mob && mob.getTarget() != null && shot.isOwnedBy(mob.getTarget().getUUID());
    }
}
