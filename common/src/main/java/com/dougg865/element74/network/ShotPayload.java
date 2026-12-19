package com.dougg865.element74.network;

import com.dougg865.element74.Element74;
import com.dougg865.element74.client.Recoil;
import com.dougg865.element74.platform.Platform;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;

/** Avisa a los de alrededor de un disparo, para que vean el retroceso. Quien dispara no espera al servidor. */
public record ShotPayload(int player, int shot, boolean offHand) implements CustomPacketPayload {
    public static final int NAIL = 0, SAW = 1, HARPOON = 2, ROCKET = 3, BIG_SAW = 4;
    public static final Type<ShotPayload> TYPE = new Type<>(Element74.id("shot"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ShotPayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, ShotPayload::player, ByteBufCodecs.VAR_INT, ShotPayload::shot, ByteBufCodecs.BOOL, ShotPayload::offHand, ShotPayload::new);

    /** Se llama en los dos lados. */
    public static void fired(Player player, int shot, InteractionHand hand) {
        ShotPayload payload = new ShotPayload(player.getId(), shot, hand == InteractionHand.OFF_HAND);
        if (player instanceof ServerPlayer server) Platform.INSTANCE.sendToTracking(server, payload);
        else if (player.level().isClientSide) payload.handle();
    }

    public void handle() {
        Recoil.Shot[] shots = Recoil.Shot.values();
        if (shot >= 0 && shot < shots.length) Recoil.fire(player, shots[shot], offHand);
    }

    @Override
    public Type<ShotPayload> type() {
        return TYPE;
    }
}
