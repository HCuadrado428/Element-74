package com.dougg865.element74.client;

import net.minecraft.world.item.ItemStack;
import com.dougg865.element74.registry.ModItems;
import com.dougg865.element74.item.JetChestplateItem;
import com.dougg865.element74.item.JetpackItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemDisplayContext;

/** Mochila en la espalda. */
public class JetpackLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final float SCALE = 0.6F;
    private static final ItemStack PACK = new ItemStack(ModItems.JETPACK);

    public JetpackLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                       float partialTick, float age, float headYaw, float headPitch) {
        if (!JetpackItem.isWearing(player) || player.isInvisible()) return;
        // Con el peto debajo, un poco más atrás para que no se metan uno en otro.
        ItemStack worn = player.getItemBySlot(EquipmentSlot.CHEST);
        boolean joined = worn.getItem() instanceof JetChestplateItem;
        ItemStack pack = joined ? PACK : worn;
        pose.pushPose();
        getParentModel().body.translateAndRotate(pose);
        pose.translate(0, 0.36, joined ? 0.27 : 0.21);
        pose.mulPose(Axis.YP.rotationDegrees(180));
        pose.scale(SCALE, -SCALE, -SCALE);
        Minecraft.getInstance().getItemRenderer().renderStatic(pack, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY,
                pose, buffers, player.level(), player.getId());
        pose.popPose();
    }
}
