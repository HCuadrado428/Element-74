package com.dougg865.element74.client;

import com.dougg865.element74.item.GauntletItem;
import com.dougg865.element74.network.PunchPayload;
import com.dougg865.element74.platform.Platform;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;

/** Guantelete con su propia tecla, sin tenerlo en la mano. Se ve en la mano libre mientras golpea. */
public final class QuickPunch {
    private static final int SWING_TICKS = 6;
    private static boolean charging;
    private static int chargeTicks;
    private static int swingTicks;
    private static ItemStack shown = ItemStack.EMPTY;

    private QuickPunch() {}

    static void tick(Minecraft mc, KeyMapping key) {
        LocalPlayer player = mc.player;
        if (swingTicks > 0) swingTicks--;
        boolean down = key.isDown() && mc.screen == null && player.isAlive() && !player.isSpectator();
        if (down && !charging) {
            ItemStack gauntlet = GauntletItem.find(player);
            if (gauntlet.isEmpty() || player.getCooldowns().isOnCooldown(gauntlet.getItem())) return;
            charging = true;
            chargeTicks = 0;
            shown = gauntlet.copy();
            Fists.charge(player.getId());
            Platform.INSTANCE.sendToServer(new PunchPayload(true));
        } else if (down) {
            chargeTicks++;
        } else if (charging) {
            charging = false;
            swingTicks = SWING_TICKS;
            Fists.swing(player.getId(), true, 0);
            Platform.INSTANCE.sendToServer(new PunchPayload(false));
        }
    }

    public static boolean visible() {
        return charging || swingTicks > 0;
    }

    public static ItemStack stack() {
        return shown;
    }

    public static float charge(float partialTick) {
        return charging ? Math.min(1, (chargeTicks + partialTick) / GauntletItem.CHARGE_TICKS) : 0;
    }

    public static float swing(float partialTick) {
        return swingTicks > 0 ? Math.min(1, (SWING_TICKS - swingTicks + partialTick) / SWING_TICKS) : 0;
    }
}
