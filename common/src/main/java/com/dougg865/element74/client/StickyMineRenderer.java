package com.dougg865.element74.client;

import com.dougg865.element74.entity.StickyMineEntity;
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
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class StickyMineRenderer extends EntityRenderer<StickyMineEntity> {
    private static final float SCALE = 0.6F;
    private final ItemRenderer items;
    private ItemStack stack;

    public StickyMineRenderer(EntityRendererProvider.Context context) {
        super(context);
        items = context.getItemRenderer();
    }

    @Override
    public void render(StickyMineEntity mine, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        if (stack == null) stack = new ItemStack(ModItems.STICKY_MINE);
        pose.pushPose();
        pose.translate(0, mine.getBbHeight() / 2, 0);
        if (mine.isAttached()) {
            pose.mulPose(mine.face().getRotation());
            pose.translate(0, -mine.getBbHeight() / 2, 0);
        } else {
            pose.mulPose(Axis.XP.rotationDegrees((mine.tickCount + partialTick) * 25));
        }
        pose.scale(SCALE, SCALE, SCALE);
        pose.translate(0, mine.isAttached() ? 0.5 : 0.3, 0);
        items.renderStatic(stack, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, pose, buffers, mine.level(), mine.getId());
        pose.popPose();
        super.render(mine, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(StickyMineEntity mine) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
