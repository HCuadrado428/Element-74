package com.dougg865.element74.devtools;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.fabricmc.fabric.impl.client.itemgroup.FabricCreativeGuiComponents;
import net.fabricmc.fabric.impl.client.itemgroup.CreativeGuiExtensions;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class FabricDevtools implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ScreenshotBot bot = new ScreenshotBot((screen, tab) -> {
            try {
                var select = CreativeModeInventoryScreen.class.getDeclaredMethod("selectTab", CreativeModeTab.class);
                select.setAccessible(true);
                while (((CreativeGuiExtensions) screen).fabric_isButtonEnabled(FabricCreativeGuiComponents.Type.NEXT)) ((CreativeGuiExtensions) screen).fabric_nextPage();
                select.invoke(screen, tab);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> bot.tick());
    }
}
