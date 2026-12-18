package com.dougg865.element74.client;

import com.dougg865.element74.entity.SawDiscEntity;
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

public class SawDiscRenderer extends EntityRenderer<SawDiscEntity> {
    private final ItemRenderer items;
    private ItemStack stack;

    public SawDiscRenderer(EntityRendererProvider.Context context) {
        super(context);
        items = context.getItemRenderer();
    }

    @Override
    public void render(SawDiscEntity disc, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        if (stack == null) stack = new ItemStack(ModItems.SAW_BLADE);
        pose.pushPose();
        pose.translate(0, disc.getBbHeight() / 2, 0);
        StickyMineEntity mine = disc.orbitedMine();
        if (mine != null) pose.mulPose(mine.face().getRotation());
        if (!disc.isStuck()) pose.mulPose(Axis.YP.rotationDegrees(((disc.tickCount + partialTick) * BladeSpin.SPEED) % 360));
        float size = disc.isBig() ? 1.9F : 0.85F;
        pose.scale(size, size * (disc.isBig() ? 0.6F : 1), size);
        items.renderStatic(stack, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, pose, buffers, disc.level(), disc.getId());
        pose.popPose();
        super.render(disc, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(SawDiscEntity disc) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
