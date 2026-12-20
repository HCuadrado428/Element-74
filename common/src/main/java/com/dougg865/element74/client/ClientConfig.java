package com.dougg865.element74.client;

import com.dougg865.element74.Element74;
import com.dougg865.element74.platform.Platform;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Lo que se ve en pantalla, en config/element74-client.json. */
public final class ClientConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static ClientConfig instance = new ClientConfig();

    public boolean ammoCounter = true;
    public boolean boostDots = true;
    public boolean parryCue = true;
    /** Contorno de tus minas ocultas cuando llevas una en la mano. */
    public boolean outlines = true;
    /** Zumbido de discos, escudo y planeo. */
    public boolean hums = true;

    static ClientConfig get() {
        return instance;
    }

    private static Path file() {
        return Platform.INSTANCE.configDir().resolve("element74-client.json");
    }

    public static void load() {
        try {
            if (Files.exists(file())) {
                ClientConfig read = GSON.fromJson(Files.readString(file()), ClientConfig.class);
                if (read != null) instance = read;
            }
        } catch (IOException | JsonParseException e) {
            Element74.LOG.error("No se pudo leer {}; se usan los valores por defecto", file(), e);
            return;
        }
        save();
    }

    static void save() {
        try {
            Files.createDirectories(file().getParent());
            Files.writeString(file(), GSON.toJson(instance));
        } catch (IOException e) {
            Element74.LOG.error("No se pudo guardar {}", file(), e);
        }
    }
}
