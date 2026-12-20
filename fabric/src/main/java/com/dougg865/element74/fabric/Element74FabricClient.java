package com.dougg865.element74.fabric;

import com.dougg865.element74.network.ConfigPayload;
import com.dougg865.element74.network.ShotPayload;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import com.dougg865.element74.client.GasParticle;
import com.dougg865.element74.registry.ModParticles;
import net.minecraft.client.renderer.RenderType;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import com.dougg865.element74.registry.ModBlocks;
import com.dougg865.element74.network.FistPayload;
import com.dougg865.element74.network.GlidePayload;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import com.dougg865.element74.client.ClientConfig;
import com.dougg865.element74.client.Hud;
import net.minecraft.client.KeyMapping;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import com.dougg865.element74.client.ScreenShake;
import com.dougg865.element74.network.ImpactPayload;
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
        ClientPlayNetworking.registerGlobalReceiver(ImpactPayload.TYPE, (payload, context) -> ScreenShake.start(payload.strength()));
        ClientPlayNetworking.registerGlobalReceiver(ConfigPayload.TYPE, (payload, context) -> payload.handle());
        ClientPlayNetworking.registerGlobalReceiver(GlidePayload.TYPE, (payload, context) -> payload.handle());
        ClientPlayNetworking.registerGlobalReceiver(ShotPayload.TYPE, (payload, context) -> payload.handle());
        ClientPlayNetworking.registerGlobalReceiver(FistPayload.TYPE, (payload, context) -> payload.handle());
        for (KeyMapping key : ClientHooks.KEYS) KeyBindingHelper.registerKeyBinding(key);
        ParticleFactoryRegistry.getInstance().register(ModParticles.GAS, GasParticle.Provider::new);
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.NAPALM_FIRE, RenderType.cutout());
        ClientConfig.load();
        HudRenderCallback.EVENT.register((gui, delta) -> Hud.render(gui));
        ClientTickEvents.END_CLIENT_TICK.register(ClientHooks::tick);
    }
}
