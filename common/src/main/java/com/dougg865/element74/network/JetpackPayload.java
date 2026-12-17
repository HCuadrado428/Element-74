package com.dougg865.element74.network;

import com.dougg865.element74.Element74;
import com.dougg865.element74.item.JetpackItem;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public record JetpackPayload(byte action) implements CustomPacketPayload {
    public static final byte BOOST = 0, GLIDE = 1, STOP = 2, SLAM = 3;
    public static final Type<JetpackPayload> TYPE = new Type<>(Element74.id("jetpack"));
    public static final StreamCodec<RegistryFriendlyByteBuf, JetpackPayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.BYTE, JetpackPayload::action, JetpackPayload::new);

    public void handle(ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator()) return;
        if (action == BOOST) JetpackItem.boost(player);
        else if (action == SLAM) JetpackItem.slam(player);
        else JetpackItem.setGliding(player, action == GLIDE);
    }

    @Override
    public Type<JetpackPayload> type() {
        return TYPE;
    }
}
