package com.dougg865.element74.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** El guantelete en primera persona: el brazo del juego, tal cual, con el guantelete puesto como se ve desde fuera. */
public final class GauntletArm {
    private GauntletArm() {}

    public static void render(AbstractClientPlayer player, ItemStack stack, boolean right, float charge, float punch, float equip, float shake,
                              PoseStack pose, MultiBufferSource buffers, int light) {
        if (!(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player) instanceof PlayerRenderer renderer)) return;
        PlayerModel<?> model = renderer.getModel();
        float side = right ? 1 : -1;
        float pull = Recoil.smooth(charge);
        // Al cargar, el codo va hacia atrás; al golpear, el brazo sale hacia la mira.
        pose.translate(side * (0.12F * pull - 0.26F * punch) + shake, -0.08F * pull + 0.2F * punch + shake, 0.28F * pull - 0.42F * punch);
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
        if (!player.isInvisible()) {
            var skin = player.getSkin().texture();
            part(arm, pose, buffers, RenderType.entitySolid(skin), light);
            if (player.isModelPartShown(right ? PlayerModelPart.RIGHT_SLEEVE : PlayerModelPart.LEFT_SLEEVE)) {
                part(right ? model.rightSleeve : model.leftSleeve, pose, buffers, RenderType.entityTranslucent(skin), light);
            }
        }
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

    /** En la postura de reposo, y dejando el modelo como estaba. */
    private static void part(ModelPart part, PoseStack pose, MultiBufferSource buffers, RenderType type, int light) {
        PartPose before = part.storePose();
        boolean visible = part.visible;
        part.resetPose();
        part.visible = true;
        part.render(pose, buffers.getBuffer(type), light, OverlayTexture.NO_OVERLAY);
        part.visible = visible;
        part.loadPose(before);
    }
}
