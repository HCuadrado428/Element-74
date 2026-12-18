package com.dougg865.element74.combat;

import com.dougg865.element74.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Humo y estruendo de las minas. Si estallan cientos a la vez, junta los de las que están pegadas para no tumbar a nadie los fotogramas. */
public final class BlastEffects {
    private static final int MAX_SMOKES = 60;
    private static final int MAX_SOUNDS = 8;
    private static final double SMOKE_SPACING = 3;
    private static final double SOUND_SPACING = 12;
    private static final List<Vec3> SMOKES = new ArrayList<>();
    private static final List<Vec3> SOUNDS = new ArrayList<>();
    private static ServerLevel lastLevel;
    private static long lastTick;

    private BlastEffects() {}

    public static void show(ServerLevel level, Vec3 at) {
        if (level != lastLevel || level.getGameTime() != lastTick) {
            lastLevel = level;
            lastTick = level.getGameTime();
            SMOKES.clear();
            SOUNDS.clear();
        }
        if (fits(SMOKES, at, MAX_SMOKES, SMOKE_SPACING)) level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, at.x, at.y, at.z, 1, 0, 0, 0, 0);
        if (fits(SOUNDS, at, MAX_SOUNDS, SOUND_SPACING)) {
            level.playSound(null, at.x, at.y, at.z, ModSounds.MINE_EXPLODE, SoundSource.PLAYERS, 3, 0.95F + level.random.nextFloat() * 0.1F);
        }
    }

    private static boolean fits(List<Vec3> shown, Vec3 at, int max, double spacing) {
        if (shown.size() >= max) return false;
        for (Vec3 other : shown) if (other.distanceToSqr(at) < spacing * spacing) return false;
        shown.add(at);
        return true;
    }
}
