package com.dougg865.element74;

import com.dougg865.element74.platform.Platform;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Ajustes del servidor, en config/element74.json. */
public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Config instance = new Config();
    /** Los de este ordenador, mientras se usan los de un servidor. */
    private static Config own;

    /** No tocar: sirve para actualizar los valores por defecto que cambian entre versiones. */
    public int version = 0;
    public float discDamage = 8;
    public float discOrbitDamage = 5;
    public float discGrindDamage = 6;
    /** Parte del daño que te hacen tus propios discos. 0 lo desactiva. */
    public float discSelfDamageFactor = 0.5F;
    public int discBounces = 5;
    public int maxDiscsPerPlayer = 12;
    public float nailDamage = 3;
    public float gauntletMinDamage = 5;
    public float gauntletMaxDamage = 12;
    public float gauntletWallDamage = 6;
    public float gauntletBowlingDamage = 6;
    public float mineDamage = 20;
    public float mineRadius = 4;
    public int maxMinesPerPlayer = 5;
    /** Parte del daño que te hace tu propia mina al saltar con ella. */
    public float mineSelfDamageFactor = 0.2F;
    /** Un árbol con más troncos que estos gasta un disco. */
    public int logsPerDisc = 32;
    public int maxTreeLogs = 256;
    public float shieldHealth = 60;
    public int shieldSeconds = 15;
    public int shieldCooldownSeconds = 30;
    public float shieldRollDamage = 8;
    /** Tus armas no dañan a tus mascotas ni a tu montura. */
    public boolean protectPets = true;
    public float slamMinDamage = 6;
    public float slamMaxDamage = 18;
    public float rocketPunchDamage = 16;
    /** Lo que tarda la armadura de wolframio en enfriarse sola. */
    public int armorHeatSeconds = 15;
    public int armorBurnSeconds = 5;
    public double steamRadius = 5;
    public int steamBlindSeconds = 4;
    public float harpoonDamage = 12;
    public float harpoonWallDamage = 6;
    /** Bloques de aire que llena la nube del arpón. */
    public int gasCloudBlocks = 140;
    public int gasCloudSeconds = 12;
    public float gasBlastDamage = 18;
    /** Parte del daño que te hace tu propia nube al explotar. */
    public float gasBlastSelfFactor = 0.5F;
    public float napalmDamage = 10;
    public int napalmGlobs = 16;
    public int napalmStickSeconds = 6;

    public static Config get() {
        return instance;
    }

    private void update() {
        if (version < 1 && mineSelfDamageFactor == 0.35F) mineSelfDamageFactor = 0.2F;
        if (version < 2) {
            if (nailDamage == 2.5F) nailDamage = 2;
            if (discGrindDamage == 2) discGrindDamage = 3;
        }
        if (version < 3) {
            if (discDamage == 6) discDamage = 8;
            if (discOrbitDamage == 2) discOrbitDamage = 3;
            if (discGrindDamage == 3) discGrindDamage = 6;
            if (nailDamage == 2) nailDamage = 3;
            if (gauntletMinDamage == 4) gauntletMinDamage = 5;
            if (gauntletMaxDamage == 10) gauntletMaxDamage = 12;
            if (gauntletBowlingDamage == 4) gauntletBowlingDamage = 6;
            if (mineDamage == 14) mineDamage = 20;
            if (shieldRollDamage == 6) shieldRollDamage = 8;
            if (slamMinDamage == 4) slamMinDamage = 6;
            if (slamMaxDamage == 14) slamMaxDamage = 18;
            if (rocketPunchDamage == 12) rocketPunchDamage = 16;
            if (harpoonDamage == 8) harpoonDamage = 12;
            if (harpoonWallDamage == 5) harpoonWallDamage = 6;
            if (gasBlastDamage == 14) gasBlastDamage = 18;
            if (napalmDamage == 6) napalmDamage = 10;
            if (maxDiscsPerPlayer == 5) maxDiscsPerPlayer = 12;
        }
        if (version < 4) {
            if (maxMinesPerPlayer == 3) maxMinesPerPlayer = 5;
            if (shieldSeconds == 10) shieldSeconds = 15;
            if (shieldCooldownSeconds == 45) shieldCooldownSeconds = 30;
        }
        if (version < 5 && discOrbitDamage == 3) discOrbitDamage = 5;
        version = 5;
    }

    private static Path file() {
        return Platform.INSTANCE.configDir().resolve("element74.json");
    }

    public static void load() {
        try {
            if (Files.exists(file())) {
                Config read = GSON.fromJson(Files.readString(file()), Config.class);
                if (read != null) instance = read;
            }
            instance.update();
            instance.save();
        } catch (IOException | JsonParseException e) {
            Element74.LOG.error("No se pudo leer {}; se usan los valores por defecto", file(), e);
        }
    }

    private void save() throws IOException {
        Files.createDirectories(file().getParent());
        Files.writeString(file(), GSON.toJson(this));
    }

    public String toJson() {
        return GSON.toJson(this);
    }

    /** Null si no se entiende. Los valores fuera de rango se recortan. */
    public static Config parse(String json) {
        try {
            Config read = GSON.fromJson(json, Config.class);
            if (read == null) return null;
            read.version = instance.version;
            for (Setting setting : Setting.SERVER) setting.set(read, setting.get(read));
            return read;
        } catch (JsonParseException e) {
            return null;
        }
    }

    /** Cambia los ajustes de esta partida y los guarda. */
    public static void change(Config next) {
        instance = next;
        try {
            next.save();
        } catch (IOException e) {
            Element74.LOG.error("No se pudo guardar {}", file(), e);
        }
    }

    /** En un servidor mandan los suyos: así el cliente no calcula con otros números. */
    public static void useServer(Config server) {
        if (own == null) own = instance;
        instance = server;
    }

    public static void leaveServer() {
        if (own == null) return;
        instance = own;
        own = null;
    }
}
