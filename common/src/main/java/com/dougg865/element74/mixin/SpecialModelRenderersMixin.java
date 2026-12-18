package com.dougg865.element74.mixin;

import com.dougg865.element74.Element74;
import com.dougg865.element74.client.BladeModel;
import com.dougg865.element74.client.PropellerModel;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** El disco del lanzasierras y las hélices del dron van aparte del modelo, para que puedan girar. */
@Mixin(SpecialModelRenderers.class)
public abstract class SpecialModelRenderersMixin {
    @Shadow
    @Final
    private static ExtraCodecs.LateBoundIdMapper<Identifier, MapCodec<? extends SpecialModelRenderer.Unbaked>> ID_MAPPER;

    @Inject(method = "bootstrap", at = @At("TAIL"))
    private static void element74$register(CallbackInfo ci) {
        ID_MAPPER.put(Element74.id("blade"), BladeModel.Unbaked.CODEC);
        ID_MAPPER.put(Element74.id("propellers"), PropellerModel.Unbaked.CODEC);
    }
}
