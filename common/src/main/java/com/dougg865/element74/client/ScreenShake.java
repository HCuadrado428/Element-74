package com.dougg865.element74.client;

import net.minecraft.client.Minecraft;

/** Sacudida corta de cámara. Respeta el ajuste de accesibilidad "Inclinación al recibir daño". */
public final class ScreenShake {
    private static final int TICKS = 7;
    private static int left;
    private static float strength;

    private ScreenShake() {}

    public static void start(float amount) {
        strength = active() ? Math.max(strength, amount) : amount;
        left = TICKS;
    }

    static void tick() {
        if (left > 0) left--;
    }

    public static boolean active() {
        return left > 0;
    }

    public static float yaw(float partialTick) {
        return wave(partialTick, 2.9F, 0);
    }

    public static float pitch(float partialTick) {
        return wave(partialTick, 3.7F, 1.3F);
    }

    private static float wave(float partialTick, float speed, float phase) {
        float time = Math.max(0, left - partialTick);
        float fade = time / TICKS;
        return (float) Math.sin(time * speed + phase) * fade * fade * strength * 3.5F * Minecraft.getInstance().options.damageTiltStrength().get().floatValue();
    }
}
