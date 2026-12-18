package com.dougg865.element74;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Lo que en versiones posteriores del juego ya viene hecho. */
public final class Compat {
    private Compat() {}

    public static void consume(ItemStack stack, Player player) {
        if (!player.getAbilities().instabuild) stack.shrink(1);
    }

    public static double reach(Player player) {
        return player.getAbilities().instabuild ? 5 : 4.5;
    }

    /** Los clavos y las descargas no empujan. Aquí no hay etiqueta de daño para eso, así que se le devuelve el movimiento que llevaba. */
    public static boolean hurtInPlace(LivingEntity target, DamageSource source, float amount) {
        Vec3 before = target.getDeltaMovement();
        boolean hurt = target.hurt(source, amount);
        target.setDeltaMovement(before);
        return hurt;
    }
}
