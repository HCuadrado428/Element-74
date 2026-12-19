package com.dougg865.element74.registry;

import java.util.Set;
import com.dougg865.element74.entity.RocketEntity;
import com.dougg865.element74.item.DisposableLauncherItem;
import com.dougg865.element74.item.HarpoonGunItem;
import com.dougg865.element74.item.JetChestplateItem;
import net.minecraft.world.item.ArmorItem;
import com.dougg865.element74.item.WolframArmorItem;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.EnchantedBookItem;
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
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ModItems {
    private static final Map<String, Item> ALL = new LinkedHashMap<>();

    public static final Item SAW_LAUNCHER = add("saw_launcher", new SawLauncherItem(new Item.Properties().durability(500)));
    public static final Item SAW_BLADE = add("saw_blade", new Item(new Item.Properties()));
    public static final Item NAIL_GUN = add("nail_gun", new NailGunItem(new Item.Properties().durability(800)));
    public static final Item NAIL = add("nail", new Item(new Item.Properties()));
    public static final Item HYDRAULIC_GAUNTLET = add("hydraulic_gauntlet", new GauntletItem(new Item.Properties().durability(500)
            .attributes(SwordItem.createAttributes(Tiers.STONE, 3, -2.4F))));
    public static final Item WOLFRAM_TOKEN = add("wolfram_token", new WolframTokenItem(new Item.Properties()));
    public static final Item STICKY_MINE = add("sticky_mine", new StickyMineItem(new Item.Properties().stacksTo(16)));
    public static final Item SHIELD_EMITTER = add("shield_emitter", new ShieldEmitterItem(new Item.Properties().stacksTo(1)));
    public static final Item JETPACK = add("jetpack", new JetpackItem(new Item.Properties().durability(600)));
    public static final Item DRONE = add("drone", new DroneItem(new Item.Properties().durability(DroneItem.DURABILITY)));
    public static final Item HARPOON_GUN = add("harpoon_gun", new HarpoonGunItem(new Item.Properties().durability(300)));
    public static final Item HARPOON = add("harpoon", new Item(new Item.Properties().stacksTo(16)));
    public static final Item NAPALM_LAUNCHER = add("napalm_launcher", new DisposableLauncherItem(RocketEntity.Load.NAPALM, new Item.Properties().stacksTo(4)));
    public static final Item FOAM_LAUNCHER = add("foam_launcher", new DisposableLauncherItem(RocketEntity.Load.FOAM, new Item.Properties().stacksTo(4)));
    /** Piezas que se mueven aparte del modelo. Solo existen para dibujarlas: no salen en la pestaña. */
    public static final Item TUBE_PART = add("tube_part", new Item(new Item.Properties()));
    public static final Item NAIL_DRUM = add("nail_drum", new Item(new Item.Properties()));
    public static final Item GAUNTLET_FIST = add("gauntlet_fist", new Item(new Item.Properties()));
    public static final Item NAPALM_ROCKET = add("napalm_rocket", new Item(new Item.Properties()));
    public static final Item FOAM_ROCKET = add("foam_rocket", new Item(new Item.Properties()));
    public static final Item MINE_LEGS = add("mine_legs", new Item(new Item.Properties()));
    public static final Item EMITTER_PRONGS = add("emitter_prongs", new Item(new Item.Properties()));
    public static final Item EMITTER_CORE = add("emitter_core", new Item(new Item.Properties()));
    private static final Set<Item> PARTS = Set.of(MINE_LEGS, EMITTER_PRONGS, EMITTER_CORE, TUBE_PART, NAIL_DRUM, GAUNTLET_FIST, NAPALM_ROCKET, FOAM_ROCKET);
    public static final Item WOLFRAM_HELMET = add("wolfram_helmet", new WolframArmorItem(ArmorItem.Type.HELMET));
    public static final Item WOLFRAM_CHESTPLATE = add("wolfram_chestplate", new WolframArmorItem(ArmorItem.Type.CHESTPLATE));
    public static final Item WOLFRAM_LEGGINGS = add("wolfram_leggings", new WolframArmorItem(ArmorItem.Type.LEGGINGS));
    public static final Item WOLFRAM_BOOTS = add("wolfram_boots", new WolframArmorItem(ArmorItem.Type.BOOTS));
    public static final Item WOLFRAM_JET_CHESTPLATE = add("wolfram_jet_chestplate", new JetChestplateItem());
    public static final Item WOLFRAM_TEMPLATE = add("wolfram_upgrade_smithing_template", ModArmor.template());
    public static final Item RAW_WOLFRAM = add("raw_wolfram", new Item(new Item.Properties()));
    public static final Item WOLFRAM_INGOT = add("wolfram_ingot", new Item(new Item.Properties()));
    public static final Item WOLFRAM_NUGGET = add("wolfram_nugget", new Item(new Item.Properties()));
    public static final Item WOLFRAM_PLATE = add("wolfram_plate", new Item(new Item.Properties()));
    public static final Item WOLFRAM_GEAR = add("wolfram_gear", new Item(new Item.Properties()));
    public static final Item ENERGY_CORE = add("energy_core", new Item(new Item.Properties()));
    public static final Item WOLFRAM_BLOCK = add("wolfram_block", new BlockItem(ModBlocks.WOLFRAM_BLOCK, new Item.Properties()));

    private ModItems() {}

    private static Item add(String name, Item item) {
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
                    ALL.values().stream().filter(item -> !PARTS.contains(item)).forEach(out::accept);
                    params.holders().lookupOrThrow(Registries.ENCHANTMENT).listElements()
                            .filter(e -> e.key().location().getNamespace().equals(Element74.MOD_ID))
                            .forEach(e -> out.accept(EnchantedBookItem.createForEnchantment(new EnchantmentInstance(e, e.value().getMaxLevel()))));
                })
                .build();
    }
}
