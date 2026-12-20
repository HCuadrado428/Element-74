package com.dougg865.element74.entity;

import net.minecraft.world.phys.AABB;

/** Algo en lo que rebotan los disparos de su dueño hacia un enemigo: una moneda, o el dron sujetando una. */
public interface Relay {
    boolean relays(OwnedProjectile shot);

    AABB relayBox();

    /** Ha desviado un disparo. */
    void onRelay(OwnedProjectile shot);
}
