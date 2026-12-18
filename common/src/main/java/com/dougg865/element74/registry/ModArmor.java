package com.dougg865.element74.registry;

import com.dougg865.element74.Element74;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;
import java.util.Map;

/** Los mismos números que la netherita; lo que cambia es lo que hace con el fuego. */
public final class ModArmor {
    public static final int DURABILITY = 37;
    public static final Holder<ArmorMaterial> MATERIAL = Holder.direct(new ArmorMaterial(
            Map.of(ArmorItem.Type.BOOTS, 3, ArmorItem.Type.LEGGINGS, 6, ArmorItem.Type.CHESTPLATE, 8, ArmorItem.Type.HELMET, 3, ArmorItem.Type.BODY, 11),
            15, SoundEvents.ARMOR_EQUIP_NETHERITE, () -> Ingredient.of(ModItems.WOLFRAM_INGOT),
            List.of(new ArmorMaterial.Layer(Element74.id("wolfram"))), 3, 0.1F));

    private ModArmor() {}

    static SmithingTemplateItem template() {
        return new SmithingTemplateItem(text("applies_to", ChatFormatting.BLUE), text("ingredients", ChatFormatting.BLUE),
                Component.translatable("upgrade.element74.wolfram_upgrade").withStyle(ChatFormatting.GRAY),
                text("base_slot_description"), text("additions_slot_description"),
                List.of(slot("armor_slot_helmet"), slot("armor_slot_chestplate"), slot("armor_slot_leggings"), slot("armor_slot_boots")),
                List.of(slot("slot_ingot")));
    }

    private static Component text(String key, ChatFormatting... style) {
        return Component.translatable("item.element74.wolfram_upgrade_smithing_template." + key).withStyle(style);
    }

    private static ResourceLocation slot(String name) {
        return ResourceLocation.withDefaultNamespace("item/empty_" + name);
    }
}
