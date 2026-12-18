package com.dougg865.element74.client;

import com.dougg865.element74.entity.DroneEntity;
import com.dougg865.element74.entity.SawDiscEntity;
import com.dougg865.element74.entity.ShieldEntity;
import com.dougg865.element74.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/** Sonidos continuos: sierra en marcha, discos en el aire, escudo encendido, dron y planeo. */
public final class Hums {
    /** Si el motor de sonido no lo acepta (volumen a cero, sin canales), se vuelve a intentar pasado este tiempo. */
    private static final int RETRY = 20;
    private static final Map<Entity, Hum> ACTIVE = new HashMap<>();
    /** Otros jugadores que planean, y hasta cuándo vale el último aviso. */
    private static final Map<Integer, Long> GLIDERS = new HashMap<>();
    private static final int GLIDE_LASTS = 30;
    /** Lo mismo con la sierra. El aviso llega cada diez ticks. */
    private static final Map<Integer, Long> SAWS = new HashMap<>();
    private static final int SAW_LASTS = 14;
    private static final Map<Entity, Hum> MOTORS = new HashMap<>();
    private static int discs;
    private static long now;

    private Hums() {}

    static void tick(Minecraft mc) {
        now++;
        GLIDERS.values().removeIf(until -> until < now);
        SAWS.values().removeIf(until -> until < now);
        forget(mc, ACTIVE);
        forget(mc, MOTORS);
        if (!ClientConfig.get().hums) return;
        int flying = 0;
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity instanceof SawDiscEntity disc && !disc.isStuck()) flying++;
            if (!ACTIVE.containsKey(entity)) start(mc, ACTIVE, create(mc, entity));
            if (!MOTORS.containsKey(entity) && motor(entity) > 0) start(mc, MOTORS, new Saw(entity));
        }
        discs = flying;
    }

    private static void forget(Minecraft mc, Map<Entity, Hum> hums) {
        hums.values().removeIf(hum -> hum.entity.isRemoved() || hum.entity.level() != mc.level || hum.age > RETRY && !mc.getSoundManager().isActive(hum));
        hums.values().forEach(hum -> hum.age++);
    }

    private static void start(Minecraft mc, Map<Entity, Hum> hums, Hum hum) {
        if (hum == null) return;
        hums.put(hum.entity, hum);
        mc.getSoundManager().play(hum);
    }

    /** De 0 a 1, lo rápido que gira la sierra de un jugador. */
    private static float motor(Entity entity) {
        if (entity == Minecraft.getInstance().player) return BladeSpin.power();
        return SAWS.containsKey(entity.getId()) ? 1 : 0;
    }

    public static void setSawing(int player) {
        SAWS.put(player, now + SAW_LASTS);
    }

    private static Hum create(Minecraft mc, Entity entity) {
        if (entity instanceof SawDiscEntity disc) return disc.isStuck() ? null : new Disc(disc);
        if (entity instanceof ShieldEntity shield) return new Shield(shield);
        if (entity instanceof DroneEntity drone) return new Drone(drone);
        return isGliding(entity) ? new Glide(entity) : null;
    }

    private static boolean isGliding(Entity entity) {
        return entity == Minecraft.getInstance().player ? JetpackControls.isGliding() : GLIDERS.containsKey(entity.getId());
    }

    public static void setGliding(int player, boolean gliding) {
        if (gliding) GLIDERS.put(player, now + GLIDE_LASTS);
        else GLIDERS.remove(player);
    }

    /** Los que se oyen ahora mismo. */
    public static List<String> playing() {
        var sounds = Minecraft.getInstance().getSoundManager();
        return Stream.concat(ACTIVE.values().stream(), MOTORS.values().stream()).filter(sounds::isActive).map(hum -> hum.getLocation().getPath()).sorted().toList();
    }

    private abstract static class Hum extends AbstractTickableSoundInstance {
        private static final float EASE = 0.35F;
        /** El tono cambia más despacio que el volumen: si no, cada rebote de un disco suena a sirena. */
        private static final float TONE_EASE = 0.15F;
        /** Volumen general de todos los zumbidos. */
        private static final float LEVEL = 0.7F;
        final Entity entity;
        private Vec3 last;
        private double speed;
        private int age;

        Hum(SoundEvent sound, SoundSource source, Entity entity) {
            super(sound, source, SoundInstance.createUnseededRandom());
            this.entity = entity;
            looping = true;
            delay = 0;
            volume = 0;
            last = at();
            move(last);
        }

        abstract boolean running();

        abstract float loudness(double speed);

        abstract float tone(double speed);

        Vec3 at() {
            return entity.getBoundingBox().getCenter();
        }

        private void move(Vec3 to) {
            x = to.x;
            y = to.y;
            z = to.z;
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }

        @Override
        public void tick() {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || entity.isRemoved() || entity.level() != mc.level) {
                stop();
                return;
            }
            boolean on = running() && ClientConfig.get().hums;
            if (!on && volume < 0.01F) {
                stop();
                return;
            }
            Vec3 now = at();
            Vec3 velocity = now.subtract(last);
            last = now;
            move(now);
            speed = Mth.lerp(EASE, speed, velocity.length());
            volume = Mth.lerp(EASE, volume, on ? loudness(speed) * LEVEL : 0);
            // Efecto Doppler: más agudo si viene hacia ti, más grave si se aleja.
            Vec3 toEar = mc.player.getEyePosition().subtract(now);
            double distance = toEar.length();
            double closing = distance < 0.5 ? 0 : velocity.subtract(mc.player.position().subtract(mc.player.xo, mc.player.yo, mc.player.zo)).dot(toEar) / distance;
            float doppler = entity == mc.player ? 1 : (float) Mth.clamp(1 + closing * 0.1, 0.88, 1.14);
            pitch = Mth.lerp(TONE_EASE, pitch, Mth.clamp(tone(speed) * doppler, 0.5F, 2));
        }
    }

    /** Arranca, sube de vueltas y se para con la hoja. */
    private static final class Saw extends Hum {
        private Saw(Entity player) {
            super(ModSounds.SAW_SPIN, SoundSource.PLAYERS, player);
            pitch = 0.6F;
        }

        @Override
        boolean running() {
            return motor(entity) > 0.05F;
        }

        @Override
        float loudness(double speed) {
            return 0.35F + 0.5F * motor(entity);
        }

        @Override
        float tone(double speed) {
            return 0.6F + 0.45F * motor(entity);
        }
    }

    private static final class Disc extends Hum {
        private final SawDiscEntity disc;

        private Disc(SawDiscEntity disc) {
            super(ModSounds.SAW_FLY, SoundSource.PLAYERS, disc);
            this.disc = disc;
        }

        @Override
        boolean running() {
            return !disc.isStuck();
        }

        @Override
        float loudness(double speed) {
            // Con muchos a la vez, cada uno suena menos: se oye un enjambre y no un estruendo.
            return (disc.isOrbiting() ? 0.45F : 0.85F) / Mth.sqrt(Math.max(1, discs));
        }

        @Override
        float tone(double speed) {
            return (disc.isBig() ? 0.65F : 1) * (disc.isReturning() ? 1.2F : 1);
        }
    }

    private static final class Shield extends Hum {
        private final ShieldEntity shield;

        private Shield(ShieldEntity shield) {
            super(ModSounds.SHIELD_HUM, SoundSource.PLAYERS, shield);
            this.shield = shield;
        }

        @Override
        Vec3 at() {
            return ((ShieldEntity) entity).center();
        }

        @Override
        boolean running() {
            return true;
        }

        @Override
        float loudness(double speed) {
            // A punto de apagarse, falla.
            if (shield.isEnding() && shield.tickCount % 10 < 3) return 0.05F;
            return shield.isRolling() ? 0.7F : 0.4F;
        }

        @Override
        float tone(double speed) {
            return 0.75F + shield.health() * 0.25F + (shield.isRolling() ? 0.25F : 0);
        }
    }

    private static final class Drone extends Hum {
        private Drone(DroneEntity drone) {
            super(ModSounds.DRONE_HUM, SoundSource.PLAYERS, drone);
        }

        @Override
        boolean running() {
            return true;
        }

        @Override
        float loudness(double speed) {
            // Va siempre contigo: quieto casi no se oye.
            return 0.12F + (float) Math.min(0.3, speed * 0.6);
        }

        @Override
        float tone(double speed) {
            return 0.9F + (float) Math.min(0.5, speed * 0.7);
        }
    }

    private static final class Glide extends Hum {
        private Glide(Entity player) {
            super(ModSounds.JET_GLIDE, SoundSource.PLAYERS, player);
        }

        @Override
        boolean running() {
            return isGliding(entity);
        }

        @Override
        float loudness(double speed) {
            return 0.6F;
        }

        @Override
        float tone(double speed) {
            return 0.85F + (float) Math.min(0.4, speed * 0.5);
        }
    }
}
