package com.dougg865.element74.registry;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import com.dougg865.element74.block.FoamBlock;
import com.dougg865.element74.block.NapalmFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ModBlocks {
    public static final Block WOLFRAM_BLOCK = new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.NETHERITE_BLOCK).strength(10, 600));
    public static final Block NAPALM_FIRE = new NapalmFireBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.FIRE).noLootTable());
    public static final Block FOAM = new FoamBlock(BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.8F).sound(SoundType.HONEY_BLOCK).noLootTable()
            .isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false).isValidSpawn((state, level, pos, type) -> false));

    private ModBlocks() {}

    public static void register(Registrar<Block> r) {
        r.register("wolfram_block", WOLFRAM_BLOCK);
        r.register("napalm_fire", NAPALM_FIRE);
        r.register("foam", FOAM);
    }
}
