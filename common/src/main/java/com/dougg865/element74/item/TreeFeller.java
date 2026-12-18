package com.dougg865.element74.item;

import com.dougg865.element74.registry.ModSounds;
import com.dougg865.element74.Config;
import com.dougg865.element74.Feats;
import com.dougg865.element74.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/** Sierra en mano contra un tronco: corta el árbol entero, de abajo arriba. */
public final class TreeFeller {
    private static final double REACH = 4.5;
    private static final int PULSES = 3;
    private static final int MAX_SPREAD = 10;
    /** Con menos hojas naturales alrededor no es un árbol: puede ser una casa, y solo cae el tronco tocado. */
    private static final int MIN_LEAVES = 4;
    private static final int FELL_TICKS = 20;

    private static final class Cut {
        BlockPos pos;
        int pulses;
        long last;
    }

    private record Job(Deque<BlockPos> logs, int perTick) {}

    private static final Map<ServerPlayer, Cut> CUTS = new WeakHashMap<>();
    private static final Map<ServerPlayer, Job> JOBS = new WeakHashMap<>();

    private TreeFeller() {}

    /** Un pulso de sierra. Devuelve verdadero si hay un tronco delante. */
    static boolean saw(ServerPlayer player) {
        if (JOBS.containsKey(player)) return true;
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        BlockHitResult hit = level.clip(new ClipContext(eye, eye.add(player.getLookAngle().scale(REACH)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        if (hit.getType() != HitResult.Type.BLOCK) return false;
        BlockPos pos = hit.getBlockPos();
        BlockState state = level.getBlockState(pos);
        if (!state.is(BlockTags.LOGS) || !player.mayBuild() || !player.mayInteract(level, pos)) return false;

        Cut cut = CUTS.computeIfAbsent(player, p -> new Cut());
        long now = level.getGameTime();
        if (!pos.equals(cut.pos) || now - cut.last > SawLauncherItem.GRIND_INTERVAL * 2L) {
            cut.pos = pos;
            cut.pulses = 0;
        }
        cut.last = now;
        cut.pulses++;
        int crackId = -1 - player.getId();
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), hit.getLocation().x, hit.getLocation().y, hit.getLocation().z, 14, 0.15, 0.15, 0.15, 0.1);
        if (cut.pulses < PULSES) {
            level.destroyBlockProgress(crackId, pos, cut.pulses * 9 / PULSES);
            return true;
        }
        level.destroyBlockProgress(crackId, pos, -1);
        CUTS.remove(player);
        fell(player, pos);
        return true;
    }

    public static void fell(ServerPlayer player, BlockPos start) {
        ServerLevel level = player.serverLevel();
        List<BlockPos> logs = findTree(level, start);
        ItemStack launcher = player.getMainHandItem();
        launcher.hurtAndBreak(1 + logs.size() / 8, player, p -> p.broadcastBreakEvent(EquipmentSlot.MAINHAND));
        if (logs.size() > Config.get().logsPerDisc) {
            if (!player.getAbilities().instabuild) {
                Ammo.find(player, ModItems.SAW_BLADE).shrink(1);
                player.displayClientMessage(Component.translatable("message.element74.disc_worn_out"), true);
            }
            level.playSound(null, player.blockPosition(), ModSounds.SAW_BREAK, SoundSource.PLAYERS, 1, 1);
            Feats.award(player, Feats.LUMBERJACK);
        }
        JOBS.put(player, new Job(new ArrayDeque<>(logs), Math.max(1, (logs.size() + FELL_TICKS - 1) / FELL_TICKS)));
    }

    public static void tick(ServerPlayer player) {
        Job job = JOBS.get(player);
        if (job == null) return;
        boolean stop = !(player.getMainHandItem().getItem() instanceof SawLauncherItem) || !player.isAlive();
        for (int i = 0; i < job.perTick() && !stop && !job.logs().isEmpty(); i++) {
            BlockPos pos = job.logs().poll();
            // Por el camino normal de romper bloques, para respetar zonas protegidas por otros mods.
            if (player.level().getBlockState(pos).is(BlockTags.LOGS)) player.gameMode.destroyBlock(pos);
        }
        if (stop || job.logs().isEmpty()) JOBS.remove(player);
    }

    static List<BlockPos> findTree(ServerLevel level, BlockPos start) {
        Set<BlockPos> logs = new HashSet<>();
        Set<BlockPos> leaves = new HashSet<>();
        Deque<BlockPos> open = new ArrayDeque<>();
        logs.add(start);
        open.add(start);
        while (!open.isEmpty() && logs.size() < Config.get().maxTreeLogs) {
            BlockPos at = open.poll();
            for (BlockPos next : BlockPos.betweenClosed(at.offset(-1, -1, -1), at.offset(1, 1, 1))) {
                if (Math.abs(next.getX() - start.getX()) > MAX_SPREAD || Math.abs(next.getZ() - start.getZ()) > MAX_SPREAD || !level.isLoaded(next)) continue;
                BlockState state = level.getBlockState(next);
                if (state.is(BlockTags.LOGS)) {
                    BlockPos found = next.immutable();
                    if (logs.size() < Config.get().maxTreeLogs && logs.add(found)) open.add(found);
                } else if (isNaturalLeaf(state)) {
                    leaves.add(next.immutable());
                }
            }
        }
        if (leaves.size() < MIN_LEAVES) return List.of(start);
        List<BlockPos> sorted = new ArrayList<>(logs);
        sorted.sort(Comparator.comparingInt(BlockPos::getY));
        return sorted;
    }

    private static boolean isNaturalLeaf(BlockState state) {
        if (state.is(BlockTags.WART_BLOCKS)) return true;
        return state.is(BlockTags.LEAVES) && !(state.hasProperty(LeavesBlock.PERSISTENT) && state.getValue(LeavesBlock.PERSISTENT));
    }
}
