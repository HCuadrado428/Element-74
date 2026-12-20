package com.dougg865.element74.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.player.PlayerModelPart;

/** En primera persona, el brazo del jugador metido en el guantelete. */
public final class WornArm {
    private static final float THICKNESS = 1.5F;
    private static final float LENGTH = 2.6F;
    /** Lo que se alarga con el brazo estirado del todo, para que no se vea dónde acaba. */
    private static final float REACH = 2.6F;
    /** Hasta dónde llega la mano por dentro, en el modelo del guantelete. */
    private static final float HAND = 9 / 16F;

    /** De 0 a 1: lo estirado que va el puñetazo. */
    public static float punch;

    private WornArm() {}

    public static void render(boolean right, PoseStack pose, MultiBufferSource buffers, int light) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || player.isInvisible() || !(mc.getEntityRenderDispatcher().getRenderer(player) instanceof PlayerRenderer renderer)) return;
        PlayerModel<?> model = renderer.getModel();
        float length = LENGTH + REACH * punch;
        pose.pushPose();
        pose.translate(0.5F, 0.5F, HAND + 10 / 16F * length);
        pose.mulPose(Axis.XP.rotationDegrees(-90));
        pose.scale(THICKNESS, length, THICKNESS);
        pose.translate((right ? 1 : -1) / 16F, 0, 0);
        var skin = player.getSkin().texture();
        part(right ? model.rightArm : model.leftArm, pose, buffers, RenderType.entitySolid(skin), light);
        if (player.isModelPartShown(right ? PlayerModelPart.RIGHT_SLEEVE : PlayerModelPart.LEFT_SLEEVE)) {
            part(right ? model.rightSleeve : model.leftSleeve, pose, buffers, RenderType.entityTranslucent(skin), light);
        }
        pose.popPose();
    }

    /** Se dibuja recta, y se deja el modelo como estaba. */
    private static void part(ModelPart part, PoseStack pose, MultiBufferSource buffers, RenderType type, int light) {
        PartPose before = part.storePose();
        boolean visible = part.visible;
        part.loadPose(PartPose.ZERO);
        part.visible = true;
        part.render(pose, buffers.getBuffer(type), light, OverlayTexture.NO_OVERLAY);
        part.visible = visible;
        part.loadPose(before);
    }
}
