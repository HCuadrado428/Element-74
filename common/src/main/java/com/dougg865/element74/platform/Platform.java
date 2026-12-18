package com.dougg865.element74.platform;

import net.minecraft.server.level.ServerPlayer;
import com.dougg865.element74.network.Payload;

import java.nio.file.Path;
import java.util.ServiceLoader;

/** Lo único que cambia entre cargadores fuera del registro. */
public interface Platform {
    Platform INSTANCE = ServiceLoader.load(Platform.class).findFirst()
            .orElseThrow(() -> new IllegalStateException("Falta la implementación de Platform"));

    Path configDir();

    /** Solo se puede llamar en el cliente. */
    void sendToServer(Payload payload);

    /** No hace nada si ese cliente no conoce el mensaje. */
    void sendToClient(ServerPlayer player, Payload payload);

    /** A los jugadores que tienen cerca a este, sin contarlo a él. */
    void sendToTracking(ServerPlayer player, Payload payload);
}
