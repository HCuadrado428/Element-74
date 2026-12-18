package com.dougg865.element74.client;

import com.dougg865.element74.Element74;
import com.dougg865.element74.combat.HotArmor;
import com.dougg865.element74.item.WolframArmorItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.EquipmentSlot;

/** El metal al rojo, por encima de la armadura normal. */
public class HotArmorLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation OUTER = Element74.id("textures/models/armor/wolfram_hot_layer_1.png");
    private static final ResourceLocation INNER = Element74.id("textures/models/armor/wolfram_hot_layer_2.png");
    /** Un pelo más grande que la armadura, para que no parpadeen al coincidir. */
    private static final float INFLATE = 1.004F;
    private final HumanoidArmorModel<AbstractClientPlayer> outer = new HumanoidArmorModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR));
    private final HumanoidArmorModel<AbstractClientPlayer> inner = new HumanoidArmorModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.PLAYER_INNER_ARMOR));

    public HotArmorLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                       float partialTick, float age, float headYaw, float headPitch) {
        int heat = HotArmor.heat(player);
        if (heat <= 0) return;
        float glow = Math.min(1, (float) heat / HotArmor.max());
        int shade = (int) (255 * Math.sqrt(glow) * (0.94 + 0.06 * Math.sin(age * 0.25)));
        int color = FastColor.ARGB32.color(255, shade, shade, shade);
        for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.HEAD}) {
            if (!(player.getItemBySlot(slot).getItem() instanceof WolframArmorItem)) continue;
            boolean legs = slot == EquipmentSlot.LEGS;
            HumanoidArmorModel<AbstractClientPlayer> model = legs ? inner : outer;
            getParentModel().copyPropertiesTo(model);
            model.setAllVisible(false);
            model.head.visible = model.hat.visible = slot == EquipmentSlot.HEAD;
            model.body.visible = slot == EquipmentSlot.CHEST || legs;
            model.rightArm.visible = model.leftArm.visible = slot == EquipmentSlot.CHEST;
            model.rightLeg.visible = model.leftLeg.visible = legs || slot == EquipmentSlot.FEET;
            pose.pushPose();
            pose.scale(INFLATE, INFLATE, INFLATE);
            model.renderToBuffer(pose, buffers.getBuffer(RenderType.eyes(legs ? INNER : OUTER)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, color);
            pose.popPose();
        }
    }
}
