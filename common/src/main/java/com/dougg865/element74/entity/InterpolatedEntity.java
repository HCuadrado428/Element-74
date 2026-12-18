package com.dougg865.element74.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.level.Level;

/** Entidad que mueve el servidor y que el cliente suaviza entre un aviso y el siguiente. */
public abstract class InterpolatedEntity extends OwnedProjectile {
    private final InterpolationHandler interpolation = new InterpolationHandler(this, 3);

    protected InterpolatedEntity(EntityType<? extends InterpolatedEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public InterpolationHandler getInterpolation() {
        return interpolation;
    }

    protected void interpolate() {
        interpolation.interpolate();
    }
}
