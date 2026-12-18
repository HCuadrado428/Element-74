package com.dougg865.element74.registry;

import com.dougg865.element74.Element74;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;

/** Los encantamientos se definen en data/element74/enchantment; aquí solo se consulta su nivel. */
public final class ModEnchantments {
    public static final ResourceKey<Enchantment> REBOUND = key("rebound");
    public static final ResourceKey<Enchantment> BFS = key("bfs");
    public static final ResourceKey<Enchantment> CONDUCTOR = key("conductor");
    public static final ResourceKey<Enchantment> RED_HOT = key("red_hot");
    public static final ResourceKey<Enchantment> AFTERSHOCK = key("aftershock");
    public static final ResourceKey<Enchantment> REFLEXES = key("reflexes");
    public static final ResourceKey<Enchantment> RESERVOIR = key("reservoir");
    public static final ResourceKey<Enchantment> CRATER = key("crater");

    private ModEnchantments() {}

    private static ResourceKey<Enchantment> key(String name) {
        return ResourceKey.create(Registries.ENCHANTMENT, Element74.id(name));
    }

    public static int level(Level level, ResourceKey<Enchantment> enchantment, ItemStack stack) {
        if (stack.isEmpty()) return 0;
        return level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolder(enchantment)
                .map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, stack)).orElse(0);
    }

    public static boolean has(Level level, ResourceKey<Enchantment> enchantment, ItemStack stack) {
        return level(level, enchantment, stack) > 0;
    }
}
