package com.dougg865.element74.client;

import com.dougg865.element74.entity.StickyMineEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.Direction;
import com.dougg865.element74.entity.SawDiscEntity;
import com.dougg865.element74.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class SawDiscRenderer extends EntityRenderer<SawDiscEntity, SawDiscRenderer.State> {
    private final ItemModelResolver models;
    private ItemStack stack;

    public SawDiscRenderer(EntityRendererProvider.Context context) {
        super(context);
        models = context.getItemModelResolver();
    }

    static final class State extends ItemEntityState {
        /** Cara de la mina que orbita, o null. */
        Direction face;
        boolean stuck;
        boolean big;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(SawDiscEntity entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        if (stack == null) stack = new ItemStack(ModItems.SAW_BLADE);
        models.updateForNonLiving(state.item, stack, ItemDisplayContext.NONE, entity);
        StickyMineEntity mine = entity.orbitedMine();
        state.face = mine == null ? null : mine.face();
        state.stuck = entity.isStuck();
        state.big = entity.isBig();
    }

    /** Lo justo para que no desaparezca al borde de la pantalla. */
    @Override
    protected AABB getBoundingBoxForCulling(SawDiscEntity disc) {
        return disc.getBoundingBoxForCulling();
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0, state.boundingBoxHeight / 2, 0);
        if (state.face != null) pose.mulPose(state.face.getRotation());
        if (!state.stuck) pose.mulPose(Axis.YP.rotationDegrees(state.ageInTicks * BladeSpin.SPEED % 360));
        float size = state.big ? 1.9F : 0.85F;
        pose.scale(size, size * (state.big ? 0.6F : 1), size);
        state.item.submit(pose, out, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        pose.popPose();
        super.submit(state, pose, out, camera);
    }
}
