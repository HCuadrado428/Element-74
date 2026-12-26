package com.dougg865.element74.mixin;

import com.dougg865.element74.entity.ShieldEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void element74$shield(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (ShieldEntity.blocks((LivingEntity) (Object) this, source, amount)) cir.setReturnValue(false);
    }
}
