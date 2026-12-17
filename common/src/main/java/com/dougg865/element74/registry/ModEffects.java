package com.dougg865.element74.registry;

import com.dougg865.element74.effect.NailedEffect;
import net.minecraft.world.effect.MobEffect;

public final class ModEffects {
    public static final MobEffect NAILED = new NailedEffect();

    private ModEffects() {}

    public static void register(Registrar<MobEffect> r) {
        r.register("nailed", NAILED);
    }
}
