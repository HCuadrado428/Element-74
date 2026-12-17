package com.dougg865.element74.platform;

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
}
