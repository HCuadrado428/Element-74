package com.dougg865.element74.client;

import net.minecraft.client.renderer.LightTexture;
import com.dougg865.element74.Element74;
import com.dougg865.element74.entity.DroneEntity;
import com.dougg865.element74.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class DroneRenderer extends EntityRenderer<DroneEntity> {
    private static final ResourceLocation PROPELLER = Element74.id("textures/entity/propeller.png");
    private static final float PROPELLER_SPEED = 41;
    private final ItemRenderer items;
    private ItemStack body;
    private ItemStack mine;
    private ItemStack token;

    public DroneRenderer(EntityRendererProvider.Context context) {
        super(context);
        items = context.getItemRenderer();
    }

    @Override
    public void render(DroneEntity drone, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        if (body == null) {
            body = new ItemStack(ModItems.DRONE);
            mine = new ItemStack(ModItems.STICKY_MINE);
            token = new ItemStack(ModItems.WOLFRAM_TOKEN);
        }
        float time = drone.tickCount + partialTick;
        pose.pushPose();
        pose.translate(0, drone.getBbHeight() / 2 + Mth.sin(time * 0.12F) * 0.04F, 0);
        pose.mulPose(Axis.YP.rotationDegrees(180 - Mth.rotLerp(partialTick, drone.yRotO, drone.getYRot())));
        pose.scale(0.45F, 0.45F, 0.45F);
        items.renderStatic(body, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, pose, buffers, drone.level(), drone.getId());
        if (drone.carriesMine()) {
            pose.translate(0, -0.45, 0);
            items.renderStatic(mine, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, pose, buffers, drone.level(), drone.getId());
        }
        if (drone.holdsToken()) {
            pose.translate(0, -0.6, 0);
            pose.mulPose(Axis.YP.rotationDegrees(time * 6 % 360));
            items.renderStatic(token, ItemDisplayContext.NONE, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, pose, buffers, drone.level(), drone.getId());
        }
        pose.popPose();
        super.render(drone, yaw, partialTick, pose, buffers, light);
    }

    /** Hélices sobre el modelo del objeto, con su origen en una esquina. Giran solo en el dron desplegado. */
    public static void propellers(PoseStack pose, MultiBufferSource buffers, int light, int overlay, float time) {
        VertexConsumer vertices = buffers.getBuffer(RenderType.entityCutoutNoCull(PROPELLER));
        for (int i = 0; i < 4; i++) {
            pose.pushPose();
            pose.translate((i % 2 == 0 ? 2 : 14) / 16F, 11.3F / 16, (i < 2 ? 0 : 16) / 16F);
            pose.mulPose(Axis.YP.rotationDegrees((i % 3 == 0 ? 1 : -1) * time * PROPELLER_SPEED % 360 + 45));
            PoseStack.Pose last = pose.last();
            float r = 4.5F / 16;
            vertices.vertex(last.pose(), -r, 0, -r).color(-1).uv(0, 0).overlayCoords(overlay).uv2(light).normal(last.normal(), 0, 1, 0).endVertex();
            vertices.vertex(last.pose(), -r, 0, r).color(-1).uv(0, 1).overlayCoords(overlay).uv2(light).normal(last.normal(), 0, 1, 0).endVertex();
            vertices.vertex(last.pose(), r, 0, r).color(-1).uv(1, 1).overlayCoords(overlay).uv2(light).normal(last.normal(), 0, 1, 0).endVertex();
            vertices.vertex(last.pose(), r, 0, -r).color(-1).uv(1, 0).overlayCoords(overlay).uv2(light).normal(last.normal(), 0, 1, 0).endVertex();
            pose.popPose();
        }
    }

    @Override
    public ResourceLocation getTextureLocation(DroneEntity drone) {
        return PROPELLER;
    }
}
