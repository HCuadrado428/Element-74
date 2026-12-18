package com.dougg865.element74.mixin;

import com.dougg865.element74.registry.ModEnchantments;
import com.dougg865.element74.client.DroneRenderer;
import com.dougg865.element74.item.DroneItem;
import com.dougg865.element74.client.BladeSpin;
import com.dougg865.element74.item.SawLauncherItem;
import com.dougg865.element74.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** El disco del lanzasierras y las hélices del dron van aparte del modelo, para que puedan girar. */
@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {
    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V"))
    private void element74$blade(ItemStack stack, ItemDisplayContext context, boolean leftHand, PoseStack pose, MultiBufferSource buffers,
                                 int light, int overlay, BakedModel model, CallbackInfo ci) {
        if (stack.getItem() instanceof DroneItem) {
            Minecraft mc = Minecraft.getInstance();
            boolean flying = context == ItemDisplayContext.NONE && mc.level != null;
            float time = flying ? mc.level.getGameTime() % 360000 + mc.getTimer().getGameTimeDeltaPartialTick(false) : 0;
            DroneRenderer.propellers(pose, buffers, light, overlay, time);
            return;
        }
        if (!(stack.getItem() instanceof SawLauncherItem)) return;
        float size = context.firstPerson() ? BladeSpin.loaded() : 1;
        if (size <= 0) return;
        Minecraft client = Minecraft.getInstance();
        if (client.level != null && ModEnchantments.has(client.level, ModEnchantments.BFS, stack)) size *= 1.4F;
        pose.pushPose();
        pose.translate(8 / 16F, 9 / 16F, -3 / 16F);
        if (context.firstPerson()) {
            float partialTick = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
            pose.mulPose(Axis.YP.rotationDegrees(BladeSpin.inHand(partialTick)));
        }
        pose.scale(size, 1, size);
        ((ItemRenderer) (Object) this).renderStatic(new ItemStack(ModItems.SAW_BLADE), ItemDisplayContext.NONE, light, overlay, pose, buffers, null, 0);
        pose.popPose();
    }
}
