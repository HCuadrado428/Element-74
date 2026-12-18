package com.dougg865.element74.devtools;

import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.gui.CreativeTabsScreenPage;
import net.minecraftforge.common.MinecraftForge;

import java.util.List;

@Mod("element74_devtools")
public class ForgeDevtools {
    public ForgeDevtools() {
        ScreenshotBot[] bot = new ScreenshotBot[1];
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) -> {
            if (event.phase != TickEvent.Phase.END) return;
            if (bot[0] == null) bot[0] = new ScreenshotBot(ForgeDevtools::open);
            bot[0].tick();
        });
    }

    private static void open(CreativeModeInventoryScreen screen, CreativeModeTab tab) {
        try {
            var pages = CreativeModeInventoryScreen.class.getDeclaredField("pages");
            pages.setAccessible(true);
            for (Object page : (List<?>) pages.get(screen)) {
                if (((CreativeTabsScreenPage) page).getVisibleTabs().contains(tab)) screen.setCurrentPage((CreativeTabsScreenPage) page);
            }
            var select = CreativeModeInventoryScreen.class.getDeclaredMethod("selectTab", CreativeModeTab.class);
            select.setAccessible(true);
            select.invoke(screen, tab);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
