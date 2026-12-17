package com.dougg865.element74.registry;

import com.dougg865.element74.effect.HungEffect;
import com.dougg865.element74.effect.NailedEffect;
import net.minecraft.world.effect.MobEffect;

public final class ModEffects {
    public static final MobEffect NAILED = new NailedEffect();

    public static final MobEffect HUNG = new HungEffect();

    private ModEffects() {}

    public static void register(Registrar<MobEffect> r) {
        r.register("nailed", NAILED);
        r.register("hung", HUNG);
    }
}
