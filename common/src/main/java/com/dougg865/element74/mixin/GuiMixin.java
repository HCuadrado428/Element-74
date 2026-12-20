package com.dougg865.element74.mixin;

import com.dougg865.element74.Element74;
import com.dougg865.element74.item.HarpoonGunItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Gui.class)
public abstract class GuiMixin {
    private static final ResourceLocation SCOPE = Element74.id("textures/misc/harpoon_scope.png");

    /** El lanzarpones lleva su mira de acero, no el marco del catalejo. */
    @ModifyArg(method = "renderSpyglassOverlay", index = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIIFFIIII)V"))
    private ResourceLocation element74$scope(ResourceLocation original) {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && HarpoonGunItem.isAiming(mc.player) ? SCOPE : original;
    }
}
