package com.dougg865.element74.client;

import net.minecraft.world.item.Item;
import com.dougg865.element74.registry.ModItems;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

/** Giro de la sierra. */
public final class BladeSpin {
    /**
     * Grados por tick. Los dientes se repiten cada 30 grados: si entre dos fotogramas gira cerca de eso o de la mitad,
     * parece parado o que va hacia atrás. Con 22 se ve girar bien desde unos 30 fotogramas por segundo.
     */
    public static final float SPEED = 22;
    private static final float ACCELERATION = 0.2F;
    private static float speed;
    private static float angle;
    private static float lastAngle;

    private BladeSpin() {}

    /** Sierra en mano: arranca al pulsar y se frena poco a poco al soltar. */
    static void tick(boolean running) {
        speed = Mth.lerp(ACCELERATION, speed, running ? SPEED : 0);
        if (speed < 0.1F) speed = 0;
        if (angle >= 360) angle -= 360;
        lastAngle = angle;
        angle += speed;
    }

    public static float power() {
        return speed / SPEED;
    }

    /** Tamaño del disco en tu arma: no está si no te quedan, y entra uno nuevo al final de la recarga. */
    public static float loaded() {
        return loaded(ModItems.SAW_LAUNCHER, ModItems.SAW_BLADE);
    }

    public static float loaded(Item weapon, Item ammo) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) return 1;
        if (!player.getAbilities().instabuild && player.getInventory().countItem(ammo) == 0) return 0;
        float cooldown = player.getCooldowns().getCooldownPercent(weapon, mc.getTimer().getGameTimeDeltaPartialTick(false));
        return Mth.clamp((0.5F - cooldown) / 0.3F, 0, 1);
    }

    public static float inHand(float partialTick) {
        return Mth.lerp(partialTick, lastAngle, angle);
    }
}
