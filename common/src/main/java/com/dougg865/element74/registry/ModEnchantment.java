package com.dougg865.element74.registry;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

import java.util.function.Supplier;

/** Encantamiento para un solo objeto. Lo que hace cada uno está en el código de ese objeto. */
public final class ModEnchantment extends Enchantment {
    private final Supplier<Item> item;
    private final int maxLevel;
    private final int baseCost;
    private final int costPerLevel;
    /** Los del mismo grupo no se mezclan. */
    private final String group;

    ModEnchantment(Rarity rarity, EquipmentSlot slot, Supplier<Item> item, int maxLevel, int baseCost, int costPerLevel, String group) {
        super(rarity, EnchantmentCategory.BREAKABLE, new EquipmentSlot[] {slot});
        this.item = item;
        this.maxLevel = maxLevel;
        this.baseCost = baseCost;
        this.costPerLevel = costPerLevel;
        this.group = group;
    }

    @Override
    public int getMaxLevel() {
        return maxLevel;
    }

    @Override
    public int getMinCost(int level) {
        return baseCost + costPerLevel * (level - 1);
    }

    @Override
    public int getMaxCost(int level) {
        return getMinCost(level) + 30;
    }

    @Override
    public boolean canEnchant(ItemStack stack) {
        return stack.is(item.get());
    }

    @Override
    protected boolean checkCompatibility(Enchantment other) {
        return super.checkCompatibility(other) && !(group != null && other instanceof ModEnchantment mine && group.equals(mine.group));
    }
}
