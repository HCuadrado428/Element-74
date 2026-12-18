package com.dougg865.element74.mixin;

import net.minecraft.world.entity.Entity;
import com.dougg865.element74.client.Outlines;
import com.dougg865.element74.item.SawLauncherItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Con el lanzasierras en la mano, el clic izquierdo es la sierra: ni golpea ni pica. */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow
    public LocalPlayer player;

    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void element74$startAttack(CallbackInfoReturnable<Boolean> cir) {
        if (element74$holdsSaw()) cir.setReturnValue(false);
    }

    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
    private void element74$continueAttack(boolean leftClick, CallbackInfo ci) {
        if (element74$holdsSaw()) ci.cancel();
    }

    @Inject(method = "shouldEntityAppearGlowing", at = @At("HEAD"), cancellable = true)
    private void element74$outline(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (Outlines.shows(player, entity)) cir.setReturnValue(true);
    }

    private boolean element74$holdsSaw() {
        return player != null && player.getMainHandItem().getItem() instanceof SawLauncherItem;
    }
}
