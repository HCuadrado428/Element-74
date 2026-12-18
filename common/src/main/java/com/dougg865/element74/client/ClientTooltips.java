package com.dougg865.element74.client;

import net.minecraft.client.Minecraft;

public final class ClientTooltips {
    private ClientTooltips() {}

    public static boolean expanded() {
        return Minecraft.getInstance().hasShiftDown();
    }
}
