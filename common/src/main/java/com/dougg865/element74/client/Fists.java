package com.dougg865.element74.client;

import com.dougg865.element74.item.GauntletItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;

/** El puñetazo visto desde fuera: coge impulso con el hombro, estira el brazo y lo recoge. */
public final class Fists {
    /** Salir, aguantar y recoger, en ticks. El puño cohete aguanta lo que dura la embestida. */
    private static final float OUT = 1.5F, BACK = 6;
    private static final int HOLD = 2;
    /** Por si el aviso de soltar no llega nunca. */
    private static final int LONGEST_CHARGE = 1200;
    private static final float SHOULDER = 5;
    /** Lo que se recoge el brazo, en píxeles. */
    private static final float PULL = 7;

    private record Fist(boolean quick, boolean charging, long since, int hold) {
        float age(float partialTick) {
            return now() - since + partialTick;
        }

        boolean over(float partialTick) {
            float age = age(partialTick);
            return age < 0 || age > (charging ? LONGEST_CHARGE : OUT + hold + BACK);
        }
    }

    private static final Map<Integer, Fist> FISTS = new HashMap<>();
    /** Último aviso de que otro jugador lleva el guantelete encima. El servidor lo repite cada segundo. */
    private static final Map<Integer, Long> CARRIED = new HashMap<>();
    private static final int CARRY_TIMEOUT = 50;

    private Fists() {}

    private static long now() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level == null ? 0 : mc.level.getGameTime();
    }

    /** Solo hace falta con la tecla: con el guantelete en la mano la carga ya se sabe. */
    public static void charge(int entity) {
        FISTS.put(entity, new Fist(true, true, now(), 0));
    }

    public static void carry(int entity) {
        CARRIED.put(entity, now());
    }

    /** Lo lleva en el inventario, pero no en la mano: entonces se ve puesto en la mano libre. */
    static boolean wearsGauntlet(Player player) {
        if (player.getMainHandItem().getItem() instanceof GauntletItem || player.getOffhandItem().getItem() instanceof GauntletItem) return false;
        if (player == Minecraft.getInstance().player) return player.getInventory().hasAnyMatching(stack -> stack.getItem() instanceof GauntletItem);
        Long seen = CARRIED.get(player.getId());
        return seen != null && now() - seen < CARRY_TIMEOUT;
    }

    public static void cancel(int entity) {
        FISTS.remove(entity);
    }

    public static void swing(int entity, boolean quick, int hold) {
        FISTS.put(entity, new Fist(quick, false, now(), Math.max(HOLD, hold)));
    }

    private static Fist of(LivingEntity entity, float partialTick) {
        Fist fist = FISTS.get(entity.getId());
        if (fist == null) return null;
        if (!fist.over(partialTick)) return fist;
        FISTS.remove(entity.getId());
        return null;
    }

    /** Con la tecla, el guantelete sale en la mano libre mientras dura el golpe. */
    static boolean showsGauntlet(LivingEntity entity, float partialTick) {
        Fist fist = of(entity, partialTick);
        return fist != null && fist.quick;
    }

    static void pose(HumanoidModel<?> model, LivingEntity entity, float age) {
        float partialTick = age - (float) Math.floor(age);
        Fist fist = of(entity, partialTick);
        boolean mainRight = entity.getMainArm() == HumanoidArm.RIGHT;
        if (fist != null) {
            boolean right = fist.quick != mainRight;
            if (fist.charging) {
                windUp(model, right, Math.min(1, fist.age(partialTick) / GauntletItem.CHARGE_TICKS), age);
                return;
            }
            float t = fist.age(partialTick);
            // Arranca desde atrás del todo: se nota el latigazo aunque el golpe sea rápido.
            float out = Mth.clamp(t / OUT, 0, 1);
            float back = Mth.clamp((t - OUT - fist.hold) / BACK, 0, 1);
            back = back * back * (3 - 2 * back);
            punch(model, right, out, 1 - back);
        }
    }

    /** Puño recto a la altura del pecho, recogido hacia atrás como en boxeo. Cargado del todo, tiembla. */
    static void windUp(HumanoidModel<?> model, boolean right, float charge, float age) {
        float ease = 1 - (1 - charge) * (1 - charge);
        float shake = charge >= 1 ? Mth.sin(age * 2.5F) * 0.025F : 0;
        float side = right ? 1 : -1;
        twist(model, 0.35F * ease * side, 1);
        ModelPart other = right ? model.leftArm : model.rightArm;
        straight(model, right, ease, PULL * ease);
        (right ? model.rightArm : model.leftArm).xRot += shake;
        // La otra mano por delante, en guardia.
        other.xRot = Mth.lerp(ease * 0.8F, other.xRot, -0.9F + model.head.xRot * 0.5F);
        other.yRot = Mth.lerp(ease * 0.8F, other.yRot, 0.35F * side);
    }

    /** Sale en línea recta desde donde lo dejó la carga. */
    private static void punch(HumanoidModel<?> model, boolean right, float out, float weight) {
        twist(model, Mth.lerp(out, 0.35F, -0.5F) * (right ? 1 : -1), weight);
        straight(model, right, weight, Mth.lerp(out, PULL, 0) * weight);
    }

    /** Brazo estirado hacia donde mira. Para recogerlo, se desliza entero hacia atrás: los brazos del juego no tienen codo. */
    private static void straight(HumanoidModel<?> model, boolean right, float weight, float back) {
        ModelPart arm = right ? model.rightArm : model.leftArm;
        float pitch = model.head.xRot;
        float yaw = Mth.wrapDegrees(model.head.yRot * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD;
        arm.xRot = Mth.lerp(weight, arm.xRot, -Mth.HALF_PI + pitch);
        arm.yRot = Mth.lerp(weight, arm.yRot, yaw);
        arm.zRot = Mth.lerp(weight, arm.zRot, 0);
        arm.x += Mth.sin(yaw) * Mth.cos(pitch) * back;
        arm.y += 2 * weight - Mth.sin(pitch) * back;
        arm.z += Mth.cos(yaw) * Mth.cos(pitch) * back;
    }

    /** Gira el tronco y lleva los hombros con él. En positivo, el hombro derecho va hacia atrás. */
    private static void twist(HumanoidModel<?> model, float angle, float weight) {
        float yaw = Mth.lerp(weight, model.body.yRot, angle);
        model.body.yRot = yaw;
        float x = Mth.cos(yaw) * SHOULDER;
        float z = Mth.sin(yaw) * SHOULDER;
        model.rightArm.x = -x;
        model.rightArm.z = z;
        model.leftArm.x = x;
        model.leftArm.z = -z;
    }
}
