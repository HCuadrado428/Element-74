package com.dougg865.element74.client;

import com.dougg865.element74.item.JetpackItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;

/** Mochila en la espalda. */
public class JetpackLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final float SCALE = 0.6F;

    public JetpackLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector out, int light, AvatarRenderState state, float yaw, float pitch) {
        if (!(state.chestEquipment.getItem() instanceof JetpackItem) || state.isInvisible) return;
        ItemStackRenderState item = new ItemStackRenderState();
        Minecraft.getInstance().getItemModelResolver().updateForTopItem(item, state.chestEquipment, ItemDisplayContext.NONE, null, null, state.id);
        pose.pushPose();
        getParentModel().body.translateAndRotate(pose);
        pose.translate(0, 0.36, 0.21);
        pose.mulPose(Axis.YP.rotationDegrees(180));
        pose.scale(SCALE, -SCALE, -SCALE);
        item.submit(pose, out, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
        pose.popPose();
    }
}
