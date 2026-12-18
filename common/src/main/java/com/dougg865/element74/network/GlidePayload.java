package com.dougg865.element74.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.FriendlyByteBuf;
import com.dougg865.element74.Element74;
import com.dougg865.element74.client.Hums;
import com.dougg865.element74.platform.Platform;
import net.minecraft.server.level.ServerPlayer;

/** Avisa a los de alrededor de que alguien planea, para que lo oigan. */
public record GlidePayload(int player, boolean gliding) implements Payload {
    public static final ResourceLocation ID = Element74.id("glide");

    public static void send(ServerPlayer player, boolean gliding) {
        Platform.INSTANCE.sendToTracking(player, new GlidePayload(player.getId(), gliding));
    }

    public void handle() {
        Hums.setGliding(player, gliding);
    }

    public static GlidePayload read(FriendlyByteBuf in) {
        return new GlidePayload(in.readVarInt(), in.readBoolean());
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    @Override
    public void write(FriendlyByteBuf out) {
        out.writeVarInt(player);
        out.writeBoolean(gliding);
    }
}
