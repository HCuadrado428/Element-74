package com.dougg865.element74.fabric;

import net.fabricmc.loader.api.FabricLoader;
import com.dougg865.element74.network.GlidePayload;
import com.dougg865.element74.registry.ModSounds;
import com.dougg865.element74.network.DronePayload;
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
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.GenerationStep;

public class Element74Fabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Config.load();
        if (FabricLoader.getInstance().isDevelopmentEnvironment()) registerTests();
        ModBlocks.register((name, block) -> Registry.register(BuiltInRegistries.BLOCK, Element74.id(name), block));
        ModEffects.register((name, effect) -> Registry.register(BuiltInRegistries.MOB_EFFECT, Element74.id(name), effect));
        ModSounds.register((name, sound) -> Registry.register(BuiltInRegistries.SOUND_EVENT, Element74.id(name), sound));
        ModItems.register((name, item) -> Registry.register(BuiltInRegistries.ITEM, Element74.id(name), item));
        ModEntities.register((name, type) -> Registry.register(BuiltInRegistries.ENTITY_TYPE, Element74.id(name), type));
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Element74.id("main"), ModItems.createTab());

        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_ORES,
                ResourceKey.create(Registries.PLACED_FEATURE, Element74.id("wolfram_ore")));

        PayloadTypeRegistry.playS2C().register(ImpactPayload.TYPE, ImpactPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(GlidePayload.TYPE, GlidePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(DetonatePayload.TYPE, DetonatePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(PunchPayload.TYPE, PunchPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(PunchPayload.TYPE, (payload, context) -> GauntletItem.quickPunch(context.player(), payload.pressed()));
        PayloadTypeRegistry.playC2S().register(JetpackPayload.TYPE, JetpackPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(DronePayload.TYPE, DronePayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(JetpackPayload.TYPE, (payload, context) -> payload.handle(context.player()));
        ServerPlayNetworking.registerGlobalReceiver(DronePayload.TYPE, (payload, context) -> DronePayload.handle(context.player()));
        PayloadTypeRegistry.playC2S().register(GrindPayload.TYPE, GrindPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(DetonatePayload.TYPE, (payload, context) -> payload.handle(context.player()));
        ServerPlayNetworking.registerGlobalReceiver(GrindPayload.TYPE, (payload, context) -> SawLauncherItem.grind(context.player()));
    }

    /** Las pruebas no van en el jar, así que se buscan por su nombre. */
    private static void registerTests() {
        try {
            ((ModInitializer) Class.forName("com.dougg865.element74.fabric.gametest.FabricGameTests").getConstructor().newInstance()).onInitialize();
        } catch (ReflectiveOperationException e) {
            Element74.LOG.warn("Sin pruebas", e);
        }
    }
}
