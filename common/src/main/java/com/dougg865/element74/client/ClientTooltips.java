package com.dougg865.element74.client;

import net.minecraft.client.gui.screens.Screen;

public final class ClientTooltips {
    private ClientTooltips() {}

    public static boolean expanded() {
        return Screen.hasShiftDown();
    }
}
