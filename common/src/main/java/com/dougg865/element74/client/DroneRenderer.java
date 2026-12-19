package com.dougg865.element74.client;

import org.joml.Quaternionf;
import net.minecraft.world.phys.Vec3;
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
    private static final float SPIN_UP = 20;
    private final ItemRenderer items;
    private ItemStack body;
    private ItemStack mine;
    private ItemStack token;
    /** Ticks desde que salió el dron que se está dibujando. */
    private static float started = Float.MAX_VALUE;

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
        Vec3 lean = drone.lean(partialTick);
        float tilt = (float) lean.length();
        if (tilt > 0.01F) pose.mulPose(new Quaternionf().rotateAxis(tilt, (float) lean.z / tilt, 0, (float) -lean.x / tilt));
        pose.mulPose(Axis.YP.rotationDegrees(180 - Mth.rotLerp(partialTick, drone.yRotO, drone.getYRot())));
        float grown = 0.45F * (0.35F + 0.65F * Unfold.spring(time / 8));
        pose.scale(grown, grown, grown);
        started = time;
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
        // Las hélices cogen velocidad durante el primer segundo.
        if (time != 0 && started < SPIN_UP) time = started * started / (2 * SPIN_UP);
        VertexConsumer vertices = buffers.getBuffer(RenderType.entityCutoutNoCull(PROPELLER));
        for (int i = 0; i < 4; i++) {
            pose.pushPose();
            pose.translate((i % 2 == 0 ? 2 : 14) / 16F, 11.3F / 16, (i < 2 ? 0 : 16) / 16F);
            pose.mulPose(Axis.YP.rotationDegrees((i % 3 == 0 ? 1 : -1) * time * PROPELLER_SPEED % 360 + 45));
            PoseStack.Pose last = pose.last();
            float r = 4.5F / 16;
            vertices.addVertex(last, -r, 0, -r).setColor(-1).setUv(0, 0).setOverlay(overlay).setLight(light).setNormal(last, 0, 1, 0);
            vertices.addVertex(last, -r, 0, r).setColor(-1).setUv(0, 1).setOverlay(overlay).setLight(light).setNormal(last, 0, 1, 0);
            vertices.addVertex(last, r, 0, r).setColor(-1).setUv(1, 1).setOverlay(overlay).setLight(light).setNormal(last, 0, 1, 0);
            vertices.addVertex(last, r, 0, -r).setColor(-1).setUv(1, 0).setOverlay(overlay).setLight(light).setNormal(last, 0, 1, 0);
            pose.popPose();
        }
    }

    @Override
    public ResourceLocation getTextureLocation(DroneEntity drone) {
        return PROPELLER;
    }
}
