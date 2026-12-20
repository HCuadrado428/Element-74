package com.dougg865.element74.client;

import com.dougg865.element74.entity.StickyMineEntity;
import com.dougg865.element74.item.StickyMineItem;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;

/** Contorno de tus minas ocultas mientras llevas una en la mano. Solo lo ves tú. */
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

    /** Solo las ocultas: lo demás ya se ve a simple vista. */
    public static boolean shows(LocalPlayer player, Entity entity) {
        return player != null && ClientConfig.get().outlines && entity instanceof StickyMineEntity mine
                && mine.isHidden() && seesHidden(mine) && mine.distanceToSqr(player) < HIDDEN_RANGE * HIDDEN_RANGE;
    }

    private static boolean holds(LocalPlayer player, Class<? extends Item> type) {
        return type.isInstance(player.getMainHandItem().getItem()) || type.isInstance(player.getOffhandItem().getItem());
    }
}
