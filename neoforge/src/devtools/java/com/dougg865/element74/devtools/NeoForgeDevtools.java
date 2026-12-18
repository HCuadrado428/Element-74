package com.dougg865.element74.devtools;

import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.gui.CreativeTabsScreenPage;
import net.neoforged.neoforge.common.NeoForge;

import java.util.List;

@Mod(value = "element74_devtools", dist = Dist.CLIENT)
public class NeoForgeDevtools {
    public NeoForgeDevtools() {
        ScreenshotBot[] bot = new ScreenshotBot[1];
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> {
            if (bot[0] == null) bot[0] = new ScreenshotBot(NeoForgeDevtools::open);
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
