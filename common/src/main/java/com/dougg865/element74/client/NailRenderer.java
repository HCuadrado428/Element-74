package com.dougg865.element74.client;

import com.dougg865.element74.Element74;
import com.dougg865.element74.entity.NailEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Dos planos en cruz a lo largo y la cabeza por detrás, como una flecha. */
public class NailRenderer extends EntityRenderer<NailEntity> {
    private static final ResourceLocation TEXTURE = Element74.id("textures/entity/nail.png");
    private static final float LENGTH = 0.36F;
    private static final float WIDTH = 0.09F;

    public NailRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(NailEntity nail, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        // Recién salido de la pistola taparía la pantalla.
        if (!nail.isStuck() && nail.tickCount < 2 && entityRenderDispatcher.camera.getEntity().distanceToSqr(nail) < 12) return;
        int glow = nail.isStuck() ? light : LightTexture.FULL_BRIGHT;
        VertexConsumer out = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        pose.pushPose();
        pose.translate(0, nail.getBbHeight() / 2, 0);
        pose.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(partialTick, nail.yRotO, nail.getYRot()) - 90));
        pose.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partialTick, nail.xRotO, nail.getXRot())));
        pose.mulPose(Axis.XP.rotationDegrees(45));
        for (int i = 0; i < 2; i++) {
            pose.mulPose(Axis.XP.rotationDegrees(90));
            PoseStack.Pose last = pose.last();
            // La textura va de la cabeza (izquierda) a la punta (derecha); abajo a la izquierda, la cabeza de frente.
            vertex(last, out, -LENGTH, -WIDTH, 0, 0, 0.3125F, glow);
            vertex(last, out, LENGTH, -WIDTH, 0, 1, 0.3125F, glow);
            vertex(last, out, LENGTH, WIDTH, 0, 1, 0, glow);
            vertex(last, out, -LENGTH, WIDTH, 0, 0, 0, glow);
        }
        PoseStack.Pose last = pose.last();
        vertex(last, out, -LENGTH, -WIDTH, -WIDTH, 0, 0.5F, glow);
        vertex(last, out, -LENGTH, -WIDTH, WIDTH, 0.3125F, 0.5F, glow);
        vertex(last, out, -LENGTH, WIDTH, WIDTH, 0.3125F, 0.8125F, glow);
        vertex(last, out, -LENGTH, WIDTH, -WIDTH, 0, 0.8125F, glow);
        pose.popPose();
        super.render(nail, yaw, partialTick, pose, buffers, light);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer out, float x, float y, float z, float u, float v, int light) {
        out.addVertex(pose, x, y, z).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0, 1, 0);
    }

    @Override
    public ResourceLocation getTextureLocation(NailEntity nail) {
        return TEXTURE;
    }
}
