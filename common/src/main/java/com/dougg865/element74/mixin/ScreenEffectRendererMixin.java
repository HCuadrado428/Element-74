package com.dougg865.element74.mixin;

import com.dougg865.element74.combat.HotArmor;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public abstract class ScreenEffectRendererMixin {
    /** Con la armadura completa arder no hace nada: tampoco tiene que taparte la vista. */
    @Inject(method = "renderFire", at = @At("HEAD"), cancellable = true)
    private static void element74$clearView(Minecraft mc, PoseStack pose, CallbackInfo ci) {
        if (mc.player != null && HotArmor.isFireproof(mc.player)) ci.cancel();
    }
}
