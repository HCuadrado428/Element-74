package com.dougg865.element74.forge;

import com.dougg865.element74.client.ClientConfig;
import com.dougg865.element74.client.ClientHooks;
import com.dougg865.element74.client.Hud;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;

final class Element74ForgeClient {
    private Element74ForgeClient() {}

    static void init(IEventBus bus) {
        bus.addListener((RegisterKeyMappingsEvent event) -> {
            for (KeyMapping key : ClientHooks.KEYS) event.register(key);
        });
        bus.addListener((EntityRenderersEvent.RegisterRenderers event) -> ClientHooks.registerRenderers(new ClientHooks.RendererRegistrar() {
            @Override
            public <T extends Entity> void register(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
                event.registerEntityRenderer(type, provider);
            }
        }));
        ClientConfig.load();
        MinecraftForge.EVENT_BUS.addListener((RenderGuiEvent.Post event) -> Hud.render(event.getGuiGraphics()));
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END) ClientHooks.tick(Minecraft.getInstance());
        });
    }
}
