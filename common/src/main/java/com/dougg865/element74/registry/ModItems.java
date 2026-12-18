package com.dougg865.element74.registry;

import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.core.component.DataComponents;
import java.util.function.UnaryOperator;
import java.util.function.Function;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.core.registries.Registries;
import com.dougg865.element74.Element74;
import com.dougg865.element74.item.DroneItem;
import com.dougg865.element74.item.JetpackItem;
import com.dougg865.element74.item.ShieldEmitterItem;
import com.dougg865.element74.item.GauntletItem;
import com.dougg865.element74.item.NailGunItem;
import com.dougg865.element74.item.SawLauncherItem;
import com.dougg865.element74.item.StickyMineItem;
import com.dougg865.element74.item.WolframTokenItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ModItems {
    private static final Map<String, Item> ALL = new LinkedHashMap<>();

    private static final int ENCHANTABILITY = 14;

    public static final Item SAW_LAUNCHER = add("saw_launcher", SawLauncherItem::new, p -> tool(p, 500));
    public static final Item SAW_BLADE = add("saw_blade");
    public static final Item NAIL_GUN = add("nail_gun", NailGunItem::new, p -> tool(p, 800));
    public static final Item NAIL = add("nail");
    public static final Item HYDRAULIC_GAUNTLET = add("hydraulic_gauntlet", GauntletItem::new, p -> tool(p, 500).attributes(ItemAttributeModifiers.builder()
            .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 4, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
            .add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.4, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
            .build()));
    public static final Item WOLFRAM_TOKEN = add("wolfram_token", WolframTokenItem::new, p -> p);
    public static final Item STICKY_MINE = add("sticky_mine", StickyMineItem::new, p -> p.stacksTo(16));
    public static final Item SHIELD_EMITTER = add("shield_emitter", ShieldEmitterItem::new, p -> p.stacksTo(1));
    public static final Item JETPACK = add("jetpack", JetpackItem::new, p -> tool(p, 600).component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.CHEST)
            // Sin capas de armadura: se dibuja aparte, pero sin declararlo el juego no la pasa al dibujo del jugador.
            .setAsset(ResourceKey.create(EquipmentAssets.ROOT_ID, Element74.id("jetpack"))).build()));
    public static final Item DRONE = add("drone", DroneItem::new, p -> p.durability(DroneItem.DURABILITY).repairable(tag("repairs_drone")));
    public static final Item RAW_WOLFRAM = add("raw_wolfram");
    public static final Item WOLFRAM_INGOT = add("wolfram_ingot");
    public static final Item WOLFRAM_NUGGET = add("wolfram_nugget");
    public static final Item WOLFRAM_PLATE = add("wolfram_plate");
    public static final Item WOLFRAM_GEAR = add("wolfram_gear");
    public static final Item ENERGY_CORE = add("energy_core");
    public static final Item DEEPSLATE_WOLFRAM_ORE = add("deepslate_wolfram_ore", p -> new BlockItem(ModBlocks.DEEPSLATE_WOLFRAM_ORE, p), Item.Properties::useBlockDescriptionPrefix);
    public static final Item WOLFRAM_BLOCK = add("wolfram_block", p -> new BlockItem(ModBlocks.WOLFRAM_BLOCK, p), Item.Properties::useBlockDescriptionPrefix);

    private ModItems() {}

    private static Item.Properties tool(Item.Properties properties, int durability) {
        return properties.durability(durability).enchantable(ENCHANTABILITY).repairable(tag("repairs_tools"));
    }

    private static TagKey<Item> tag(String name) {
        return TagKey.create(Registries.ITEM, Element74.id(name));
    }

    private static Item add(String name) {
        return add(name, Item::new, p -> p);
    }

    private static Item add(String name, Function<Item.Properties, Item> factory, UnaryOperator<Item.Properties> settings) {
        Item item = factory.apply(settings.apply(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Element74.id(name)))));
        ALL.put(name, item);
        return item;
    }

    public static void register(Registrar<Item> r) {
        ALL.forEach(r::register);
    }

    public static CreativeModeTab createTab() {
        return CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                .title(Component.translatable("itemGroup.element74"))
                .icon(() -> new ItemStack(SAW_LAUNCHER))
                .displayItems((params, out) -> {
                    ALL.values().forEach(out::accept);
                    params.holders().lookupOrThrow(Registries.ENCHANTMENT).listElements()
                            .filter(e -> e.key().identifier().getNamespace().equals(Element74.MOD_ID))
                            .forEach(e -> out.accept(EnchantmentHelper.createBook(new EnchantmentInstance(e, e.value().getMaxLevel()))));
                })
                .build();
    }
}
