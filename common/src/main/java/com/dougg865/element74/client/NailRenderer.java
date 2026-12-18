package com.dougg865.element74.client;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import com.dougg865.element74.Element74;
import com.dougg865.element74.entity.NailEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/** Dos planos en cruz a lo largo y la cabeza por detrás, como una flecha. */
public class NailRenderer extends EntityRenderer<NailEntity, NailRenderer.State> {
    private static final Identifier TEXTURE = Element74.id("textures/entity/nail.png");
    private static final float LENGTH = 0.36F;
    private static final float WIDTH = 0.09F;

    public NailRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    static final class State extends EntityRenderState {
        float yaw;
        float pitch;
        boolean stuck;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(NailEntity nail, State state, float partialTick) {
        super.extractRenderState(nail, state, partialTick);
        state.yaw = Mth.rotLerp(partialTick, nail.yRotO, nail.getYRot());
        state.pitch = Mth.lerp(partialTick, nail.xRotO, nail.getXRot());
        state.stuck = nail.isStuck();
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
        int light = state.stuck ? state.lightCoords : LightTexture.FULL_BRIGHT;
        pose.pushPose();
        pose.translate(0, state.boundingBoxHeight / 2, 0);
        pose.mulPose(Axis.YP.rotationDegrees(state.yaw - 90));
        pose.mulPose(Axis.ZP.rotationDegrees(state.pitch));
        pose.mulPose(Axis.XP.rotationDegrees(45));
        for (int i = 0; i < 2; i++) {
            pose.mulPose(Axis.XP.rotationDegrees(90));
            // La textura va de la cabeza (izquierda) a la punta (derecha); abajo a la izquierda, la cabeza de frente.
            out.submitCustomGeometry(pose, RenderTypes.entityCutoutNoCull(TEXTURE), (last, vertices) -> {
                vertex(last, vertices, -LENGTH, -WIDTH, 0, 0, 0.3125F, light);
                vertex(last, vertices, LENGTH, -WIDTH, 0, 1, 0.3125F, light);
                vertex(last, vertices, LENGTH, WIDTH, 0, 1, 0, light);
                vertex(last, vertices, -LENGTH, WIDTH, 0, 0, 0, light);
            });
        }
        out.submitCustomGeometry(pose, RenderTypes.entityCutoutNoCull(TEXTURE), (last, vertices) -> {
            vertex(last, vertices, -LENGTH, -WIDTH, -WIDTH, 0, 0.5F, light);
            vertex(last, vertices, -LENGTH, -WIDTH, WIDTH, 0.3125F, 0.5F, light);
            vertex(last, vertices, -LENGTH, WIDTH, WIDTH, 0.3125F, 0.8125F, light);
            vertex(last, vertices, -LENGTH, WIDTH, -WIDTH, 0, 0.8125F, light);
        });
        pose.popPose();
        super.submit(state, pose, out, camera);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer out, float x, float y, float z, float u, float v, int light) {
        out.addVertex(pose, x, y, z).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0, 1, 0);
    }
}
