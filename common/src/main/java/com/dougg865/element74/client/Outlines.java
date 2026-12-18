package com.dougg865.element74.client;

import com.dougg865.element74.entity.SawDiscEntity;
import com.dougg865.element74.entity.StickyMineEntity;
import com.dougg865.element74.item.GauntletItem;
import com.dougg865.element74.item.SawLauncherItem;
import com.dougg865.element74.item.StickyMineItem;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;

/** Contorno de lo tuyo mientras llevas en la mano el objeto que lo usa. Solo lo ves tú. */
public final class Outlines {
    private Outlines() {}

    public static boolean shows(LocalPlayer player, Entity entity) {
        if (player == null || !ClientConfig.get().outlines) return false;
        if (entity instanceof SawDiscEntity disc) return disc.isStuck() && disc.isOwnedBy(player.getUUID()) && holds(player, SawLauncherItem.class);
        if (entity instanceof StickyMineEntity mine) {
            return (mine.isAttached() || mine.isPrimed()) && mine.isOwnedBy(player.getUUID()) && (holds(player, StickyMineItem.class) || holds(player, GauntletItem.class));
        }
        return false;
    }

    private static boolean holds(LocalPlayer player, Class<? extends Item> type) {
        return type.isInstance(player.getMainHandItem().getItem()) || type.isInstance(player.getOffhandItem().getItem());
    }
}
