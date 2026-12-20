package com.dougg865.element74.mixin;

import com.dougg865.element74.item.ShieldEmitterItem;
import com.dougg865.element74.item.StickyMineItem;
import com.dougg865.element74.client.Unfold;
import com.dougg865.element74.item.NailGunItem;
import com.dougg865.element74.client.Recoil;
import com.dougg865.element74.client.ArmPoses;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.Item;
import com.dougg865.element74.item.DisposableLauncherItem;
import com.dougg865.element74.item.HarpoonGunItem;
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
    /** Apuntando, el brazo está más alto: el arma baja el cañón para seguir recta. */
    @Inject(method = "render", at = @At("HEAD"))
    private void element74$aim(ItemStack stack, ItemDisplayContext context, boolean leftHand, PoseStack pose, MultiBufferSource buffers,
                               int light, int overlay, BakedModel model, CallbackInfo ci) {
        if (!element74$isAimed(stack, context)) return;
        pose.pushPose();
        pose.mulPose(Axis.XP.rotationDegrees(-30 * ArmPoses.aimed));
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void element74$aimed(ItemStack stack, ItemDisplayContext context, boolean leftHand, PoseStack pose, MultiBufferSource buffers,
                                 int light, int overlay, BakedModel model, CallbackInfo ci) {
        if (element74$isAimed(stack, context)) pose.popPose();
    }

    private static boolean element74$isAimed(ItemStack stack, ItemDisplayContext context) {
        return ArmPoses.aimed > 0 && stack.getItem() instanceof HarpoonGunItem && (context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND);
    }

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
        boolean held = context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
        if (stack.getItem() instanceof StickyMineItem) {
            // Plegadas, las patas quedan metidas bajo el cuerpo.
            float out = 0.55F + 0.45F * Unfold.legs;
            pose.pushPose();
            pose.translate(0.5F, 0.08F * (1 - Unfold.legs), 0.5F);
            pose.scale(out, 1, out);
            pose.translate(-0.5F, 0, -0.5F);
            element74$part(ModItems.MINE_LEGS, 8, 8, 8, 1, pose, buffers, light, overlay);
            pose.popPose();
            return;
        }
        if (stack.getItem() instanceof ShieldEmitterItem) {
            pose.pushPose();
            pose.translate(0, 2 / 16F, 0);
            pose.scale(1, 0.1F + 0.9F * Unfold.prongs, 1);
            pose.translate(0, -2 / 16F, 0);
            element74$part(ModItems.EMITTER_PRONGS, 8, 8, 8, 1, pose, buffers, light, overlay);
            pose.popPose();
            if (Unfold.core <= 0.01F) return;
            pose.pushPose();
            pose.translate(0.5F, 9 / 16F, 0.5F);
            pose.mulPose(Axis.YP.rotationDegrees(Unfold.coreSpin));
            pose.scale(Unfold.core, Unfold.core, Unfold.core);
            pose.translate(-0.5F, -9 / 16F, -0.5F);
            element74$part(ModItems.EMITTER_CORE, 8, 8, 8, 1, pose, buffers, light, overlay);
            pose.popPose();
            return;
        }
        if (stack.getItem() instanceof NailGunItem) {
            pose.pushPose();
            pose.translate(0.5F, 6 / 16F, 0);
            LocalPlayer shooter = Minecraft.getInstance().player;
            float turn = held ? ArmPoses.drum : context.firstPerson() && shooter != null ? Recoil.drum(shooter, Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)) : 0;
            pose.mulPose(Axis.ZP.rotationDegrees(turn));
            pose.translate(-0.5F, -6 / 16F, 0);
            element74$part(ModItems.NAIL_DRUM, 8, 8, 8, 1, pose, buffers, light, overlay);
            pose.popPose();
            return;
        }
        if (stack.getItem() instanceof HarpoonGunItem) {
            float loaded = context.firstPerson() ? BladeSpin.loaded(ModItems.HARPOON_GUN, ModItems.HARPOON) : held ? ArmPoses.loaded : 1;
            // El arpón entra desde delante al recargar.
            if (loaded > 0) element74$part(ModItems.HARPOON, 8, 9.5F, 1 - (1 - Recoil.smooth(loaded)) * 16, 1, pose, buffers, light, overlay);
            return;
        }
        if (stack.getItem() instanceof DisposableLauncherItem) {
            LocalPlayer player = Minecraft.getInstance().player;
            boolean hand = context.firstPerson() && player != null;
            float out = hand ? DisposableLauncherItem.deployed(player, Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)) : held ? ArmPoses.deployed() : 0;
            element74$part(ModItems.TUBE_PART, 8, 8, 5 - 8 * out, 1, pose, buffers, light, overlay);
            return;
        }
        if (!(stack.getItem() instanceof SawLauncherItem)) return;
        float loaded = context.firstPerson() ? BladeSpin.loaded() : held ? ArmPoses.loaded : 1;
        if (loaded <= 0) return;
        float size = Math.min(1, loaded * 4);
        Minecraft client = Minecraft.getInstance();
        if (client.level != null && ModEnchantments.has(client.level, ModEnchantments.BFS, stack)) size *= 1.4F;
        pose.pushPose();
        // El disco nuevo entra deslizándose desde delante.
        pose.translate(8 / 16F, 9 / 16F, (-3 - 12 * (1 - Recoil.smooth(loaded))) / 16F);
        if (context.firstPerson()) {
            float partialTick = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
            pose.mulPose(Axis.YP.rotationDegrees(BladeSpin.inHand(partialTick)));
        }
        if (held) pose.mulPose(Axis.YP.rotationDegrees(ArmPoses.blade));
        pose.scale(size, 1, size);
        ((ItemRenderer) (Object) this).renderStatic(new ItemStack(ModItems.SAW_BLADE), ItemDisplayContext.NONE, light, overlay, pose, buffers, null, 0);
        pose.popPose();
    }

    /** Pieza móvil: otro objeto, colocado en coordenadas del modelo. */
    private void element74$part(Item part, float x, float y, float z, float width, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(x / 16, y / 16, z / 16);
        pose.scale(width, width, 1);
        ((ItemRenderer) (Object) this).renderStatic(new ItemStack(part), ItemDisplayContext.NONE, light, overlay, pose, buffers, null, 0);
        pose.popPose();
    }
}
