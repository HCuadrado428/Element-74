package com.dougg865.element74.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** El guantelete en primera persona: recto, y todo el movimiento en línea recta. El brazo no se dibuja. */
public final class GauntletArm {
    private static final float SCALE = 0.6F;
    private static final float HELD_SCALE = 0.6F, HELD_UP = -0.05F, HELD_FORWARD = -0.25F;

    private GauntletArm() {}

    public static void render(AbstractClientPlayer player, ItemStack stack, ItemStack held, boolean right, float charge, float punch, float equip, float shake,
                              PoseStack pose, MultiBufferSource buffers, int light) {
        float side = right ? 1 : -1;
        float pull = Recoil.smooth(charge);
        // Al cargar, recto hacia atrás; al golpear, recto hacia la mira.
        pose.translate(side * (0.5F - 0.22F * punch) + shake, -0.46F - 0.6F * equip - 0.12F * punch + shake, -0.7F + 0.2F * pull - 0.3F * punch);
        pose.scale(SCALE, SCALE, SCALE);
        Minecraft.getInstance().getItemRenderer().renderStatic(player, stack, ItemDisplayContext.NONE, !right, pose, buffers, player.level(), light, OverlayTexture.NO_OVERLAY, player.getId());
        if (held.isEmpty()) return;
        // Lo que lleva en esa mano, en pequeño dentro del puño.
        pose.translate(0, HELD_UP, HELD_FORWARD);
        pose.scale(HELD_SCALE, HELD_SCALE, HELD_SCALE);
        Minecraft.getInstance().getItemRenderer().renderStatic(player, held, ItemDisplayContext.GROUND, !right, pose, buffers, player.level(), light, OverlayTexture.NO_OVERLAY, player.getId() + 1);
    }
}
