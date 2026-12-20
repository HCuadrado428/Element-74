package com.dougg865.element74.item;

import net.minecraft.world.entity.player.Player;

/** Lo que hace el clic izquierdo con cada arma, en vez de pegar o picar. */
public final class LeftClick {
    private LeftClick() {}

    /** El lanzasierras corta mientras se mantiene; lo lleva aparte. */
    public static boolean isOwned(Player player) {
        return player.getMainHandItem().getItem() instanceof SawLauncherItem || isTrigger(player);
    }

    public static boolean isTrigger(Player player) {
        return HarpoonGunItem.triggerHand(player) != null || player.getMainHandItem().getItem() instanceof NailGunItem;
    }

    /** En los dos lados. Falso si no hay nada que hacer. */
    public static boolean press(Player player) {
        if (!player.isAlive() || player.isSpectator()) return false;
        return HarpoonGunItem.triggerHand(player) != null ? HarpoonGunItem.shoot(player)
                : player.getMainHandItem().getItem() instanceof NailGunItem && WolframTokenItem.tossFromInventory(player);
    }
}
