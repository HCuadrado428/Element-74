package com.dougg865.element74.entity;

import com.dougg865.element74.Config;
import com.dougg865.element74.registry.ModBlocks;
import com.dougg865.element74.registry.ModEntities;
import com.dougg865.element74.registry.ModItems;
import com.dougg865.element74.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.Deque;

/** Espuma creciendo: en menos de un segundo llena el hueco, con quien haya dentro. */
public class FoamBlobEntity extends OwnedProjectile {
    private static final int GROW_TICKS = 12;

    private Deque<BlockPos> pending;

    public FoamBlobEntity(EntityType<? extends FoamBlobEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
        recoverable = false;
    }

    /** Si el centro cae dentro de un bloque, crece desde el punto del impacto. */
    static void burst(ServerLevel level, Vec3 center, Vec3 surface, Entity owner) {
        FoamBlobEntity blob = new FoamBlobEntity(ModEntities.FOAM_BLOB, level);
        blob.setOwner(owner);
        blob.setPos(blob.fits(BlockPos.containing(center)) ? center : surface);
        level.addFreshEntity(blob);
        blob.playSound(ModSounds.FOAM_BURST, 2, 1);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    protected Item asItem() {
        return ModItems.EMPTY_TUBE;
    }

    private boolean fits(BlockPos pos) {
        BlockState state = level().getBlockState(pos);
        return level().isInWorldBounds(pos) && level().isLoaded(pos) && state.canBeReplaced() && !state.hasBlockEntity() && (!(getOwner() instanceof Player player) || level().mayInteract(player, pos));
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel server)) return;
        if (pending == null) {
            Vec3 center = position();
            pending = new ArrayDeque<>(CellFlood.fill(blockPosition(), Config.get().foamBlocks, this::fits,
                    pos -> pos.getCenter().distanceToSqr(center) + Mth.square(pos.getCenter().y - center.y) * 0.3));
        }
        int batch = Math.max(1, Mth.ceil(Config.get().foamBlocks / (float) GROW_TICKS));
        for (int i = 0; i < batch && !pending.isEmpty(); i++) {
            BlockPos pos = pending.poll();
            if (!fits(pos)) continue;
            server.setBlockAndUpdate(pos, ModBlocks.FOAM.defaultBlockState());
            server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ModBlocks.FOAM.defaultBlockState()), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 3, 0.5, 0.5, 0.5, 0.05);
        }
        if (tickCount % 4 == 0) playSound(ModSounds.FOAM_BURST, 1, 0.8F + tickCount * 0.04F);
        if (pending.isEmpty()) discard();
    }
}
