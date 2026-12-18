package com.dougg865.element74.combat;

import com.dougg865.element74.registry.ModSounds;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Holder;
import com.dougg865.element74.registry.ModEffects;
import com.dougg865.element74.network.ImpactPayload;
import com.dougg865.element74.Feats;
import com.dougg865.element74.Config;
import com.dougg865.element74.registry.ModDamage;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** Enemigos que vuelan por un puñetazo: vigila si se estampan contra una pared u otro enemigo. */
public final class LaunchedTargets {
    private static final int FLIGHT_TICKS = 20;
    private static final int HANG_TICKS = 50;

    private static final class Flight {
        int ticks;
        Vec3 velocity;
        long updated;
    }

    private static final Map<ServerPlayer, Map<LivingEntity, Flight>> FLIGHTS = new WeakHashMap<>();

    private LaunchedTargets() {}

    public static void launch(ServerPlayer puncher, LivingEntity target, Vec3 velocity) {
        Flight flight = new Flight();
        flight.velocity = velocity;
        flight.updated = puncher.level().getGameTime();
        FLIGHTS.computeIfAbsent(puncher, p -> new HashMap<>()).put(target, flight);
    }

    public static void tick(ServerPlayer puncher) {
        Map<LivingEntity, Flight> flights = FLIGHTS.get(puncher);
        if (flights == null) return;
        long now = puncher.level().getGameTime();
        for (Iterator<Map.Entry<LivingEntity, Flight>> it = flights.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<LivingEntity, Flight> entry = it.next();
            Flight flight = entry.getValue();
            if (flight.updated == now) continue;
            flight.updated = now;
            LivingEntity target = entry.getKey();
            if (target.isRemoved() || target.isDeadOrDying() || target.level() != puncher.level() || ++flight.ticks > FLIGHT_TICKS || collide(puncher, target, flight)) it.remove();
        }
        if (flights.isEmpty()) FLIGHTS.remove(puncher);
    }

    private static boolean collide(ServerPlayer puncher, LivingEntity target, Flight flight) {
        if (flight.ticks < 2) return false;
        ServerLevel level = puncher.serverLevel();
        if (target.horizontalCollision) {
            target.hurt(ModDamage.source(level, ModDamage.GAUNTLET, puncher, puncher), Config.get().gauntletWallDamage);
            impact(level, target);
            if (target.isOnFire()) HotArmor.splash(puncher, target);
            ImpactPayload.send(puncher, 0.5F);
            if (target.isAlive() && target.hasEffect(holder(ModEffects.NAILED))) {
                target.setDeltaMovement(Vec3.ZERO);
                target.hurtMarked = true;
                target.addEffect(new MobEffectInstance(holder(ModEffects.HUNG), HANG_TICKS, target.getEffect(holder(ModEffects.NAILED)).getAmplifier()));
                Feats.award(puncher, Feats.WALL_ART);
            }
            return true;
        }
        List<LivingEntity> others = level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(0.3),
                e -> e != target && e != puncher && !Friendly.isPetOf(puncher.getUUID(), e) && e.isAlive() && e.isPickable());
        if (others.isEmpty()) return false;
        LivingEntity other = others.get(0);
        target.hurt(ModDamage.source(level, ModDamage.GAUNTLET, puncher, puncher), Config.get().gauntletBowlingDamage);
        other.hurt(ModDamage.source(level, ModDamage.GAUNTLET, puncher, puncher), Config.get().gauntletBowlingDamage);
        other.setDeltaMovement(flight.velocity.scale(0.8));
        other.hurtMarked = true;
        impact(level, other);
        ImpactPayload.send(puncher, 0.5F);
        Feats.award(puncher, Feats.STRIKE);
        return true;
    }

    private static Holder<MobEffect> holder(MobEffect effect) {
        return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect);
    }

    private static void impact(ServerLevel level, LivingEntity at) {
        Vec3 c = at.getBoundingBox().getCenter();
        level.sendParticles(ParticleTypes.CRIT, c.x, c.y, c.z, 20, 0.3, 0.3, 0.3, 0.5);
        level.playSound(null, c.x, c.y, c.z, ModSounds.GAUNTLET_HIT, SoundSource.PLAYERS, 1, 0.8F);
    }
}
