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
    /** Con miles puestas, marcarlas todas sería un muro de color. */
    private static final double HIDDEN_RANGE = 24;

    private Outlines() {}

    /** Las ocultas solo las ve su dueño con una mina en la mano. */
    static boolean seesHidden(StickyMineEntity mine) {
        return StickyMineEntity.clientViewer != null && mine.isOwnedBy(StickyMineEntity.clientViewer);
    }

    static void tick(LocalPlayer player) {
        StickyMineEntity.clientViewer = holds(player, StickyMineItem.class) ? player.getUUID() : null;
    }

    public static boolean shows(LocalPlayer player, Entity entity) {
        if (player == null || !ClientConfig.get().outlines) return false;
        if (entity instanceof SawDiscEntity disc) return disc.isStuck() && disc.isOwnedBy(player.getUUID()) && holds(player, SawLauncherItem.class);
        if (entity instanceof StickyMineEntity mine) {
            if (mine.isHidden()) return seesHidden(mine) && mine.distanceToSqr(player) < HIDDEN_RANGE * HIDDEN_RANGE;
            return (mine.isAttached() || mine.isPrimed()) && mine.isOwnedBy(player.getUUID()) && (holds(player, StickyMineItem.class) || holds(player, GauntletItem.class));
        }
        return false;
    }

    private static boolean holds(LocalPlayer player, Class<? extends Item> type) {
        return type.isInstance(player.getMainHandItem().getItem()) || type.isInstance(player.getOffhandItem().getItem());
    }
}
