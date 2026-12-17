package com.dougg865.element74.mixin;

import org.spongepowered.asm.mixin.Unique;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import com.dougg865.element74.client.QuickPunch;
import com.dougg865.element74.item.GauntletItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** En primera persona, el puño se echa atrás y tiembla mientras carga. */
@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
    @Unique
    private float element74$punch;

    @ModifyVariable(method = "renderArmWithItem", at = @At("HEAD"), argsOnly = true)
    private ItemStack element74$showGauntlet(ItemStack stack, AbstractClientPlayer player, float partialTick, float pitch, InteractionHand hand) {
        return element74$quick(hand) ? QuickPunch.stack() : stack;
    }

    /** El golpe normal del juego baja el brazo; el guantelete usa el suyo, hacia delante. */
    @ModifyVariable(method = "renderArmWithItem", at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private float element74$swingGauntlet(float swing, AbstractClientPlayer player, float partialTick, float pitch, InteractionHand hand, float original, ItemStack stack) {
        boolean quick = element74$quick(hand);
        if (!quick && !(stack.getItem() instanceof GauntletItem)) return swing;
        element74$punch = quick ? QuickPunch.swing(partialTick) : swing;
        return 0;
    }

    @ModifyVariable(method = "renderArmWithItem", at = @At("HEAD"), argsOnly = true, ordinal = 3)
    private float element74$raiseGauntlet(float equip, AbstractClientPlayer player, float partialTick, float pitch, InteractionHand hand) {
        return element74$quick(hand) ? 0 : equip;
    }

    private static boolean element74$quick(InteractionHand hand) {
        return hand == InteractionHand.OFF_HAND && QuickPunch.visible();
    }

    @Inject(method = "renderArmWithItem", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", ordinal = 0, shift = At.Shift.AFTER))
    private void element74$chargeGauntlet(AbstractClientPlayer player, float partialTick, float pitch, InteractionHand hand, float swing,
                                          ItemStack stack, float equip, PoseStack pose, MultiBufferSource buffers, int light, CallbackInfo ci) {
        boolean quick = element74$quick(hand);
        if (!quick && !(stack.getItem() instanceof GauntletItem)) return;
        float charge = 0;
        if (quick) charge = QuickPunch.charge(partialTick);
        else if (player.isUsingItem() && player.getUsedItemHand() == hand) charge = GauntletItem.charge(player, partialTick);
        float shake = charge >= 1 ? (float) Math.sin((player.tickCount + partialTick) * 2.5F) * 0.006F : 0;
        // Sale rápido y vuelve despacio, hacia el centro de la pantalla.
        float punch = (float) Math.sin(Math.sqrt(element74$punch) * Math.PI);
        boolean right = (hand == InteractionHand.MAIN_HAND) == (player.getMainArm() == HumanoidArm.RIGHT);
        pose.translate(shake + (right ? -0.3F : 0.3F) * punch, shake - 0.05F * charge + 0.15F * punch, 0.3F * charge - 0.7F * punch);
    }
}
