package com.dougg865.element74.client;

import net.minecraft.util.Mth;

/** Giro de la sierra. */
public final class BladeSpin {
    /**
     * Grados por tick. Los dientes se repiten cada 30 grados: si entre dos fotogramas gira cerca de eso o de la mitad,
     * parece parado o que va hacia atrás. Con 22 se ve girar bien desde unos 30 fotogramas por segundo.
     */
    public static final float SPEED = 22;
    private static final float ACCELERATION = 0.2F;
    private static float speed;
    private static float angle;
    private static float lastAngle;

    private BladeSpin() {}

    /** Sierra en mano: arranca al pulsar y se frena poco a poco al soltar. */
    static void tick(boolean running) {
        speed = Mth.lerp(ACCELERATION, speed, running ? SPEED : 0);
        if (speed < 0.1F) speed = 0;
        if (angle >= 360) angle -= 360;
        lastAngle = angle;
        angle += speed;
    }

    public static float inHand(float partialTick) {
        return Mth.lerp(partialTick, lastAngle, angle);
    }
}
