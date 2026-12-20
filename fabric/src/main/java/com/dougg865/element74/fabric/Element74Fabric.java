package com.dougg865.element74.fabric;

import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import com.dougg865.element74.network.ConfigEditPayload;
import com.dougg865.element74.network.ConfigPayload;
import com.dougg865.element74.item.LeftClick;
import com.dougg865.element74.network.TriggerPayload;
import com.dougg865.element74.network.ShotPayload;
import com.dougg865.element74.registry.ModParticles;
import com.dougg865.element74.network.FistPayload;
import com.dougg865.element74.item.JetChestplateRecipe;
import com.dougg865.element74.network.GlidePayload;
import com.dougg865.element74.registry.ModSounds;
import com.dougg865.element74.network.JetpackPayload;
import com.dougg865.element74.item.GauntletItem;
import com.dougg865.element74.network.PunchPayload;
import com.dougg865.element74.network.ImpactPayload;
import com.dougg865.element74.Config;
import com.dougg865.element74.Element74;
import com.dougg865.element74.item.SawLauncherItem;
import com.dougg865.element74.network.DetonatePayload;
import com.dougg865.element74.network.GrindPayload;
import com.dougg865.element74.registry.ModBlocks;
import com.dougg865.element74.registry.ModEffects;
import com.dougg865.element74.registry.ModEntities;
import com.dougg865.element74.registry.ModItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class Element74Fabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Config.load();
        ModBlocks.register((name, block) -> Registry.register(BuiltInRegistries.BLOCK, Element74.id(name), block));
        ModEffects.register((name, effect) -> Registry.register(BuiltInRegistries.MOB_EFFECT, Element74.id(name), effect));
        ModSounds.register((name, sound) -> Registry.register(BuiltInRegistries.SOUND_EVENT, Element74.id(name), sound));
        ModParticles.register((name, type) -> Registry.register(BuiltInRegistries.PARTICLE_TYPE, Element74.id(name), type));
        ModItems.register((name, item) -> Registry.register(BuiltInRegistries.ITEM, Element74.id(name), item));
        Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, Element74.id("jet_chestplate"), JetChestplateRecipe.SERIALIZER);
        ModEntities.register((name, type) -> Registry.register(BuiltInRegistries.ENTITY_TYPE, Element74.id(name), type));
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Element74.id("main"), ModItems.createTab());

        PayloadTypeRegistry.playS2C().register(ImpactPayload.TYPE, ImpactPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(GlidePayload.TYPE, GlidePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(ShotPayload.TYPE, ShotPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(FistPayload.TYPE, FistPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(ConfigPayload.TYPE, ConfigPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(ConfigEditPayload.TYPE, ConfigEditPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ConfigEditPayload.TYPE, (payload, context) -> payload.handle(context.player()));
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> ConfigPayload.send(handler.player));
        PayloadTypeRegistry.playC2S().register(DetonatePayload.TYPE, DetonatePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(PunchPayload.TYPE, PunchPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(PunchPayload.TYPE, (payload, context) -> GauntletItem.quickPunch(context.player(), payload.pressed()));
        PayloadTypeRegistry.playC2S().register(JetpackPayload.TYPE, JetpackPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(JetpackPayload.TYPE, (payload, context) -> payload.handle(context.player()));
        PayloadTypeRegistry.playC2S().register(GrindPayload.TYPE, GrindPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(TriggerPayload.TYPE, TriggerPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(DetonatePayload.TYPE, (payload, context) -> payload.handle(context.player()));
        ServerPlayNetworking.registerGlobalReceiver(GrindPayload.TYPE, (payload, context) -> SawLauncherItem.grind(context.player()));
        ServerPlayNetworking.registerGlobalReceiver(TriggerPayload.TYPE, (payload, context) -> LeftClick.press(context.player()));
    }
}
