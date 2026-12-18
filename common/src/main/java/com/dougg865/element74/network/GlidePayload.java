package com.dougg865.element74.network;

import com.dougg865.element74.Element74;
import com.dougg865.element74.client.Hums;
import com.dougg865.element74.platform.Platform;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/** Avisa a los de alrededor de que alguien planea, para que lo oigan. */
public record GlidePayload(int player, boolean gliding) implements CustomPacketPayload {
    public static final Type<GlidePayload> TYPE = new Type<>(Element74.id("glide"));
    public static final StreamCodec<RegistryFriendlyByteBuf, GlidePayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, GlidePayload::player, ByteBufCodecs.BOOL, GlidePayload::gliding, GlidePayload::new);

    public static void send(ServerPlayer player, boolean gliding) {
        Platform.INSTANCE.sendToTracking(player, new GlidePayload(player.getId(), gliding));
    }

    public void handle() {
        Hums.setGliding(player, gliding);
    }

    @Override
    public Type<GlidePayload> type() {
        return TYPE;
    }
}
