package com.dougg865.element74.client;

import com.dougg865.element74.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** El guantelete en la mano libre mientras se golpea con la tecla. */
public class GauntletLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ItemStack GAUNTLET = new ItemStack(ModItems.HYDRAULIC_GAUNTLET);

    public GauntletLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    /** Lo que se lleva en la mano libre sale en pequeño, agarrado por el puño. */
    private static final float MINI = 0.45F;

    /** Si el guantelete tapa esa mano, el juego no dibuja lo que lleva: ya lo dibujamos nosotros, en pequeño. */
    public static boolean covers(AbstractClientPlayer player, HumanoidArm arm, float partialTick) {
        return arm == player.getMainArm().getOpposite() && shows(player, partialTick);
    }

    private static boolean shows(AbstractClientPlayer player, float partialTick) {
        return !player.isInvisible() && (Fists.showsGauntlet(player, partialTick) || Fists.wearsGauntlet(player));
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                       float partialTick, float age, float headYaw, float headPitch) {
        if (!shows(player, partialTick)) return;
        HumanoidArm arm = player.getMainArm().getOpposite();
        boolean left = arm == HumanoidArm.LEFT;
        ItemDisplayContext context = left ? ItemDisplayContext.THIRD_PERSON_LEFT_HAND : ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
        pose.pushPose();
        // Igual que coloca el juego lo que se lleva en la mano.
        getParentModel().translateToHand(arm, pose);
        pose.mulPose(Axis.XP.rotationDegrees(-90));
        pose.mulPose(Axis.YP.rotationDegrees(180));
        pose.translate((left ? -1 : 1) / 16F, 0.125F, -0.625F);
        Minecraft.getInstance().getItemRenderer().renderStatic(player, GAUNTLET, context, left, pose, buffers, player.level(), light, OverlayTexture.NO_OVERLAY, player.getId());
        ItemStack held = player.getOffhandItem();
        if (!held.isEmpty()) {
            pose.translate(0, MINI_UP, MINI_FORWARD);
            pose.scale(MINI, MINI, MINI);
            Minecraft.getInstance().getItemRenderer().renderStatic(player, held, context, left, pose, buffers, player.level(), light, OverlayTexture.NO_OVERLAY, player.getId() + 1);
        }
        pose.popPose();
    }

    private static final float MINI_UP = 0, MINI_FORWARD = 0;
}
