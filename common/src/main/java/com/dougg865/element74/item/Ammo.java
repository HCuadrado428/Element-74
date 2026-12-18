package com.dougg865.element74.item;

import com.dougg865.element74.registry.ModSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

final class Ammo {
    private Ammo() {}

    static ItemStack find(Player player, Item item) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(item)) return stack;
        }
        return ItemStack.EMPTY;
    }

    /** Clic en vacío y aviso, sin repetirlo en cada tick al mantener pulsado. */
    static void empty(Player player, Item weapon, String message) {
        player.getCooldowns().addCooldown(new ItemStack(weapon), 10);
        if (player.level().isClientSide()) return;
        player.displayClientMessage(Component.translatable(message), true);
        player.level().playSound(null, player.blockPosition(), ModSounds.EMPTY, SoundSource.PLAYERS, 0.7F, 1);
    }
}
