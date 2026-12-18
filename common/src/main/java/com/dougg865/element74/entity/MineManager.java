package com.dougg865.element74.entity;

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

    public static List<StickyMineEntity> minesOf(ServerPlayer player) {
        List<StickyMineEntity> mines = new ArrayList<>();
        for (ServerLevel level : player.level().getServer().getAllLevels()) {
            mines.addAll(level.getEntities(ModEntities.STICKY_MINE, m -> m.isAlive() && m.isOwnedBy(player.getUUID())));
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
}
