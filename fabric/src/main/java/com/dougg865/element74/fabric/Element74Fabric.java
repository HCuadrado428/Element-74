package com.dougg865.element74.fabric;

import java.util.function.Function;
import java.util.function.BiConsumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.FriendlyByteBuf;
import com.dougg865.element74.network.Payloads;
import com.dougg865.element74.network.Payload;
import com.dougg865.element74.registry.ModEnchantments;
import com.dougg865.element74.registry.ModSounds;
import com.dougg865.element74.Config;
import com.dougg865.element74.Element74;
import com.dougg865.element74.registry.ModBlocks;
import com.dougg865.element74.registry.ModEffects;
import com.dougg865.element74.registry.ModEntities;
import com.dougg865.element74.registry.ModItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class Element74Fabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Config.load();
        ModBlocks.register((name, block) -> Registry.register(BuiltInRegistries.BLOCK, Element74.id(name), block));
        ModEnchantments.register((name, enchantment) -> Registry.register(BuiltInRegistries.ENCHANTMENT, Element74.id(name), enchantment));
        ModEffects.register((name, effect) -> Registry.register(BuiltInRegistries.MOB_EFFECT, Element74.id(name), effect));
        ModSounds.register((name, sound) -> Registry.register(BuiltInRegistries.SOUND_EVENT, Element74.id(name), sound));
        ModItems.register((name, item) -> Registry.register(BuiltInRegistries.ITEM, Element74.id(name), item));
        ModEntities.register((name, type) -> Registry.register(BuiltInRegistries.ENTITY_TYPE, Element74.id(name), type));
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Element74.id("main"), ModItems.createTab());

        Payloads.toServer(new Payloads.ServerRegistrar() {
            @Override
            public <T extends Payload> void register(Class<T> type, ResourceLocation id, Function<FriendlyByteBuf, T> reader, BiConsumer<T, ServerPlayer> handler) {
                ServerPlayNetworking.registerGlobalReceiver(id, (server, player, connection, in, sender) -> {
                    T payload = reader.apply(in);
                    server.execute(() -> handler.accept(payload, player));
                });
            }
        });
    }
}
