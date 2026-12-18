package com.dougg865.element74;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Lo que en versiones posteriores del juego ya viene hecho. */
public final class Compat {
    private Compat() {}

    public static void consume(ItemStack stack, Player player) {
        if (!player.getAbilities().instabuild) stack.shrink(1);
    }

    public static double reach(Player player) {
        return player.getAbilities().instabuild ? 5 : 4.5;
    }
}
