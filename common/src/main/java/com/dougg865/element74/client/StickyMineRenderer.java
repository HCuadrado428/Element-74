package com.dougg865.element74.client;

import net.minecraft.core.Direction;
import com.dougg865.element74.entity.StickyMineEntity;
import com.dougg865.element74.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class StickyMineRenderer extends EntityRenderer<StickyMineEntity, StickyMineRenderer.State> {
    private static final float SCALE = 0.6F;
    private final ItemModelResolver models;
    private ItemStack stack;

    public StickyMineRenderer(EntityRendererProvider.Context context) {
        super(context);
        models = context.getItemModelResolver();
    }

    static final class State extends ItemEntityState {
        /** Cara a la que está pegada, o null. */
        Direction face;
        boolean primed;
        boolean unseen;
        float primedTicks;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(StickyMineEntity entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        if (stack == null) stack = new ItemStack(ModItems.STICKY_MINE);
        models.updateForNonLiving(state.item, stack, ItemDisplayContext.NONE, entity);
        state.face = entity.isAttached() ? entity.face() : null;
        state.primed = entity.isPrimed();
        state.unseen = entity.isHidden() && !Outlines.seesHidden(entity);
        state.primedTicks = entity.primedTicks() + partialTick;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
        if (state.unseen) return;
        pose.pushPose();
        pose.translate(0, state.boundingBoxHeight / 2, 0);
        if (state.face != null) {
            pose.mulPose(state.face.getRotation());
            pose.translate(0, -state.boundingBoxHeight / 2, 0);
        }
        // Late cada vez más deprisa según se acaba la mecha.
        float pulse = state.primed ? 1 + 0.12F * (float) Math.abs(Math.sin(Math.pow(state.primedTicks, 1.6) * 0.25)) : 1;
        pose.scale(SCALE * pulse, SCALE * pulse, SCALE * pulse);
        pose.translate(0, state.face != null ? 0.5 : 0.3, 0);
        state.item.submit(pose, out, state.primed ? LightTexture.FULL_BRIGHT : state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        pose.popPose();
        super.submit(state, pose, out, camera);
    }
}
