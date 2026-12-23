package com.dougg865.element74.entity;

import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** La ruta que rodea varias minas: su contorno, a la distancia de la órbita. Con dos, una cápsula. */
final class MineTour {
    static final int MAX = 8;
    private static final int ARC_STEPS = 10;

    private MineTour() {}

    /**
     * Punto de la ruta. La vuelta se mide con el radio fijo: así el campo puede abrirse y cerrarse
     * sin que la sierra salte, porque solo cambia el tamaño de la ruta, no por dónde va en ella.
     */
    static Vec3 at(List<StickyMineEntity> mines, double radius, double baseRadius, double travelled, double share) {
        double laps = travelled / length(path(mines, baseRadius)) + share;
        laps -= Math.floor(laps);
        List<Vec3> path = path(mines, radius);
        double left = laps * length(path);
        for (int i = 0; i < path.size(); i++) {
            Vec3 a = path.get(i);
            Vec3 b = path.get((i + 1) % path.size());
            double step = a.distanceTo(b);
            if (left <= step) return step < 1.0E-6 ? a : a.lerp(b, left / step);
            left -= step;
        }
        return path.get(0);
    }

    private static double length(List<Vec3> path) {
        double length = 0;
        for (int i = 0; i < path.size(); i++) length += path.get(i).distanceTo(path.get((i + 1) % path.size()));
        return Math.max(length, 1.0E-6);
    }

    static List<Vec3> path(List<StickyMineEntity> mines, double radius) {
        // El plano de la ruta: el de las caras donde están pegadas. Si se contradicen, el suelo.
        Vec3 normal = Vec3.ZERO;
        Vec3 middle = Vec3.ZERO;
        List<Vec3> centers = new ArrayList<>();
        for (StickyMineEntity mine : mines) {
            Vec3 face = Vec3.atLowerCornerOf(mine.face().getNormal());
            normal = normal.add(face);
            Vec3 center = mine.center().add(face.scale(0.35));
            centers.add(center);
            middle = middle.add(center);
        }
        normal = normal.lengthSqr() < 0.25 ? new Vec3(0, 1, 0) : normal.normalize();
        middle = middle.scale(1.0 / centers.size());
        Vec3 u = Math.abs(normal.y) > 0.9 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        u = u.subtract(normal.scale(u.dot(normal))).normalize();
        Vec3 w = normal.cross(u);
        int n = centers.size();
        double[] x = new double[n], y = new double[n], h = new double[n];
        for (int i = 0; i < n; i++) {
            Vec3 d = centers.get(i).subtract(middle);
            x[i] = d.dot(u);
            y[i] = d.dot(w);
            h[i] = d.dot(normal);
        }
        int[] hull = hull(x, y);
        List<Vec3> path = new ArrayList<>();
        for (int k = 0; k < hull.length; k++) {
            int prev = hull[(k + hull.length - 1) % hull.length], at = hull[k], next = hull[(k + 1) % hull.length];
            // Arco alrededor de cada esquina, de la normal del borde que llega a la del que sale.
            double from = Math.atan2(-(x[at] - x[prev]), y[at] - y[prev]);
            double to = Math.atan2(-(x[next] - x[at]), y[next] - y[at]);
            if (hull.length == 1) to = from + 2 * Math.PI;
            double turn = to - from;
            while (turn < 0) turn += 2 * Math.PI;
            if (hull.length == 2) turn = Math.PI;
            for (int s = 0; s <= ARC_STEPS; s++) {
                double angle = from + turn * s / ARC_STEPS;
                path.add(middle.add(u.scale(x[at] + radius * Math.cos(angle))).add(w.scale(y[at] + radius * Math.sin(angle))).add(normal.scale(h[at])));
            }
        }
        return path;
    }

    /** Envolvente convexa en sentido antihorario (cadena monótona). Índices de las esquinas. */
    private static int[] hull(double[] x, double[] y) {
        int n = x.length;
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) order[i] = i;
        java.util.Arrays.sort(order, (a, b) -> x[a] != x[b] ? Double.compare(x[a], x[b]) : Double.compare(y[a], y[b]));
        int[] out = new int[2 * n];
        int k = 0;
        for (int pass = 0; pass < 2; pass++) {
            int start = k;
            for (int j = 0; j < n; j++) {
                int i = order[pass == 0 ? j : n - 1 - j];
                while (k >= start + 2 && cross(x, y, out[k - 2], out[k - 1], i) <= 0) k--;
                out[k++] = i;
            }
            k--;
        }
        if (k < 1) k = 1;
        return java.util.Arrays.copyOf(out, k);
    }

    private static double cross(double[] x, double[] y, int o, int a, int b) {
        return (x[a] - x[o]) * (y[b] - y[o]) - (y[a] - y[o]) * (x[b] - x[o]);
    }
}
