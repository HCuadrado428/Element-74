package com.dougg865.element74.client;

import net.minecraft.client.Minecraft;
import com.dougg865.element74.item.JetpackItem;
import com.dougg865.element74.network.JetpackPayload;
import com.dougg865.element74.platform.Platform;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

/** Saltar en el aire impulsa; mantenerlo al caer planea; agacharse en el aire cae en picado. */
final class JetpackControls {
    private static final double GLIDE_FALL = 0.12;
    private static boolean jumpBefore;
    private static final double SLAM_SPEED = 1.9;
    private static boolean gliding;
    private static boolean sneakBefore;
    private static boolean slamming;
    private static int airTicks;
    private static int used;

    private JetpackControls() {}

    /** Impulsos que quedan, o -1 si no toca enseñarlos. */
    static int boostsLeft() {
        LocalPlayer player = Minecraft.getInstance().player;
        return airTicks > 2 && player != null && JetpackItem.isWearing(player) && !player.getAbilities().flying ? JetpackItem.maxBoosts(player) - used : -1;
    }

    static boolean isGliding() {
        return gliding;
    }

    static void tick(LocalPlayer player) {
        boolean jump = player.input.jumping;
        boolean pressed = jump && !jumpBefore;
        jumpBefore = jump;
        if (player.onGround() || player.isInWater() || player.onClimbable() || player.isPassenger()) {
            airTicks = 0;
            used = 0;
            slamming = false;
        } else {
            airTicks++;
        }
        boolean canFly = airTicks > 2 && JetpackItem.isWearing(player) && !player.getAbilities().flying && !player.isSpectator();
        if (canFly && pressed && used < JetpackItem.maxBoosts(player)) {
            used++;
            slamming = false;
            boost(player);
        }
        boolean sneak = player.input.shiftKeyDown;
        if (canFly && airTicks > 4 && sneak && !sneakBefore && !slamming && JetpackItem.canDive(player)) {
            slamming = true;
            Platform.INSTANCE.sendToServer(new JetpackPayload(JetpackPayload.SLAM));
        }
        sneakBefore = sneak;
        if (!canFly) slamming = false;
        if (slamming) {
            Vec3 v = player.getDeltaMovement();
            player.setDeltaMovement(v.x * 0.6, -SLAM_SPEED, v.z * 0.6);
        }
        boolean glide = canFly && jump && !slamming && player.getDeltaMovement().y < 0;
        if (glide) {
            Vec3 v = player.getDeltaMovement();
            player.setDeltaMovement(v.x * 1.02, Math.max(v.y, -GLIDE_FALL), v.z * 1.02);
        }
        if (glide != gliding) {
            gliding = glide;
            Platform.INSTANCE.sendToServer(new JetpackPayload(glide ? JetpackPayload.GLIDE : JetpackPayload.STOP));
        }
    }

    private static void boost(LocalPlayer player) {
        float forward = player.input.forwardImpulse;
        float left = player.input.leftImpulse;
        double yaw = Math.toRadians(player.getYRot());
        Vec3 push = new Vec3(left * Math.cos(yaw) - forward * Math.sin(yaw), 0, forward * Math.cos(yaw) + left * Math.sin(yaw));
        if (push.lengthSqr() > 1) push = push.normalize();
        Vec3 v = player.getDeltaMovement();
        player.setDeltaMovement(v.x * 0.5 + push.x * 0.6, 0.62, v.z * 0.5 + push.z * 0.6);
        Platform.INSTANCE.sendToServer(new JetpackPayload(JetpackPayload.BOOST));
    }
}
