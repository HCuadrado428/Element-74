package com.dougg865.element74.client;

import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import com.dougg865.element74.item.GauntletItem;
import com.dougg865.element74.item.NailGunItem;
import com.dougg865.element74.item.SawLauncherItem;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.Item;

/** Poses en tercera persona. Solo toca los brazos. */
public final class ArmPoses {
    private ArmPoses() {}

    public static void apply(HumanoidModel<?> model, HumanoidRenderState state) {
        boolean rightHanded = state.mainArm == HumanoidArm.RIGHT;
        if (state.getMainHandItemStack().getItem() instanceof SawLauncherItem) sawLauncher(model, rightHanded);
        for (InteractionHand hand : InteractionHand.values()) {
            boolean right = rightHanded == (hand == InteractionHand.MAIN_HAND);
            Item item = (right ? state.rightHandItemStack : state.leftHandItemStack).getItem();
            if (item instanceof NailGunItem) nailGun(model, right);
            else if (item instanceof GauntletItem && state.isUsingItem && state.useItemHand == hand) chargeGauntlet(model, right, Math.min(1, state.ticksUsingItem / GauntletItem.CHARGE_TICKS));
        }
    }

    private static void sawLauncher(HumanoidModel<?> model, boolean right) {
        ModelPart trigger = right ? model.rightArm : model.leftArm;
        ModelPart support = right ? model.leftArm : model.rightArm;
        float side = right ? 1 : -1;
        float yaw = model.head.yRot;
        float pitch = model.head.xRot;
        // A la cadera: la mano del gatillo atrás y la otra cruzada sujetando por delante.
        trigger.xRot = -0.95F + pitch * 0.8F;
        trigger.yRot = yaw - 0.1F * side;
        trigger.zRot = 0;
        support.xRot = -1.05F + pitch * 0.8F;
        support.yRot = yaw + 0.65F * side;
        support.zRot = 0;
    }

    /** Brazo estirado hacia donde mira. */
    private static void nailGun(HumanoidModel<?> model, boolean right) {
        ModelPart arm = right ? model.rightArm : model.leftArm;
        arm.xRot = -Mth.HALF_PI + model.head.xRot;
        arm.yRot = model.head.yRot;
        arm.zRot = 0;
    }

    /** Codo atrás y puño junto al costado, listo para soltarlo. */
    private static void chargeGauntlet(HumanoidModel<?> model, boolean right, float charge) {
        ModelPart arm = right ? model.rightArm : model.leftArm;
        float side = right ? 1 : -1;
        arm.xRot = Mth.lerp(charge, -0.3F, 0.9F);
        arm.yRot = 0.3F * side * charge;
        arm.zRot = 0.15F * side;
    }
}
