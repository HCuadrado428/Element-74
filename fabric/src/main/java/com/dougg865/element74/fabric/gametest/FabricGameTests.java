package com.dougg865.element74.fabric.gametest;

import com.dougg865.element74.Element74;
import com.dougg865.element74.gametest.ModGameTests;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

/** Solo al desarrollar: no entra en el jar. */
public class FabricGameTests implements ModInitializer {
    @Override
    public void onInitialize() {
        ModGameTests.register((name, test) -> Registry.register(BuiltInRegistries.TEST_FUNCTION, Element74.id(name), test));
    }
}
