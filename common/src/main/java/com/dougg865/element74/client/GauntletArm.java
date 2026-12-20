package com.dougg865.element74.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** El guantelete en primera persona, colocado donde iría la mano vacía del juego. El brazo no se dibuja. */
public final class GauntletArm {
    private GauntletArm() {}

    public static void render(AbstractClientPlayer player, ItemStack stack, boolean right, float charge, float punch, float equip, float shake,
                              PoseStack pose, MultiBufferSource buffers, int light) {
        if (!(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player) instanceof PlayerRenderer renderer)) return;
        PlayerModel<?> model = renderer.getModel();
        float side = right ? 1 : -1;
        float pull = Recoil.smooth(charge);
        // Al cargar, el codo va hacia atrás; al golpear, el brazo sale hacia la mira.
        pose.translate(side * (0.06F * pull - 0.26F * punch) + shake, 0.02F * pull + 0.2F * punch + shake, 0.24F * pull - 0.42F * punch);
        pose.mulPose(Axis.YP.rotationDegrees(side * 10 * punch));
        // Desde aquí, la postura de la mano vacía del juego.
        pose.translate(side * 0.64F, -0.6F - 0.6F * equip, -0.72F);
        pose.mulPose(Axis.YP.rotationDegrees(side * 45));
        pose.translate(-side, 3.6F, 3.5F);
        pose.mulPose(Axis.ZP.rotationDegrees(side * 120));
        pose.mulPose(Axis.XP.rotationDegrees(200));
        pose.mulPose(Axis.YP.rotationDegrees(side * -135));
        pose.translate(side * 5.6F, 0, 0);

        ModelPart arm = right ? model.rightArm : model.leftArm;
        PartPose before = arm.storePose();
        arm.resetPose();
        arm.translateAndRotate(pose);
        arm.loadPose(before);
        pose.mulPose(Axis.XP.rotationDegrees(-90));
        pose.mulPose(Axis.YP.rotationDegrees(180));
        pose.translate(side / 16, 0.125F, -0.625F);
        Minecraft.getInstance().getItemRenderer().renderStatic(player, stack, right ? ItemDisplayContext.THIRD_PERSON_RIGHT_HAND : ItemDisplayContext.THIRD_PERSON_LEFT_HAND,
                !right, pose, buffers, player.level(), light, OverlayTexture.NO_OVERLAY, player.getId());
    }
}
