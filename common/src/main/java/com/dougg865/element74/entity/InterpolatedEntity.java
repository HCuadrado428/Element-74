package com.dougg865.element74.entity;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** Entidad que mueve el servidor y que el cliente suaviza entre un aviso y el siguiente. */
public abstract class InterpolatedEntity extends OwnedProjectile {
    private int steps;
    private double toX, toY, toZ;
    private float toYaw;

    protected InterpolatedEntity(EntityType<? extends InterpolatedEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps, boolean teleport) {
        toX = x;
        toY = y;
        toZ = z;
        toYaw = yRot;
        this.steps = 3;
    }

    protected void interpolate() {
        if (steps <= 0) return;
        double f = 1.0 / steps--;
        setPos(Mth.lerp(f, getX(), toX), Mth.lerp(f, getY(), toY), Mth.lerp(f, getZ(), toZ));
        setYRot(Mth.rotLerp((float) f, getYRot(), toYaw));
    }
}
