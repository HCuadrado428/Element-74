package com.dougg865.element74.client;

import com.dougg865.element74.entity.GasCloudEntity;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

/** Humo amarillento que aparece, se queda flotando y se deshace. */
public class GasParticle extends TextureSheetParticle {
    private static final float OPACITY = 0.5F;

    private GasParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
        super(level, x, y, z);
        pickSprite(sprites);
        float shade = 0.8F + random.nextFloat() * 0.25F;
        setColor(0.78F * shade, 0.8F * shade, 0.3F * shade);
        setAlpha(0);
        quadSize = 0.6F + random.nextFloat() * 0.45F;
        lifetime = 35 + random.nextInt(25);
        xd = (random.nextDouble() - 0.5) * 0.02;
        yd = 0;
        zd = (random.nextDouble() - 0.5) * 0.02;
        hasPhysics = false;
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        if (age++ >= lifetime || GasCloudEntity.burntAway(level, x, y, z)) {
            remove();
            return;
        }
        move(xd, yd, zd);
        setAlpha(OPACITY * Math.min(1, Math.min(age / 8F, (lifetime - age) / 14F)));
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
            return new GasParticle(level, x, y, z, sprites);
        }
    }
}
