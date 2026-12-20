package com.dougg865.element74.client;

import net.minecraft.world.phys.Vec3;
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
    /** Del hombro al puño. */
    private static final double HAND = 9;

    /** Lo desplegado que lleva el tubo quien se está dibujando: lo que sostiene se dibuja justo después de colocarle los brazos. */
    private static float deployed;
    /** Lo mismo con el resto de piezas: munición metida, tambor y disco. */
    public static float loaded = 1, drum, blade;
    /** De 0, a la cadera, a 1, apuntando con el lanzarpones. */
    public static float aimed;
    private static final float AIM_TICKS = 5;

    private ArmPoses() {}

    public static float deployed() {
        return deployed;
    }

    public static void apply(HumanoidModel<?> model, LivingEntity entity, float age) {
        float partialTick = age - (float) Math.floor(age);
        deployed = DisposableLauncherItem.deployed(entity, partialTick);
        loaded = Recoil.loadedSeen(entity, partialTick);
        drum = Recoil.drum(entity, partialTick);
        blade = Hums.isSawing(entity) ? age * BladeSpin.SPEED % 360 : 0;
        aimed = HarpoonGunItem.isAiming(entity) && entity.getUsedItemHand() == InteractionHand.MAIN_HAND ? Recoil.smooth((entity.getTicksUsingItem() + partialTick) / AIM_TICKS) : 0;
        boolean rightHanded = entity.getMainArm() == HumanoidArm.RIGHT;
        if (entity.getMainHandItem().getItem() instanceof SawLauncherItem || entity.getMainHandItem().getItem() instanceof HarpoonGunItem) hip(model, rightHanded, Recoil.reloadSeen(entity, partialTick));
        for (InteractionHand hand : InteractionHand.values()) {
            Item item = entity.getItemInHand(hand).getItem();
            boolean right = rightHanded == (hand == InteractionHand.MAIN_HAND);
            if (item instanceof NailGunItem) nailGun(model, right);
            else if (item instanceof DisposableLauncherItem) shoulder(model, right, entity.getUsedItemHand() == hand ? deployed : 0);
            else if (item instanceof GauntletItem && entity.isUsingItem() && entity.getUsedItemHand() == hand) Fists.windUp(model, right, GauntletItem.charge(entity, age - (float) Math.floor(age)), age);
        }
        float kick = Recoil.kick(entity, false, partialTick) + Recoil.kick(entity, true, partialTick);
        if (kick > 0) {
            model.rightArm.xRot -= kick * 0.28F;
            model.leftArm.xRot -= kick * 0.28F;
        }
        Fists.pose(model, entity, age);
    }

    /** A la cadera: una mano en la empuñadura y la otra por delante. El arma sube 30 grados respecto al brazo. */
    private static void hip(HumanoidModel<?> model, boolean right, float reload) {
        ModelPart trigger = right ? model.rightArm : model.leftArm;
        // Recargando, levanta el cañón hacia dentro y la otra mano va a la punta.
        // Apuntando, el brazo se levanta hasta el hombro y el arma se endereza lo mismo.
        trigger.xRot = -Mth.PI / 3 - Mth.PI / 6 * aimed + model.head.xRot - 0.35F * reload;
        trigger.yRot = model.head.yRot - (right ? 0.12F + 0.4F * reload : -0.12F - 0.4F * reload);
        trigger.zRot = 0;
        support(model, right, Mth.PI / 6 * (1 - aimed), 6.5F + 5 * reload, 0.5F + 2 * reload);
    }

    /** Tubo al hombro: plegado va un poco bajo, y al desplegarlo sube a la altura de los ojos. */
    private static void shoulder(HumanoidModel<?> model, boolean right, float deployed) {
        ModelPart trigger = right ? model.rightArm : model.leftArm;
        trigger.xRot = -Mth.HALF_PI + model.head.xRot + 0.3F * (1 - deployed);
        trigger.yRot = model.head.yRot;
        trigger.zRot = 0;
        support(model, right, 0, 4.5F, 0);
    }

    /**
     * Lleva la otra mano al arma, mire adonde mire.
     *
     * @param tilt  lo que sube el arma respecto al brazo del gatillo
     * @param reach distancia de una mano a la otra a lo largo del arma
     * @param lift  altura de la segunda mano sobre la primera
     */
    private static void support(HumanoidModel<?> model, boolean right, float tilt, float reach, float lift) {
        ModelPart trigger = right ? model.rightArm : model.leftArm;
        ModelPart other = right ? model.leftArm : model.rightArm;
        Vec3 target = new Vec3(trigger.x, trigger.y, trigger.z)
                .add(along(trigger.xRot, trigger.yRot).scale(HAND))
                .add(along(trigger.xRot - tilt, trigger.yRot).scale(reach))
                .add(along(trigger.xRot - tilt - Mth.HALF_PI, trigger.yRot).scale(lift))
                .add(right ? -2 : 2, 0, 0);
        Vec3 to = target.subtract(other.x, other.y, other.z).normalize();
        other.xRot = (float) -Math.acos(Mth.clamp(to.y, -1, 1));
        other.yRot = (float) Math.atan2(-to.x, -to.z);
        other.zRot = 0;
    }

    /** Hacia dónde apunta un brazo con ese giro. En el modelo, la Y va hacia abajo. */
    private static Vec3 along(float xRot, float yRot) {
        double out = Math.sin(xRot);
        return new Vec3(out * Math.sin(yRot), Math.cos(xRot), out * Math.cos(yRot));
    }

    /** Brazo estirado hacia donde mira. */
    private static void nailGun(HumanoidModel<?> model, boolean right) {
        ModelPart arm = right ? model.rightArm : model.leftArm;
        arm.xRot = -Mth.HALF_PI + model.head.xRot;
        arm.yRot = model.head.yRot;
        arm.zRot = 0;
    }
}
