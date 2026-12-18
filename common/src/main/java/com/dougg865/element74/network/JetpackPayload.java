package com.dougg865.element74.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.FriendlyByteBuf;
import com.dougg865.element74.Element74;
import com.dougg865.element74.item.JetpackItem;
import net.minecraft.server.level.ServerPlayer;

public record JetpackPayload(byte action) implements Payload {
    public static final byte BOOST = 0, GLIDE = 1, STOP = 2, SLAM = 3;
    public static final ResourceLocation ID = Element74.id("jetpack");

    public void handle(ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator()) return;
        if (action == BOOST) JetpackItem.boost(player);
        else if (action == SLAM) JetpackItem.slam(player);
        else JetpackItem.setGliding(player, action == GLIDE);
    }

    public static JetpackPayload read(FriendlyByteBuf in) {
        return new JetpackPayload(in.readByte());
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    @Override
    public void write(FriendlyByteBuf out) {
        out.writeByte(action);
    }
}
