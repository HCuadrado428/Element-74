package com.dougg865.element74.mixin;

import org.spongepowered.asm.mixin.injection.ModifyVariable;
import net.minecraft.tags.DamageTypeTags;
import com.dougg865.element74.combat.HotArmor;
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

    @ModifyVariable(method = "hurt", at = @At("HEAD"), argsOnly = true)
    private float element74$absorbFire(float amount, DamageSource source) {
        return HotArmor.absorb((LivingEntity) (Object) this, source, amount);
    }

    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void element74$fireproof(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (source.is(DamageTypeTags.IS_FIRE) && HotArmor.isFireproof((LivingEntity) (Object) this)) cir.setReturnValue(false);
    }

    @Inject(method = "hurt", at = @At("RETURN"))
    private void element74$burn(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) HotArmor.afterHit((LivingEntity) (Object) this, source);
    }
}
