package com.dougg865.element74.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Espuma endurecida. A quien pilla dentro no lo ahoga, pero no lo suelta hasta que la piquen. */
public class FoamBlock extends Block {
    private static final Vec3 GRIP = new Vec3(0.02, 0.02, 0.02);

    public FoamBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        entity.makeStuckInBlock(state, GRIP);
        entity.resetFallDistance();
    }
}
