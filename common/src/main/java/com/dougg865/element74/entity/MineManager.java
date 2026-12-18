package com.dougg865.element74.entity;

import net.minecraft.network.chat.Component;
import com.dougg865.element74.Config;
import com.dougg865.element74.registry.ModEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Minas activas de cada jugador, en todas las dimensiones cargadas. */
public final class MineManager {
    private MineManager() {}

    /** Ticks en los que se reparten las ocultas: parece a la vez y el servidor no se atraganta. */
    private static final int WAVE_TICKS = 10;
    private static final int MIN_PER_TICK = 100;

    public static List<StickyMineEntity> minesOf(ServerPlayer player) {
        return minesOf(player, false);
    }

    public static List<StickyMineEntity> hiddenMinesOf(ServerPlayer player) {
        return minesOf(player, true);
    }

    private static List<StickyMineEntity> minesOf(ServerPlayer player, boolean hidden) {
        List<StickyMineEntity> mines = new ArrayList<>();
        for (ServerLevel level : player.level().getServer().getAllLevels()) {
            mines.addAll(level.getEntities(ModEntities.STICKY_MINE, m -> m.isAlive() && m.isHidden() == hidden && m.isOwnedBy(player.getUUID())));
        }
        mines.sort(Comparator.comparingInt(m -> -m.age()));
        return mines;
    }

    /** Deja sitio para una mina más: las más antiguas caen como objeto. */
    public static void makeRoom(ServerPlayer player) {
        List<StickyMineEntity> mines = minesOf(player);
        for (int i = 0; i <= mines.size() - Config.get().maxMinesPerPlayer; i++) mines.get(i).dropAsItem();
    }

    /** Solo la más antigua que siga pegada. */
    public static boolean detonateNext(ServerPlayer player) {
        for (StickyMineEntity mine : minesOf(player)) {
            if (mine.isAttached()) {
                mine.prime();
                return true;
            }
        }
        return false;
    }

    public static int detonateAll(ServerPlayer player) {
        int count = 0;
        for (StickyMineEntity mine : minesOf(player)) {
            if (mine.isAttached()) {
                mine.prime();
                count++;
            }
        }
        return count;
    }

    /** Todas las ocultas de golpe, en una onda muy rápida que sale de ti. */
    public static int detonateHidden(ServerPlayer player) {
        List<StickyMineEntity> mines = hiddenMinesOf(player);
        mines.sort(Comparator.comparingDouble(m -> m.distanceToSqr(player)));
        int perTick = Math.max(MIN_PER_TICK, (mines.size() + WAVE_TICKS - 1) / WAVE_TICKS);
        for (int i = 0; i < mines.size(); i++) {
            StickyMineEntity mine = mines.get(i);
            // Donde no corre el tiempo, la cuenta atrás se quedaría esperando a que pase alguien.
            if (((ServerLevel) mine.level()).isPositionEntityTicking(mine.blockPosition())) mine.detonateIn(1 + i / perTick);
            else mine.detonate();
        }
        return mines.size();
    }

    public static void tellHidden(ServerPlayer player) {
        player.displayClientMessage(Component.translatable("message.element74.hidden_mines", hiddenMinesOf(player).size()), true);
    }
}
