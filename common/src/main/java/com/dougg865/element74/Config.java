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

    /** No tocar: sirve para actualizar los valores por defecto que cambian entre versiones. */
    public int version = 0;
    public float discDamage = 6;
    public float discOrbitDamage = 2;
    public float discGrindDamage = 3;
    /** Parte del daño que te hacen tus propios discos. 0 lo desactiva. */
    public float discSelfDamageFactor = 0.5F;
    public int discBounces = 5;
    public int maxDiscsPerPlayer = 5;
    public float nailDamage = 2;
    public float gauntletMinDamage = 4;
    public float gauntletMaxDamage = 10;
    public float gauntletWallDamage = 6;
    public float gauntletBowlingDamage = 4;
    public float mineDamage = 14;
    public float mineRadius = 4;
    public int maxMinesPerPlayer = 3;
    /** Parte del daño que te hace tu propia mina al saltar con ella. */
    public float mineSelfDamageFactor = 0.2F;
    /** Un árbol con más troncos que estos gasta un disco. */
    public int logsPerDisc = 32;
    public int maxTreeLogs = 256;
    public float shieldHealth = 60;
    public int shieldSeconds = 10;
    public int shieldCooldownSeconds = 45;
    public float shieldRollDamage = 6;
    public float droneHealth = 20;
    /** Tus armas no dañan a tus mascotas ni a tu montura. */
    public boolean protectPets = true;
    public float slamMinDamage = 4;
    public float slamMaxDamage = 14;
    public float rocketPunchDamage = 12;
    /** Lo que tarda la armadura de wolframio en enfriarse sola. */
    public int armorHeatSeconds = 15;
    public int armorBurnSeconds = 5;
    public double steamRadius = 5;
    public int steamBlindSeconds = 4;
    public float harpoonDamage = 8;
    public float harpoonWallDamage = 5;
    /** Bloques de aire que llena la nube del arpón. */
    public int gasCloudBlocks = 140;
    public int gasCloudSeconds = 12;
    public float gasBlastDamage = 14;
    /** Parte del daño que te hace tu propia nube al explotar. */
    public float gasBlastSelfFactor = 0.5F;
    public float napalmDamage = 6;
    public int napalmGlobs = 16;
    public int napalmStickSeconds = 6;
    public int foamBlocks = 45;
    public float tubeDamage = 3;
    public int tubeOnHeadSeconds = 6;

    public static Config get() {
        return instance;
    }

    private void update() {
        if (version < 1 && mineSelfDamageFactor == 0.35F) mineSelfDamageFactor = 0.2F;
        if (version < 2) {
            if (nailDamage == 2.5F) nailDamage = 2;
            if (discGrindDamage == 2) discGrindDamage = 3;
        }
        version = 2;
    }

    public static void load() {
        Path file = Platform.INSTANCE.configDir().resolve("element74.json");
        try {
            if (Files.exists(file)) {
                Config read = GSON.fromJson(Files.readString(file), Config.class);
                if (read != null) instance = read;
            }
            instance.update();
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(instance));
        } catch (IOException | JsonParseException e) {
            Element74.LOG.error("No se pudo leer {}; se usan los valores por defecto", file, e);
        }
    }
}
