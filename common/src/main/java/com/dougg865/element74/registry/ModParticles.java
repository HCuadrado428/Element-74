package com.dougg865.element74.registry;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;

public final class ModParticles {
    /** Se ve aunque las partículas estén al mínimo: hay que saber dónde está el gas. */
    public static final SimpleParticleType GAS = new SimpleParticleType(true) {};

    private ModParticles() {}

    public static void register(Registrar<ParticleType<?>> r) {
        r.register("gas", GAS);
    }
}
