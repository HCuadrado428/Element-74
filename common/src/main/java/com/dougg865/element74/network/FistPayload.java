package com.dougg865.element74.network;

import com.dougg865.element74.Element74;
import com.dougg865.element74.client.Fists;
import com.dougg865.element74.platform.Platform;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/** Avisa a los de alrededor de un puñetazo, para que lo vean. */
public record FistPayload(int player, boolean quick, int hold) implements CustomPacketPayload {
    private static final int CHARGE = -1, CANCEL = -2, CARRY = -3;
    public static final Type<FistPayload> TYPE = new Type<>(Element74.id("fist"));
    public static final StreamCodec<RegistryFriendlyByteBuf, FistPayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, FistPayload::player, ByteBufCodecs.BOOL, FistPayload::quick, ByteBufCodecs.VAR_INT, FistPayload::hold, FistPayload::new);

    public static void charge(ServerPlayer player) {
        Platform.INSTANCE.sendToTracking(player, new FistPayload(player.getId(), true, CHARGE));
    }

    public static void cancel(ServerPlayer player) {
        Platform.INSTANCE.sendToTracking(player, new FistPayload(player.getId(), true, CANCEL));
    }

    /** Lo lleva encima: los de alrededor lo ven puesto. */
    public static void carry(ServerPlayer player) {
        Platform.INSTANCE.sendToTracking(player, new FistPayload(player.getId(), true, CARRY));
    }

    public static void swing(ServerPlayer player, boolean quick) {
        Platform.INSTANCE.sendToTracking(player, new FistPayload(player.getId(), quick, 0));
    }

    /** El brazo se queda estirado lo que dura la embestida. Él tampoco lo sabe hasta que se lo dice el servidor. */
    public static void dash(ServerPlayer player, boolean quick, int ticks) {
        FistPayload payload = new FistPayload(player.getId(), quick, ticks);
        Platform.INSTANCE.sendToTracking(player, payload);
        Platform.INSTANCE.sendToClient(player, payload);
    }

    public void handle() {
        if (hold == CHARGE) Fists.charge(player);
        else if (hold == CANCEL) Fists.cancel(player);
        else if (hold == CARRY) Fists.carry(player);
        else Fists.swing(player, quick, hold);
    }

    @Override
    public Type<FistPayload> type() {
        return TYPE;
    }
}
