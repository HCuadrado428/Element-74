package com.dougg865.element74.neoforge.gametest;

import com.dougg865.element74.Element74;
import com.dougg865.element74.gametest.ModGameTests;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(modid = Element74.MOD_ID)
public final class NeoForgeGameTests {
    private NeoForgeGameTests() {}

    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, helper -> ModGameTests.register((name, test) -> helper.register(Element74.id(name), test)));
    }
}
