package com.dougg865.element74.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

/** Llena huecos a partir de un punto, empezando por los más fáciles y sin atravesar paredes. Da lo mismo en cliente y servidor. */
final class CellFlood {
    private record Cell(BlockPos pos, double cost) {}

    private CellFlood() {}

    static Set<BlockPos> fill(BlockPos origin, int size, Predicate<BlockPos> open, ToDoubleFunction<BlockPos> cost) {
        Set<BlockPos> filled = new LinkedHashSet<>();
        Set<BlockPos> seen = new HashSet<>();
        PriorityQueue<Cell> queue = new PriorityQueue<>((a, b) -> a.cost != b.cost ? Double.compare(a.cost, b.cost) : a.pos.compareTo(b.pos));
        seen.add(origin);
        if (open.test(origin)) queue.add(new Cell(origin, 0));
        while (!queue.isEmpty() && filled.size() < size) {
            BlockPos pos = queue.poll().pos;
            filled.add(pos);
            for (Direction side : Direction.values()) {
                BlockPos next = pos.relative(side);
                if (seen.add(next) && open.test(next)) queue.add(new Cell(next, cost.applyAsDouble(next)));
            }
        }
        return filled;
    }
}
