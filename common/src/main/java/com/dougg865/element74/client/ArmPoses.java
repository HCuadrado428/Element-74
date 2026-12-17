package com.dougg865.element74.client;

import com.dougg865.element74.item.SawLauncherItem;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;

/** Poses en tercera persona. Solo toca los brazos. */
public final class ArmPoses {
    private ArmPoses() {}

    public static void apply(HumanoidModel<?> model, LivingEntity entity) {
        if (!(entity.getMainHandItem().getItem() instanceof SawLauncherItem)) return;
        boolean right = entity.getMainArm() == HumanoidArm.RIGHT;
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
}
