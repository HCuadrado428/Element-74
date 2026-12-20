package com.dougg865.element74.registry;

import com.dougg865.element74.block.NapalmFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ModBlocks {
    public static final Block WOLFRAM_BLOCK = new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.NETHERITE_BLOCK).strength(10, 600));
    public static final Block NAPALM_FIRE = new NapalmFireBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.FIRE).noLootTable());

    private ModBlocks() {}

    public static void register(Registrar<Block> r) {
        r.register("wolfram_block", WOLFRAM_BLOCK);
        r.register("napalm_fire", NAPALM_FIRE);
    }
}
