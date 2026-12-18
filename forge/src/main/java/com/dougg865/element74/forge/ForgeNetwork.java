package com.dougg865.element74.forge;

import com.dougg865.element74.Element74;
import com.dougg865.element74.network.Payload;
import com.dougg865.element74.network.Payloads;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

final class ForgeNetwork {
    private static final String VERSION = "1";
    static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(Element74.id("main"), () -> VERSION, VERSION::equals, VERSION::equals);
    private static int next;

    private ForgeNetwork() {}

    static void register() {
        Payloads.toServer(new Payloads.ServerRegistrar() {
            @Override
            public <T extends Payload> void register(Class<T> type, ResourceLocation id, Function<FriendlyByteBuf, T> reader, BiConsumer<T, ServerPlayer> handler) {
                CHANNEL.messageBuilder(type, next++, NetworkDirection.PLAY_TO_SERVER).encoder(Payload::write).decoder(reader)
                        .consumerMainThread((payload, context) -> handler.accept(payload, context.get().getSender())).add();
            }
        });
        Payloads.toClient(new Payloads.ClientRegistrar() {
            @Override
            public <T extends Payload> void register(Class<T> type, ResourceLocation id, Function<FriendlyByteBuf, T> reader, Consumer<T> handler) {
                CHANNEL.messageBuilder(type, next++, NetworkDirection.PLAY_TO_CLIENT).encoder(Payload::write).decoder(reader)
                        .consumerMainThread((payload, context) -> handler.accept(payload)).add();
            }
        });
    }
}
