package com.dougg865.element74.client;

import com.mojang.math.Axis;
import com.dougg865.element74.entity.StickyMineEntity;
import com.dougg865.element74.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LightTexture;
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
        if (mine.isHidden() && !Outlines.seesHidden(mine)) return;
        if (stack == null) stack = new ItemStack(ModItems.STICKY_MINE);
        pose.pushPose();
        pose.translate(0, mine.getBbHeight() / 2, 0);
        if (mine.isAttached()) {
            pose.mulPose(mine.face().getRotation());
            pose.translate(0, -mine.getBbHeight() / 2, 0);
        }
        float open = mine.openTime(partialTick);
        if (mine.isTumbling()) {
            float time = mine.age() + partialTick;
            pose.mulPose(Axis.YP.rotationDegrees(time * 17));
            pose.mulPose(Axis.XP.rotationDegrees(time * 23));
        }
        // Al pegarse da un golpecito contra la superficie y saca las patas.
        if (mine.isAttached()) pose.translate(0, 0.12F * Math.max(0, 1 - open / 3), 0);
        Unfold.legs = mine.isAttached() ? Unfold.spring((open - 1) / 5) : 0;
        // Late cada vez más deprisa según se acaba la mecha.
        float pulse = mine.isPrimed() ? 1 + 0.12F * (float) Math.abs(Math.sin(Math.pow(mine.primedTicks() + partialTick, 1.6) * 0.25)) : 1;
        pose.scale(SCALE * pulse, SCALE * pulse, SCALE * pulse);
        pose.translate(0, mine.isAttached() ? 0.5 : 0.3, 0);
        items.renderStatic(stack, ItemDisplayContext.NONE, mine.isPrimed() ? LightTexture.FULL_BRIGHT : light, OverlayTexture.NO_OVERLAY, pose, buffers, mine.level(), mine.getId());
        Unfold.reset();
        pose.popPose();
        super.render(mine, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(StickyMineEntity mine) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
