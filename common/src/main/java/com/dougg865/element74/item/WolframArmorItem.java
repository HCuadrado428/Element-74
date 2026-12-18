package com.dougg865.element74.item;

import com.dougg865.element74.combat.HotArmor;
import com.dougg865.element74.registry.ModArmor;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class WolframArmorItem extends ArmorItem {
    public WolframArmorItem(Type type) {
        super(ModArmor.MATERIAL, type, new Properties().durability(type.getDurability(ModArmor.DURABILITY)).fireResistant());
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (entity instanceof ServerPlayer player) HotArmor.tick(player, stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        ItemTooltip.append(lines, "wolfram_armor",
                ItemTooltip.line("wolfram_armor", "fire"),
                ItemTooltip.line("wolfram_armor", "hot"),
                ItemTooltip.line("wolfram_armor", "steam"));
    }
}
