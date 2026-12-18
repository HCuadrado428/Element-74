package com.dougg865.element74.neoforge;

import net.neoforged.neoforge.client.event.RenderGuiEvent;
import com.dougg865.element74.client.ClientConfig;
import com.dougg865.element74.client.Hud;
import net.minecraft.client.KeyMapping;
import com.dougg865.element74.Element74;
import com.dougg865.element74.client.ClientHooks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = Element74.MOD_ID, dist = Dist.CLIENT)
public class Element74NeoForgeClient {
    public Element74NeoForgeClient(IEventBus bus) {
        bus.addListener((RegisterKeyMappingsEvent event) -> {
            event.registerCategory(ClientHooks.CATEGORY);
            for (KeyMapping key : ClientHooks.KEYS) event.register(key);
        });
        bus.addListener((EntityRenderersEvent.RegisterRenderers event) -> ClientHooks.registerRenderers(new ClientHooks.RendererRegistrar() {
            @Override
            public <T extends Entity> void register(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
                event.registerEntityRenderer(type, provider);
            }
        }));
        ClientConfig.load();
        NeoForge.EVENT_BUS.addListener((RenderGuiEvent.Post event) -> Hud.render(event.getGuiGraphics()));
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> ClientHooks.tick(Minecraft.getInstance()));
    }
}
