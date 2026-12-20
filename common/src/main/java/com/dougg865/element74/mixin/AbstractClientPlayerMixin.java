package com.dougg865.element74.mixin;

import com.dougg865.element74.item.HarpoonGunItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin {
    /** Menos aumento que el catalejo, para poder seguir a quien se mueve. */
    private static final float ZOOM = 0.25F;

    @Inject(method = "getFieldOfViewModifier", at = @At("HEAD"), cancellable = true)
    private void element74$zoom(CallbackInfoReturnable<Float> cir) {
        if (Minecraft.getInstance().options.getCameraType().isFirstPerson() && HarpoonGunItem.isAiming((AbstractClientPlayer) (Object) this)) cir.setReturnValue(ZOOM);
    }
}
