package com.dougg865.element74.network;

import com.dougg865.element74.client.ScreenShake;
import com.dougg865.element74.item.GauntletItem;
import com.dougg865.element74.item.SawLauncherItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

/** Todos los mensajes, para que cada cargador los registre a su manera. */
public final class Payloads {
    private Payloads() {}

    public interface ServerRegistrar {
        <T extends Payload> void register(Class<T> type, ResourceLocation id, Function<FriendlyByteBuf, T> reader, BiConsumer<T, ServerPlayer> handler);
    }

    public interface ClientRegistrar {
        <T extends Payload> void register(Class<T> type, ResourceLocation id, Function<FriendlyByteBuf, T> reader, Consumer<T> handler);
    }

    public static void toServer(ServerRegistrar r) {
        r.register(DetonatePayload.class, DetonatePayload.ID, DetonatePayload::read, DetonatePayload::handle);
        r.register(PunchPayload.class, PunchPayload.ID, PunchPayload::read, (payload, player) -> GauntletItem.quickPunch(player, payload.pressed()));
        r.register(JetpackPayload.class, JetpackPayload.ID, JetpackPayload::read, JetpackPayload::handle);
        r.register(DronePayload.class, DronePayload.ID, DronePayload::read, (payload, player) -> DronePayload.handle(player));
        r.register(GrindPayload.class, GrindPayload.ID, GrindPayload::read, (payload, player) -> SawLauncherItem.grind(player));
    }

    public static void toClient(ClientRegistrar r) {
        r.register(ImpactPayload.class, ImpactPayload.ID, ImpactPayload::read, payload -> ScreenShake.start(payload.strength()));
        r.register(GlidePayload.class, GlidePayload.ID, GlidePayload::read, GlidePayload::handle);
    }
}
