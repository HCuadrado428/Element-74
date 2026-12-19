package com.dougg865.element74.client;

import com.dougg865.element74.item.DisposableLauncherItem;
import com.dougg865.element74.item.HarpoonGunItem;
import com.dougg865.element74.item.GauntletItem;
import com.dougg865.element74.item.NailGunItem;
import com.dougg865.element74.item.SawLauncherItem;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;

/** Poses en tercera persona. Solo toca los brazos. */
public final class ArmPoses {
    private ArmPoses() {}

    public static void apply(HumanoidModel<?> model, LivingEntity entity, float age) {
        boolean rightHanded = entity.getMainArm() == HumanoidArm.RIGHT;
        if (entity.getMainHandItem().getItem() instanceof SawLauncherItem || entity.getMainHandItem().getItem() instanceof HarpoonGunItem) sawLauncher(model, rightHanded);
        for (InteractionHand hand : InteractionHand.values()) {
            Item item = entity.getItemInHand(hand).getItem();
            boolean right = rightHanded == (hand == InteractionHand.MAIN_HAND);
            if (item instanceof NailGunItem) nailGun(model, right);
            else if (item instanceof DisposableLauncherItem && entity.isUsingItem() && entity.getUsedItemHand() == hand) shoulder(model, right);
            else if (item instanceof GauntletItem && entity.isUsingItem() && entity.getUsedItemHand() == hand) Fists.windUp(model, right, GauntletItem.charge(entity, age - (float) Math.floor(age)), age);
        }
        Fists.pose(model, entity, age);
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

    /** Tubo apuntando, con la otra mano sujetando por delante. */
    private static void shoulder(HumanoidModel<?> model, boolean right) {
        nailGun(model, right);
        ModelPart support = right ? model.leftArm : model.rightArm;
        support.xRot = -Mth.HALF_PI + model.head.xRot;
        support.yRot = model.head.yRot + (right ? 0.7F : -0.7F);
        support.zRot = 0;
    }

    /** Brazo estirado hacia donde mira. */
    private static void nailGun(HumanoidModel<?> model, boolean right) {
        ModelPart arm = right ? model.rightArm : model.leftArm;
        arm.xRot = -Mth.HALF_PI + model.head.xRot;
        arm.yRot = model.head.yRot;
        arm.zRot = 0;
    }
}
