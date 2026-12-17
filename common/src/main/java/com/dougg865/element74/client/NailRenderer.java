package com.dougg865.element74.client;

import com.dougg865.element74.entity.NailEntity;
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

public class NailRenderer extends EntityRenderer<NailEntity> {
    private final ItemRenderer items;
    private ItemStack stack;

    public NailRenderer(EntityRendererProvider.Context context) {
        super(context);
        items = context.getItemRenderer();
    }

    @Override
    public void render(NailEntity nail, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        if (stack == null) stack = new ItemStack(ModItems.NAIL);
        pose.pushPose();
        pose.translate(0, nail.getBbHeight() / 2, 0);
        pose.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(partialTick, nail.yRotO, nail.getYRot()) - 90));
        pose.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partialTick, nail.xRotO, nail.getXRot())));
        // En el dibujo la punta mira abajo a la izquierda.
        pose.mulPose(Axis.ZP.rotationDegrees(135));
        pose.scale(0.5F, 0.5F, 0.5F);
        items.renderStatic(stack, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, pose, buffers, nail.level(), nail.getId());
        pose.popPose();
        super.render(nail, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(NailEntity nail) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
