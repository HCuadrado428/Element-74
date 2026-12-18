package com.dougg865.element74.network;

import com.dougg865.element74.Element74;
import com.dougg865.element74.entity.MineManager;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/** Detona todas las minas, o solo la más antigua. */
public record DetonatePayload(boolean all) implements CustomPacketPayload {
    public static final Type<DetonatePayload> TYPE = new Type<>(Element74.id("detonate"));
    public static final StreamCodec<RegistryFriendlyByteBuf, DetonatePayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.BOOL, DetonatePayload::all, DetonatePayload::new);

    public void handle(ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator()) return;
        // Agachado, solo las ocultas. La tecla normal no las toca, para no estallarlas sin querer en una pelea.
        if (all && player.isShiftKeyDown() && MineManager.detonateHidden(player) > 0) return;
        if (all) MineManager.detonateAll(player);
        else MineManager.detonateNext(player);
    }

    @Override
    public Type<DetonatePayload> type() {
        return TYPE;
    }
}
