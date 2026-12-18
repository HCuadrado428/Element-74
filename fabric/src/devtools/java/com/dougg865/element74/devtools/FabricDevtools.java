package com.dougg865.element74.devtools;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.itemgroup.v1.FabricCreativeInventoryScreen;

public class FabricDevtools implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ScreenshotBot bot = new ScreenshotBot((screen, tab) -> {
            FabricCreativeInventoryScreen pages = (FabricCreativeInventoryScreen) screen;
            pages.switchToPage(pages.getPage(tab));
            pages.setSelectedItemGroup(tab);
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> bot.tick());
    }
}
