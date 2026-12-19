package com.dougg865.element74.client;

import com.dougg865.element74.item.DisposableLauncherItem;
import com.dougg865.element74.item.GauntletItem;
import com.dougg865.element74.item.HarpoonGunItem;
import com.dougg865.element74.item.NailGunItem;
import com.dougg865.element74.item.SawLauncherItem;
import com.dougg865.element74.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;

/** Lo que se mueven las armas al disparar y al recargar. */
public final class Recoil {
    /** Cuánto empuja y cuántos ticks tarda en volver a su sitio. */
    public enum Shot {
        NAIL(0.4F, 4), SAW(0.75F, 8), HARPOON(1.1F, 12), ROCKET(1.3F, 14);

        private final float strength;
        private final int ticks;

        Shot(float strength, int ticks) {
            this.strength = strength;
            this.ticks = ticks;
        }
    }

    private record Kick(Shot shot, boolean offHand, long since) {}

    private static final float ATTACK = 0.7F;
    private static final int DRUM_TICKS = 3;
    private static final Map<Integer, Kick> KICKS = new HashMap<>();
    private static int drumShots;
    private static long drumSince;
    private static boolean reloading;

    private Recoil() {}

    private static long now() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level == null ? 0 : mc.level.getGameTime();
    }

    public static void fire(int entity, Shot shot, boolean offHand) {
        KICKS.put(entity, new Kick(shot, offHand, now()));
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !(mc.level.getEntity(entity) instanceof LivingEntity shooter)) return;
        if (shooter == mc.player && shot == Shot.NAIL) {
            drumShots++;
            drumSince = now();
        }
        smoke(shooter, shot, offHand);
    }

    private static void smoke(LivingEntity shooter, Shot shot, boolean offHand) {
        boolean right = offHand != (shooter.getMainArm() == HumanoidArm.RIGHT);
        Vec3 look = shooter.getLookAngle();
        Vec3 side = Vec3.directionFromRotation(0, shooter.getYRot() + 90).scale(right ? 0.32 : -0.32);
        Vec3 muzzle = shooter.getEyePosition().add(look.scale(1.1)).add(side).subtract(0, 0.22, 0);
        switch (shot) {
            case NAIL -> puff(shooter, ParticleTypes.SMOKE, muzzle, look, 1);
            case SAW -> puff(shooter, ParticleTypes.CRIT, muzzle, look, 4);
            case HARPOON -> {
                puff(shooter, ParticleTypes.SMOKE, muzzle, look, 6);
                puff(shooter, ParticleTypes.WHITE_SMOKE, muzzle, look, 4);
            }
            case ROCKET -> {
                puff(shooter, ParticleTypes.FLAME, muzzle, look, 5);
                // El chorro sale por detrás.
                puff(shooter, ParticleTypes.CAMPFIRE_COSY_SMOKE, shooter.getEyePosition().subtract(look.scale(1)).add(side), look.scale(-1), 5);
                puff(shooter, ParticleTypes.FLAME, shooter.getEyePosition().subtract(look.scale(0.9)).add(side), look.scale(-2), 8);
            }
        }
    }

    private static void puff(LivingEntity shooter, ParticleOptions particle, Vec3 at, Vec3 direction, int count) {
        for (int i = 0; i < count; i++) {
            double speed = 0.04 + shooter.getRandom().nextDouble() * 0.08;
            shooter.level().addParticle(particle, at.x + spread(shooter), at.y + spread(shooter), at.z + spread(shooter),
                    direction.x * speed + spread(shooter) * 0.2, direction.y * speed + spread(shooter) * 0.2, direction.z * speed + spread(shooter) * 0.2);
        }
    }

    private static double spread(LivingEntity shooter) {
        return (shooter.getRandom().nextDouble() - 0.5) * 0.12;
    }

    /** Golpe seco hacia atrás y vuelta suave. */
    public static float kick(Entity entity, boolean offHand, float partialTick) {
        Kick kick = KICKS.get(entity.getId());
        if (kick == null || kick.offHand != offHand) return 0;
        float age = now() - kick.since + partialTick;
        if (age < 0 || age > ATTACK + kick.shot.ticks) {
            KICKS.remove(entity.getId());
            return 0;
        }
        if (age < ATTACK) return kick.shot.strength * age / ATTACK;
        float left = 1 - (age - ATTACK) / kick.shot.ticks;
        return kick.shot.strength * left * left;
    }

    /** Vueltas del tambor de clavos: avanza un cuarto por disparo. */
    public static float drum(float partialTick) {
        float turn = Mth.clamp((now() - drumSince + partialTick) / DRUM_TICKS, 0, 1);
        return (drumShots - 1 + turn * (2 - turn)) * 90;
    }

    /** De 0 a 1 y vuelta a 0: el arma se ladea para meter la munición y se endereza. */
    public static float reload(ItemStack stack, float partialTick) {
        LocalPlayer player = Minecraft.getInstance().player;
        Item ammo = ammo(stack);
        if (player == null || ammo == null || !player.getAbilities().instabuild && player.getInventory().countItem(ammo) == 0) return 0;
        float left = player.getCooldowns().getCooldownPercent(stack.getItem(), partialTick);
        return smooth((0.85F - left) / 0.25F) * smooth(left / 0.2F);
    }

    private static Item ammo(ItemStack stack) {
        if (stack.getItem() instanceof SawLauncherItem) return ModItems.SAW_BLADE;
        return stack.getItem() instanceof HarpoonGunItem ? ModItems.HARPOON : null;
    }

    public static float smooth(float t) {
        t = Mth.clamp(t, 0, 1);
        return t * t * (3 - 2 * t);
    }

    /** Las que llevan su propia animación: el juego no tiene que esconderlas y volver a sacarlas en cada uso. */
    public static boolean steady(ItemStack stack) {
        Item item = stack.getItem();
        return item instanceof SawLauncherItem || item instanceof NailGunItem || item instanceof HarpoonGunItem || item instanceof DisposableLauncherItem || item instanceof GauntletItem;
    }

    /** Chasquido al encajar la munición. */
    static void tick(LocalPlayer player) {
        ItemStack held = player.getMainHandItem();
        boolean before = reloading;
        reloading = ammo(held) != null && player.getCooldowns().getCooldownPercent(held.getItem(), 0) > 0.2F;
        if (before && !reloading && reload(held, 0) > 0) player.playSound(SoundEvents.CROSSBOW_LOADING_END.value(), 0.5F, 1.1F);
    }
}
