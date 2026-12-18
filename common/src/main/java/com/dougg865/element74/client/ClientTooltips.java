package com.dougg865.element74.client;


public final class ClientTooltips {
    private ClientTooltips() {}

    public static boolean expanded() {
        return Minecraft.getInstance().hasShiftDown();
    }
}
