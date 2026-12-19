package com.dougg865.element74.client;

import net.minecraft.util.Mth;

/** Cuánto llevan desplegado la mina y el emisor que se están dibujando. En la mano y en el inventario, del todo. */
public final class Unfold {
    public static float legs = 1;
    public static float prongs = 1;
    public static float core = 1;
    public static float coreSpin;

    private Unfold() {}

    static void reset() {
        legs = prongs = core = 1;
        coreSpin = 0;
    }

    /** Se pasa un poco y vuelve, como un muelle. */
    static float spring(float t) {
        t = Mth.clamp(t, 0, 1) - 1;
        return 1 + t * t * (2.7F * t + 1.7F);
    }
}
