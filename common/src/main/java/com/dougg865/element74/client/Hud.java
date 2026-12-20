package com.dougg865.element74.client;

import com.dougg865.element74.item.HarpoonGunItem;
import com.dougg865.element74.item.GauntletItem;
import com.dougg865.element74.item.JetpackItem;
import com.dougg865.element74.item.NailGunItem;
import com.dougg865.element74.item.SawLauncherItem;
import com.dougg865.element74.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.Item;

/** Información mínima alrededor de la mira, solo cuando sirve de algo. */
public final class Hud {
    private static final int ORANGE = 0xFFF08A32;
    /** Gris hasta que el arpón vuelve a estar metido: desde la mira no se ve el arma. */
    private static final int RELOADING = 0xFF7A8494;
    private static final int DARK = 0x90181A21;
    private static final int RED = 0xFFE0483A;
    private static final int PALE = 0xFFDFE5EA;

    private Hud() {}

    public static void render(GuiGraphics gui) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.options.hideGui || player.isSpectator() || !mc.options.getCameraType().isFirstPerson()) return;
        int x = gui.guiWidth() / 2;
        int y = gui.guiHeight() / 2;
        ClientConfig config = ClientConfig.get();
        if (config.ammoCounter) ammo(gui, mc, player, x, y);
        if (config.boostDots) boosts(gui, player, x, y);
        if (config.parryCue && canParry(player)) parryCue(gui, x, y);
    }

    private static void ammo(GuiGraphics gui, Minecraft mc, LocalPlayer player, int x, int y) {
        Item held = player.getMainHandItem().getItem();
        Item ammo = held instanceof SawLauncherItem ? ModItems.SAW_BLADE : held instanceof NailGunItem ? ModItems.NAIL : held instanceof HarpoonGunItem ? ModItems.HARPOON : null;
        if (ammo == null || player.getAbilities().instabuild) return;
        int count = player.getInventory().countItem(ammo);
        int low = ammo == ModItems.NAIL ? 10 : 1;
        PoseStack pose = gui.pose();
        pose.pushPose();
        pose.translate(x + 9, y + 3, 0);
        pose.scale(0.75F, 0.75F, 1);
        gui.drawString(mc.font, Integer.toString(count), 0, 0, player.getCooldowns().isOnCooldown(held) && held instanceof HarpoonGunItem ? RELOADING : count <= low ? RED : PALE, true);
        pose.popPose();
    }

    private static void boosts(GuiGraphics gui, LocalPlayer player, int x, int y) {
        int left = JetpackControls.boostsLeft();
        if (left < 0) return;
        int total = JetpackItem.maxBoosts(player);
        for (int i = 0; i < total; i++) {
            int dot = x + 1 - total * 5 / 2 + i * 5;
            gui.fill(dot - 1, y + 10, dot + 3, y + 14, DARK);
            gui.fill(dot, y + 11, dot + 2, y + 13, i < left ? ORANGE : 0xFF4D5565);
        }
    }

    private static boolean canParry(LocalPlayer player) {
        return !player.getCooldowns().isOnCooldown(ModItems.HYDRAULIC_GAUNTLET) && !GauntletItem.find(player).isEmpty() && GauntletItem.hasParryTarget(player);
    }

    /** Cuatro esquinas alrededor de la mira. */
    private static void parryCue(GuiGraphics gui, int x, int y) {
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sy = -1; sy <= 1; sy += 2) {
                int cx = sx < 0 ? x - 9 : x + 8;
                int cy = sy < 0 ? y - 9 : y + 8;
                gui.fill(Math.min(cx, cx - sx * 3), cy, Math.max(cx + 1, cx - sx * 3 + 1), cy + 1, ORANGE);
                gui.fill(cx, Math.min(cy, cy - sy * 3), cx + 1, Math.max(cy + 1, cy - sy * 3 + 1), ORANGE);
            }
        }
    }
}
