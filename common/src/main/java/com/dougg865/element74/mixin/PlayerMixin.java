package com.dougg865.element74.mixin;

import com.dougg865.element74.item.HarpoonGunItem;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Apuntar con el lanzarpones es mirar por un catalejo: el juego ya pone el marco y baja la sensibilidad. */
@Mixin(Player.class)
public abstract class PlayerMixin {
    @Inject(method = "isScoping", at = @At("HEAD"), cancellable = true)
    private void element74$aim(CallbackInfoReturnable<Boolean> cir) {
        if (HarpoonGunItem.isAiming((Player) (Object) this)) cir.setReturnValue(true);
    }
}
