package com.dougg865.element74.registry;

import com.dougg865.element74.Element74;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ModBlocks {
    public static final Block DEEPSLATE_WOLFRAM_ORE = new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_DIAMOND_ORE).setId(key("deepslate_wolfram_ore")));
    public static final Block WOLFRAM_BLOCK = new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.NETHERITE_BLOCK).strength(10, 600).setId(key("wolfram_block")));

    private ModBlocks() {}

    private static ResourceKey<Block> key(String name) {
        return ResourceKey.create(Registries.BLOCK, Element74.id(name));
    }

    public static void register(Registrar<Block> r) {
        r.register("deepslate_wolfram_ore", DEEPSLATE_WOLFRAM_ORE);
        r.register("wolfram_block", WOLFRAM_BLOCK);
    }
}
