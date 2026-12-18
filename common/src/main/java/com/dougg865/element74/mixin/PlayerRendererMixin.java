package com.dougg865.element74.mixin;

import com.dougg865.element74.client.GauntletLayer;
import com.dougg865.element74.client.HotArmorLayer;
import com.dougg865.element74.client.JetpackLayer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin extends LivingEntityRenderer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private PlayerRendererMixin(EntityRendererProvider.Context context, PlayerModel<AbstractClientPlayer> model, float shadow) {
        super(context, model, shadow);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void element74$jetpack(EntityRendererProvider.Context context, boolean slim, CallbackInfo ci) {
        addLayer(new JetpackLayer(this));
        addLayer(new HotArmorLayer(this));
        addLayer(new GauntletLayer(this));
    }
}
