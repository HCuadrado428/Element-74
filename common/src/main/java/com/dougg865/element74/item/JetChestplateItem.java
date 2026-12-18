package com.dougg865.element74.item;

import com.dougg865.element74.registry.ModItems;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;

import java.util.List;

/** Peto de wolframio con la mochila enganchada. Lleva dentro las dos piezas, para poder separarlas. */
public class JetChestplateItem extends WolframArmorItem {
    public JetChestplateItem() {
        super(Type.CHESTPLATE);
    }

    public static ItemStack join(ItemStack chestplate, ItemStack jetpack) {
        ItemStack joined = chestplate.transmuteCopy(ModItems.WOLFRAM_JET_CHESTPLATE, 1);
        EnchantmentHelper.updateEnchantments(joined, all -> {
            for (Object2IntMap.Entry<Holder<Enchantment>> entry : jetpack.getEnchantments().entrySet()) all.upgrade(entry.getKey(), entry.getIntValue());
        });
        joined.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(chestplate.copyWithCount(1), jetpack.copyWithCount(1))));
        return joined;
    }

    /** El peto, con el desgaste y lo que se le haya puesto después, pero sin lo que traía la mochila. */
    public static ItemStack chestplate(ItemStack joined) {
        ItemEnchantments before = part(joined, 0, new ItemStack(ModItems.WOLFRAM_CHESTPLATE)).getEnchantments();
        ItemEnchantments fromJetpack = jetpack(joined).getEnchantments();
        ItemStack chestplate = joined.transmuteCopy(ModItems.WOLFRAM_CHESTPLATE, 1);
        chestplate.remove(DataComponents.CONTAINER);
        EnchantmentHelper.updateEnchantments(chestplate, all -> {
            for (Object2IntMap.Entry<Holder<Enchantment>> entry : fromJetpack.entrySet()) {
                if (all.getLevel(entry.getKey()) == entry.getIntValue()) all.set(entry.getKey(), before.getLevel(entry.getKey()));
            }
        });
        return chestplate;
    }

    public static ItemStack jetpack(ItemStack joined) {
        return part(joined, 1, new ItemStack(ModItems.JETPACK));
    }

    private static ItemStack part(ItemStack joined, int index, ItemStack fallback) {
        List<ItemStack> parts = joined.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).stream().toList();
        return index < parts.size() && !parts.get(index).isEmpty() ? parts.get(index).copy() : fallback;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        // Primero la mochila: si cae en picado al agua, necesita la armadura todavía caliente.
        if (entity instanceof ServerPlayer player) JetpackItem.tick(player, stack);
        super.inventoryTick(stack, level, entity, slot, selected);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        ItemTooltip.append(lines, "wolfram_jet_chestplate",
                ItemTooltip.line("wolfram_jet_chestplate", "boost"),
                ItemTooltip.line("wolfram_jet_chestplate", "slam"),
                ItemTooltip.line("wolfram_jet_chestplate", "geyser"),
                ItemTooltip.line("wolfram_jet_chestplate", "punch"),
                ItemTooltip.line("wolfram_jet_chestplate", "split"));
    }
}
