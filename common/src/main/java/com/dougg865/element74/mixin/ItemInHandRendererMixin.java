package com.dougg865.element74.mixin;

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
    @ModifyVariable(method = "renderArmWithItem", at = @At("HEAD"), argsOnly = true)
    private ItemStack element74$showGauntlet(ItemStack stack, AbstractClientPlayer player, float partialTick, float pitch, InteractionHand hand) {
        return element74$quick(hand) ? QuickPunch.stack() : stack;
    }

    @ModifyVariable(method = "renderArmWithItem", at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private float element74$swingGauntlet(float swing, AbstractClientPlayer player, float partialTick, float pitch, InteractionHand hand) {
        return element74$quick(hand) ? QuickPunch.swing(partialTick) : swing;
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
        float charge;
        if (element74$quick(hand)) charge = QuickPunch.charge(partialTick);
        else if (stack.getItem() instanceof GauntletItem && player.isUsingItem() && player.getUsedItemHand() == hand) charge = GauntletItem.charge(player, partialTick);
        else return;
        float shake = charge >= 1 ? (float) Math.sin((player.tickCount + partialTick) * 2.5F) * 0.006F : 0;
        pose.translate(shake, -0.05F * charge + shake, 0.3F * charge);
    }
}
