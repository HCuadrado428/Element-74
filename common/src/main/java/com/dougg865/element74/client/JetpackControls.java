package com.dougg865.element74.client;

import com.dougg865.element74.item.JetpackItem;
import com.dougg865.element74.network.JetpackPayload;
import com.dougg865.element74.platform.Platform;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

/** Saltar en el aire impulsa; mantenerlo al caer planea. */
final class JetpackControls {
    private static final double GLIDE_FALL = 0.12;
    private static boolean jumpBefore;
    private static boolean gliding;
    private static int airTicks;
    private static int used;

    private JetpackControls() {}

    static void tick(LocalPlayer player) {
        boolean jump = player.input.jumping;
        boolean pressed = jump && !jumpBefore;
        jumpBefore = jump;
        if (player.onGround() || player.isInWater() || player.onClimbable() || player.isPassenger()) {
            airTicks = 0;
            used = 0;
        } else {
            airTicks++;
        }
        boolean canFly = airTicks > 2 && JetpackItem.isWearing(player) && !player.getAbilities().flying && !player.isSpectator();
        if (canFly && pressed && used < JetpackItem.BOOSTS) {
            used++;
            boost(player);
        }
        boolean glide = canFly && jump && player.getDeltaMovement().y < 0;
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
