package com.dougg865.element74.network;

import com.dougg865.element74.Config;
import com.dougg865.element74.Element74;
import com.dougg865.element74.platform.Platform;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/** Los ajustes del servidor, al entrar y cada vez que cambian. */
public record ConfigPayload(String json) implements CustomPacketPayload {
    public static final Type<ConfigPayload> TYPE = new Type<>(Element74.id("config"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ConfigPayload> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, ConfigPayload::json, ConfigPayload::new);

    public static void send(ServerPlayer player) {
        Platform.INSTANCE.sendToClient(player, new ConfigPayload(Config.get().toJson()));
    }

    public void handle() {
        // En una partida propia ya son los mismos.
        if (Minecraft.getInstance().hasSingleplayerServer()) return;
        Config read = Config.parse(json);
        if (read != null) Config.useServer(read);
    }

    @Override
    public Type<ConfigPayload> type() {
        return TYPE;
    }
}
