package com.dougg865.element74.mixin;

import com.dougg865.element74.client.WornArm;
import org.spongepowered.asm.mixin.Shadow;
import net.minecraft.client.Minecraft;
import com.mojang.math.Axis;
import com.dougg865.element74.item.SawLauncherItem;
import com.dougg865.element74.item.DisposableLauncherItem;
import com.dougg865.element74.client.BladeSpin;
import com.dougg865.element74.client.Recoil;
import org.spongepowered.asm.mixin.Unique;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import com.dougg865.element74.client.QuickPunch;
import com.dougg865.element74.item.GauntletItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** En primera persona, el puño se echa atrás y tiembla mientras carga. */
@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
    @Shadow
    private ItemStack mainHandItem;
    @Shadow
    private ItemStack offHandItem;
    @Unique
    private float element74$punch;

    /** Sin esto, el arma baja y vuelve a subir en cada disparo. */
    @Inject(method = "itemUsed", at = @At("HEAD"), cancellable = true)
    private void element74$stayUp(InteractionHand hand, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && Recoil.steady(mc.player.getItemInHand(hand))) ci.cancel();
    }

    /** Perder durabilidad tampoco es cambiar de arma. */
    @Inject(method = "tick", at = @At("HEAD"))
    private void element74$sameWeapon(CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        ItemStack main = mc.player.getMainHandItem();
        if (Recoil.steady(main) && mainHandItem.is(main.getItem())) mainHandItem = main;
        ItemStack off = mc.player.getOffhandItem();
        if (Recoil.steady(off) && offHandItem.is(off.getItem())) offHandItem = off;
    }

    @ModifyVariable(method = "renderArmWithItem", at = @At("HEAD"), argsOnly = true)
    private ItemStack element74$showGauntlet(ItemStack stack, AbstractClientPlayer player, float partialTick, float pitch, InteractionHand hand) {
        return element74$quick(hand) ? QuickPunch.stack() : stack;
    }

    /** El golpe normal del juego baja el brazo; el guantelete usa el suyo, hacia delante. */
    @ModifyVariable(method = "renderArmWithItem", at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private float element74$swingGauntlet(float swing, AbstractClientPlayer player, float partialTick, float pitch, InteractionHand hand, float original, ItemStack stack) {
        boolean quick = element74$quick(hand);
        if (!quick && !(stack.getItem() instanceof GauntletItem)) return swing;
        element74$punch = quick ? QuickPunch.swing(partialTick) : swing;
        return 0;
    }

    @ModifyVariable(method = "renderArmWithItem", at = @At("HEAD"), argsOnly = true, ordinal = 3)
    private float element74$raiseGauntlet(float equip, AbstractClientPlayer player, float partialTick, float pitch, InteractionHand hand) {
        return element74$quick(hand) ? 0 : equip;
    }

    private static boolean element74$quick(InteractionHand hand) {
        return hand == InteractionHand.OFF_HAND && QuickPunch.visible();
    }

    @Inject(method = "renderArmWithItem", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", ordinal = 0, shift = At.Shift.AFTER))
    private void element74$chargeGauntlet(AbstractClientPlayer player, float partialTick, float pitch, InteractionHand hand, float swing,
                                          ItemStack stack, float equip, PoseStack pose, MultiBufferSource buffers, int light, CallbackInfo ci) {
        boolean quick = element74$quick(hand);
        if (!quick && !(stack.getItem() instanceof GauntletItem)) {
            if (Recoil.steady(stack)) element74$handleGun(player, partialTick, hand, stack, pose);
            return;
        }
        float charge = 0;
        if (quick) charge = QuickPunch.charge(partialTick);
        else if (player.isUsingItem() && player.getUsedItemHand() == hand) charge = GauntletItem.charge(player, partialTick);
        float shake = charge >= 1 ? (float) Math.sin((player.tickCount + partialTick) * 2.5F) * 0.006F : 0;
        // Sale rápido y vuelve despacio, hacia el centro de la pantalla.
        float punch = (float) Math.sin(Math.sqrt(element74$punch) * Math.PI);
        boolean right = (hand == InteractionHand.MAIN_HAND) == (player.getMainArm() == HumanoidArm.RIGHT);
        WornArm.punch = punch;
        // Al cargar, el codo se va hacia atrás y hacia fuera: se mueve el brazo entero.
        float side = right ? 1 : -1;
        float pull = Recoil.smooth(charge);
        pose.translate(shake + side * (0.06F * pull - 0.3F * punch), shake - 0.04F * pull + 0.15F * punch, 0.42F * pull - 0.7F * punch);
        pose.translate(side * 0.56F, -0.52F, -0.4F);
        pose.mulPose(Axis.XP.rotationDegrees(10 * pull - 6 * punch));
        pose.mulPose(Axis.YP.rotationDegrees(side * (8 * punch - 6 * pull)));
        pose.translate(side * -0.56F, 0.52F, 0.4F);
    }

    /** Retroceso, recarga, vibración de la sierra y tubo al hombro, girando siempre por la empuñadura. */
    @Unique
    private static void element74$handleGun(AbstractClientPlayer player, float partialTick, InteractionHand hand, ItemStack stack, PoseStack pose) {
        float side = (hand == InteractionHand.MAIN_HAND) == (player.getMainArm() == HumanoidArm.RIGHT) ? 1 : -1;
        float kick = Recoil.kick(player, hand == InteractionHand.OFF_HAND, partialTick);
        float reload = Recoil.reload(stack, partialTick);
        float saw = hand == InteractionHand.MAIN_HAND && stack.getItem() instanceof SawLauncherItem ? BladeSpin.power() : 0;
        float raised = stack.getItem() instanceof DisposableLauncherItem && player.getUsedItemHand() == hand ? Recoil.smooth(DisposableLauncherItem.deployed(player, partialTick)) : 0;
        float time = player.tickCount + partialTick;
        pose.translate(side * (-0.2F * raised - 0.1F * reload) + (float) Math.sin(time * 2.9F) * 0.004F * saw,
                0.1F * raised - 0.1F * reload + (float) Math.cos(time * 3.7F) * 0.004F * saw + 0.015F * kick,
                0.14F * kick + 0.08F * raised - 0.1F * saw);
        pose.translate(side * 0.56F, -0.52F, -0.5F);
        pose.mulPose(Axis.XP.rotationDegrees(9 * kick + 16 * reload));
        pose.mulPose(Axis.ZP.rotationDegrees(side * (28 * reload - 2 * kick)));
        pose.translate(side * -0.56F, 0.52F, 0.5F);
    }
}
