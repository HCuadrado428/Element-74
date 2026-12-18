package com.dougg865.element74.mixin;

import com.dougg865.element74.registry.ModEffects;
import com.dougg865.element74.combat.SafeFall;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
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

    /** Clavado no se salta. */
    @Inject(method = "getJumpPower", at = @At("HEAD"), cancellable = true)
    private void element74$noJump(CallbackInfoReturnable<Float> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.hasEffect(ModEffects.NAILED) || self.hasEffect(ModEffects.HUNG)) cir.setReturnValue(0F);
    }

    /** Colgado de la pared: ni cae ni se mueve. */
    @Inject(method = "travel", at = @At("HEAD"), cancellable = true)
    private void element74$hang(Vec3 input, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!self.hasEffect(ModEffects.HUNG)) return;
        self.setDeltaMovement(Vec3.ZERO);
        ci.cancel();
    }

    @ModifyVariable(method = "causeFallDamage", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float element74$safeFall(float distance) {
        return SafeFall.limit((LivingEntity) (Object) this, distance);
    }
}
