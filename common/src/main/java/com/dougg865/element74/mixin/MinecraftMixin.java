package com.dougg865.element74.mixin;

import org.spongepowered.asm.mixin.Final;
import net.minecraft.client.Options;
import com.dougg865.element74.platform.Platform;
import com.dougg865.element74.network.HarpoonPayload;
import com.dougg865.element74.item.HarpoonGunItem;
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

/** El clic izquierdo es la sierra del lanzasierras o el gatillo del lanzarpones: ni golpea ni pica. */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow
    public LocalPlayer player;

    @Shadow
    @Final
    public Options options;

    /** Antes que el juego: mientras se apunta, él descarta los clics izquierdos. */
    @Inject(method = "handleKeybinds", at = @At("HEAD"))
    private void element74$fireHarpoon(CallbackInfo ci) {
        if (player == null || HarpoonGunItem.triggerHand(player) == null) return;
        boolean clicked = false;
        while (options.keyAttack.consumeClick()) clicked = true;
        if (clicked && HarpoonGunItem.shoot(player)) Platform.INSTANCE.sendToServer(new HarpoonPayload());
    }

    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void element74$startAttack(CallbackInfoReturnable<Boolean> cir) {
        if (element74$ownsLeftClick()) cir.setReturnValue(false);
    }

    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
    private void element74$continueAttack(boolean leftClick, CallbackInfo ci) {
        if (element74$ownsLeftClick()) ci.cancel();
    }

    @Inject(method = "shouldEntityAppearGlowing", at = @At("HEAD"), cancellable = true)
    private void element74$outline(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (Outlines.shows(player, entity)) cir.setReturnValue(true);
    }

    private boolean element74$ownsLeftClick() {
        return player != null && (player.getMainHandItem().getItem() instanceof SawLauncherItem || HarpoonGunItem.triggerHand(player) != null);
    }
}
