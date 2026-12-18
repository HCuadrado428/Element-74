package com.dougg865.element74.platform;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.nio.file.Path;
import java.util.ServiceLoader;

/** Lo único que cambia entre cargadores fuera del registro. */
public interface Platform {
    Platform INSTANCE = ServiceLoader.load(Platform.class).findFirst()
            .orElseThrow(() -> new IllegalStateException("Falta la implementación de Platform"));

    Path configDir();

    /** Solo se puede llamar en el cliente. */
    void sendToServer(CustomPacketPayload payload);

    /** No hace nada si ese cliente no conoce el mensaje. */
    void sendToClient(ServerPlayer player, CustomPacketPayload payload);

    /** A los jugadores que tienen cerca a este, sin contarlo a él. */
    void sendToTracking(ServerPlayer player, CustomPacketPayload payload);
}
