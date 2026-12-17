package com.dougg865.element74.client;

import com.dougg865.element74.entity.TokenEntity;
import com.dougg865.element74.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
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

public class TokenRenderer extends EntityRenderer<TokenEntity> {
    private final ItemRenderer items;
    private ItemStack stack;

    public TokenRenderer(EntityRendererProvider.Context context) {
        super(context);
        items = context.getItemRenderer();
    }

    @Override
    public void render(TokenEntity token, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        if (stack == null) stack = new ItemStack(ModItems.WOLFRAM_TOKEN);
        pose.pushPose();
        pose.translate(0, token.getBbHeight() / 2, 0);
        pose.mulPose(Axis.YP.rotationDegrees((token.tickCount + partialTick) * 12));
        pose.mulPose(Axis.XP.rotationDegrees((token.tickCount + partialTick) * 40));
        pose.scale(0.6F, 0.6F, 0.6F);
        items.renderStatic(stack, ItemDisplayContext.NONE, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, pose, buffers, token.level(), token.getId());
        pose.popPose();
        super.render(token, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(TokenEntity token) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
