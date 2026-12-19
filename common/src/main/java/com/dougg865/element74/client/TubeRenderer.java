package com.dougg865.element74.client;

import com.dougg865.element74.entity.TubeEntity;
import com.dougg865.element74.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class TubeRenderer extends EntityRenderer<TubeEntity> {
    private final ItemRenderer items;
    private final ItemStack stack = new ItemStack(ModItems.EMPTY_TUBE);

    public TubeRenderer(EntityRendererProvider.Context context) {
        super(context);
        items = context.getItemRenderer();
    }

    @Override
    public void render(TubeEntity entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        // Recién salido de las manos taparía la pantalla.
        if (entity.tickCount < 2 && entityRenderDispatcher.camera.getEntity().distanceToSqr(entity) < 12) return;
        pose.pushPose();
        pose.translate(0, entity.getBbHeight() / 2, 0);
        pose.mulPose(Axis.YP.rotationDegrees(180 - entity.getYRot()));
        pose.mulPose(Axis.XP.rotationDegrees((entity.tickCount + Mth.clamp(partialTick, 0, 1)) * -35));
        pose.scale(0.66F, 0.66F, 0.66F);
        items.renderStatic(stack, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, pose, buffers, entity.level(), entity.getId());
        pose.popPose();
        super.render(entity, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(TubeEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
