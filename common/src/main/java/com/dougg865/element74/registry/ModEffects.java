package com.dougg865.element74.registry;

import com.dougg865.element74.effect.TubedEffect;
import com.dougg865.element74.effect.NapalmEffect;
import com.dougg865.element74.effect.GassedEffect;
import com.dougg865.element74.effect.HungEffect;
import com.dougg865.element74.effect.NailedEffect;
import net.minecraft.world.effect.MobEffect;

public final class ModEffects {
    public static final MobEffect NAILED = new NailedEffect();

    public static final MobEffect HUNG = new HungEffect();
    public static final MobEffect GASSED = new GassedEffect();
    public static final MobEffect NAPALM = new NapalmEffect();
    public static final MobEffect TUBED = new TubedEffect();

    private ModEffects() {}

    public static void register(Registrar<MobEffect> r) {
        r.register("nailed", NAILED);
        r.register("hung", HUNG);
        r.register("gassed", GASSED);
        r.register("napalm", NAPALM);
        r.register("tubed", TUBED);
    }
}
