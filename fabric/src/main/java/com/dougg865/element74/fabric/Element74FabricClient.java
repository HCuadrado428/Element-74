package com.dougg865.element74.fabric;

import java.util.function.Function;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.FriendlyByteBuf;
import com.dougg865.element74.network.Payloads;
import com.dougg865.element74.network.Payload;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import com.dougg865.element74.client.ClientConfig;
import com.dougg865.element74.client.Hud;
import net.minecraft.client.KeyMapping;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import com.dougg865.element74.client.ClientHooks;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

public class Element74FabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientHooks.registerRenderers(new ClientHooks.RendererRegistrar() {
            @Override
            public <T extends Entity> void register(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
                EntityRendererRegistry.register(type, provider);
            }
        });
        Payloads.toClient(new Payloads.ClientRegistrar() {
            @Override
            public <T extends Payload> void register(Class<T> type, ResourceLocation id, Function<FriendlyByteBuf, T> reader, Consumer<T> handler) {
                ClientPlayNetworking.registerGlobalReceiver(id, (client, connection, in, sender) -> {
                    T payload = reader.apply(in);
                    client.execute(() -> handler.accept(payload));
                });
            }
        });
        for (KeyMapping key : ClientHooks.KEYS) KeyBindingHelper.registerKeyBinding(key);
        ClientConfig.load();
        HudRenderCallback.EVENT.register((gui, delta) -> Hud.render(gui));
        ClientTickEvents.END_CLIENT_TICK.register(ClientHooks::tick);
    }
}
