package com.dougg865.element74.network;

import com.dougg865.element74.Element74;
import com.dougg865.element74.client.Hums;
import com.dougg865.element74.platform.Platform;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/** Avisa a los de alrededor de que alguien planea o tiene la sierra en marcha, para que lo oigan. */
public record GlidePayload(int player, boolean saw, boolean on) implements CustomPacketPayload {
    public static final Type<GlidePayload> TYPE = new Type<>(Element74.id("glide"));
    public static final StreamCodec<RegistryFriendlyByteBuf, GlidePayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, GlidePayload::player, ByteBufCodecs.BOOL, GlidePayload::saw, ByteBufCodecs.BOOL, GlidePayload::on, GlidePayload::new);

    public static void send(ServerPlayer player, boolean gliding) {
        Platform.INSTANCE.sendToTracking(player, new GlidePayload(player.getId(), false, gliding));
    }

    public static void sendSaw(ServerPlayer player) {
        Platform.INSTANCE.sendToTracking(player, new GlidePayload(player.getId(), true, true));
    }

    public void handle() {
        if (saw) Hums.setSawing(player);
        else Hums.setGliding(player, on);
    }

    @Override
    public Type<GlidePayload> type() {
        return TYPE;
    }
}
