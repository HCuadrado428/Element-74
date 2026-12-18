package com.dougg865.element74.forge;

import com.dougg865.element74.Config;
import com.dougg865.element74.Element74;
import com.dougg865.element74.registry.ModBlocks;
import com.dougg865.element74.registry.ModEffects;
import com.dougg865.element74.registry.ModEnchantments;
import com.dougg865.element74.registry.ModEntities;
import com.dougg865.element74.registry.ModItems;
import com.dougg865.element74.registry.ModSounds;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.RegisterEvent;

@Mod(Element74.MOD_ID)
public class Element74Forge {
    public Element74Forge() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        Config.load();
        bus.addListener(Element74Forge::register);
        ForgeNetwork.register();
        if (FMLEnvironment.dist == Dist.CLIENT) Element74ForgeClient.init(bus);
    }

    private static void register(RegisterEvent event) {
        event.register(Registries.BLOCK, helper -> ModBlocks.register((name, block) -> helper.register(Element74.id(name), block)));
        event.register(Registries.SOUND_EVENT, helper -> ModSounds.register((name, sound) -> helper.register(Element74.id(name), sound)));
        event.register(Registries.ITEM, helper -> ModItems.register((name, item) -> helper.register(Element74.id(name), item)));
        event.register(Registries.MOB_EFFECT, helper -> ModEffects.register((name, effect) -> helper.register(Element74.id(name), effect)));
        event.register(Registries.ENCHANTMENT, helper -> ModEnchantments.register((name, enchantment) -> helper.register(Element74.id(name), enchantment)));
        event.register(Registries.ENTITY_TYPE, helper -> ModEntities.register((name, type) -> helper.register(Element74.id(name), type)));
        event.register(Registries.CREATIVE_MODE_TAB, helper -> helper.register(Element74.id("main"), ModItems.createTab()));
    }
}
