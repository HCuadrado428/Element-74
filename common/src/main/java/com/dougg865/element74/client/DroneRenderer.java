package com.dougg865.element74.client;

import com.dougg865.element74.entity.DroneEntity;
import com.dougg865.element74.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class DroneRenderer extends EntityRenderer<DroneEntity, DroneRenderer.State> {
    private final ItemModelResolver models;
    private ItemStack body;
    private ItemStack mine;
    private ItemStack token;

    public DroneRenderer(EntityRendererProvider.Context context) {
        super(context);
        models = context.getItemModelResolver();
    }

    static final class State extends ItemEntityState {
        final ItemStackRenderState mine = new ItemStackRenderState();
        final ItemStackRenderState token = new ItemStackRenderState();
        boolean carriesMine;
        boolean holdsToken;
        float yaw;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(DroneEntity drone, State state, float partialTick) {
        super.extractRenderState(drone, state, partialTick);
        if (body == null) {
            body = new ItemStack(ModItems.DRONE);
            mine = new ItemStack(ModItems.STICKY_MINE);
            token = new ItemStack(ModItems.WOLFRAM_TOKEN);
        }
        models.updateForNonLiving(state.item, body, ItemDisplayContext.NONE, drone);
        models.updateForNonLiving(state.mine, mine, ItemDisplayContext.NONE, drone);
        models.updateForNonLiving(state.token, token, ItemDisplayContext.NONE, drone);
        state.carriesMine = drone.carriesMine();
        state.holdsToken = drone.holdsToken();
        state.yaw = Mth.rotLerp(partialTick, drone.yRotO, drone.getYRot());
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0, state.boundingBoxHeight / 2 + Mth.sin(state.ageInTicks * 0.12F) * 0.04F, 0);
        pose.mulPose(Axis.YP.rotationDegrees(180 - state.yaw));
        pose.scale(0.45F, 0.45F, 0.45F);
        state.item.submit(pose, out, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        if (state.carriesMine) {
            pose.translate(0, -0.45, 0);
            state.mine.submit(pose, out, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        }
        if (state.holdsToken) {
            pose.translate(0, -0.6, 0);
            pose.mulPose(Axis.YP.rotationDegrees(state.ageInTicks * 6 % 360));
            state.token.submit(pose, out, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, state.outlineColor);
        }
        pose.popPose();
        super.submit(state, pose, out, camera);
    }
}
