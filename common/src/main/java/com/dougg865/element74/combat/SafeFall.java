package com.dougg865.element74.combat;

import net.minecraft.world.entity.LivingEntity;

import java.util.Map;
import java.util.WeakHashMap;

/** Altura desde la que empieza a contar el daño de la próxima caída. Se gasta al tocar el suelo. */
public final class SafeFall {
    private static final Map<LivingEntity, Double> FROM = new WeakHashMap<>();

    private SafeFall() {}

    public static void from(LivingEntity entity, double height) {
        FROM.put(entity, height);
    }

    public static void clear(LivingEntity entity) {
        FROM.remove(entity);
    }

    public static float limit(LivingEntity entity, float distance) {
        Double from = FROM.remove(entity);
        return from == null ? distance : (float) Math.min(distance, Math.max(0, from - entity.getY()));
    }
}
