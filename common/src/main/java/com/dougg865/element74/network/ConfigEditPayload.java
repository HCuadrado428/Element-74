package com.dougg865.element74.network;

import com.dougg865.element74.Config;
import com.dougg865.element74.Element74;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/** Alguien ha cambiado los ajustes en el menú. Solo se hace caso a un operador o al dueño de la partida. */
public record ConfigEditPayload(String json) implements CustomPacketPayload {
    private static final int OPERATOR = 2;
    public static final Type<ConfigEditPayload> TYPE = new Type<>(Element74.id("config_edit"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ConfigEditPayload> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, ConfigEditPayload::json, ConfigEditPayload::new);

    public void handle(ServerPlayer player) {
        if (!player.hasPermissions(OPERATOR) && !player.server.isSingleplayerOwner(player.getGameProfile())) return;
        Config next = Config.parse(json);
        if (next == null) return;
        Config.change(next);
        Element74.LOG.info("{} ha cambiado los ajustes", player.getGameProfile().getName());
        player.server.getPlayerList().getPlayers().forEach(ConfigPayload::send);
    }

    @Override
    public Type<ConfigEditPayload> type() {
        return TYPE;
    }
}
