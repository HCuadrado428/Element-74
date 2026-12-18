package com.dougg865.element74.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.FriendlyByteBuf;
import com.dougg865.element74.Element74;
import com.dougg865.element74.entity.MineManager;
import net.minecraft.server.level.ServerPlayer;

/** Detona todas las minas, solo la más antigua, o las ocultas. */
public record DetonatePayload(boolean all, boolean hidden) implements Payload {
    public static final ResourceLocation ID = Element74.id("detonate");

    public void handle(ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator()) return;
        // Agachado, solo las ocultas. La tecla normal no las toca, para no estallarlas sin querer en una pelea.
        if (hidden && MineManager.detonateHidden(player) > 0) return;
        if (all) MineManager.detonateAll(player);
        else MineManager.detonateNext(player);
    }

    public static DetonatePayload read(FriendlyByteBuf in) {
        return new DetonatePayload(in.readBoolean(), in.readBoolean());
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    @Override
    public void write(FriendlyByteBuf out) {
        out.writeBoolean(all);
        out.writeBoolean(hidden);
    }
}
