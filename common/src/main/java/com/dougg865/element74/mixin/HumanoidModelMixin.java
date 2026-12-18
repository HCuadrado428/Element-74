package com.dougg865.element74.mixin;

import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import com.dougg865.element74.client.ArmPoses;
import net.minecraft.client.model.HumanoidModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void element74$pose(HumanoidRenderState state, CallbackInfo ci) {
        ArmPoses.apply((HumanoidModel<?>) (Object) this, state);
    }
}
