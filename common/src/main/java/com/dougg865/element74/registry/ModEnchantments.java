package com.dougg865.element74.registry;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class ModEnchantments {
    /** Va antes que los encantamientos: cada uno se apunta aquí al crearse. */
    public static final Map<String, Enchantment> ALL = new LinkedHashMap<>();
    private static final String SAW = "saw";

    public static final Enchantment REBOUND = add("rebound", Enchantment.Rarity.UNCOMMON, () -> ModItems.SAW_LAUNCHER, 3, 5, 8, SAW);
    public static final Enchantment BFS = add("bfs", Enchantment.Rarity.VERY_RARE, () -> ModItems.SAW_LAUNCHER, 1, 20, 0, SAW);
    public static final Enchantment CONDUCTOR = add("conductor", Enchantment.Rarity.RARE, () -> ModItems.NAIL_GUN, 1, 18, 0, null);
    public static final Enchantment RED_HOT = add("red_hot", Enchantment.Rarity.RARE, () -> ModItems.NAIL_GUN, 1, 12, 0, null);
    public static final Enchantment AFTERSHOCK = add("aftershock", Enchantment.Rarity.RARE, () -> ModItems.HYDRAULIC_GAUNTLET, 1, 18, 0, null);
    public static final Enchantment REFLEXES = add("reflexes", Enchantment.Rarity.UNCOMMON, () -> ModItems.HYDRAULIC_GAUNTLET, 2, 8, 10, null);
    public static final Enchantment RESERVOIR = add("reservoir", Enchantment.Rarity.RARE, () -> ModItems.JETPACK, 2, 12, 12, null);
    public static final Enchantment CRATER = add("crater", Enchantment.Rarity.UNCOMMON, () -> ModItems.JETPACK, 3, 5, 9, null);

    private ModEnchantments() {}

    private static Enchantment add(String name, Enchantment.Rarity rarity, Supplier<Item> item, int maxLevel, int baseCost, int costPerLevel, String group) {
        EquipmentSlot slot = name.equals("reservoir") || name.equals("crater") ? EquipmentSlot.CHEST : EquipmentSlot.MAINHAND;
        Enchantment enchantment = new ModEnchantment(rarity, slot, item, maxLevel, baseCost, costPerLevel, group);
        ALL.put(name, enchantment);
        return enchantment;
    }

    public static void register(Registrar<Enchantment> r) {
        ALL.forEach(r::register);
    }

    public static int level(Enchantment enchantment, ItemStack stack) {
        return EnchantmentHelper.getItemEnchantmentLevel(enchantment, stack);
    }

    public static boolean has(Enchantment enchantment, ItemStack stack) {
        return level(enchantment, stack) > 0;
    }
}
