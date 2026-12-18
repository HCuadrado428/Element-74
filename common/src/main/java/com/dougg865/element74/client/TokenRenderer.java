package com.dougg865.element74.client;

import com.dougg865.element74.entity.TokenEntity;
import com.dougg865.element74.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class TokenRenderer extends EntityRenderer<TokenEntity, ItemEntityState> {
    private final ItemModelResolver models;
    private ItemStack stack;

    public TokenRenderer(EntityRendererProvider.Context context) {
        super(context);
        models = context.getItemModelResolver();
    }

    @Override
    public ItemEntityState createRenderState() {
        return new ItemEntityState();
    }

    @Override
    public void extractRenderState(TokenEntity entity, ItemEntityState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        if (stack == null) stack = new ItemStack(ModItems.WOLFRAM_TOKEN);
        models.updateForNonLiving(state.item, stack, ItemDisplayContext.NONE, entity);
    }

    @Override
    public void submit(ItemEntityState state, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0, state.boundingBoxHeight / 2, 0);
        pose.mulPose(Axis.YP.rotationDegrees(state.ageInTicks * 12));
        pose.mulPose(Axis.XP.rotationDegrees(state.ageInTicks * 40));
        pose.scale(0.6F, 0.6F, 0.6F);
        state.item.submit(pose, out, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, state.outlineColor);
        pose.popPose();
        super.submit(state, pose, out, camera);
    }
}
