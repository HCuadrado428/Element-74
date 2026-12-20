package com.dougg865.element74.combat;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.tags.FluidTags;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Predicate;
import com.dougg865.element74.network.ImpactPayload;
import com.dougg865.element74.registry.ModDamage;
import com.dougg865.element74.Config;
import com.dougg865.element74.Feats;
import com.dougg865.element74.item.WolframArmorItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.Vec3;

/** El fuego no daña a quien lleva la armadura de wolframio: la pone al rojo. El agua la enfría de golpe. */
public final class HotArmor {
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final String HEAT = "Heat";
    /** El calor se mide en ticks: lo que tarda en enfriarse sola. */
    private static final int TICKS_PER_SECOND = 20;
    /** Se apunta cada pocos ticks, para no mandar el casco por la red en cada uno. */
    private static final int STEP = 5;
    /** Con las cuatro piezas, de fría a tope: dos segundos en lava, cinco ardiendo. */
    private static final int LAVA_SECONDS = 2;
    private static final int FIRE_SECONDS = 5;
    private static final float REDUCTION_PER_PIECE = 0.2F;
    /** Con las cuatro piezas, tres impulsos seguidos bastan para ponerla al rojo. */
    private static final int BOOSTS_TO_FILL = 8;
    private static final double JET_REACH = 8;
    private static final double RISING_SPEED = 1.2;
    private static final double GEYSER_SPEED = 1.6;
    private static final int MAX_RISING_TICKS = 30;
    private static final Map<ServerPlayer, Integer> RISING = new WeakHashMap<>();
    private static final double SPLASH_RADIUS = 3;

    private HotArmor() {}

    public static int max() {
        return Math.max(1, Config.get().armorHeatSeconds) * TICKS_PER_SECOND;
    }

    /** Por debajo de un tercio ya solo está templada. */
    public static boolean isHot(LivingEntity wearer) {
        return heat(wearer) * 3 >= max();
    }

    public static int pieces(LivingEntity wearer) {
        int pieces = 0;
        for (EquipmentSlot slot : SLOTS) if (wearer.getItemBySlot(slot).getItem() instanceof WolframArmorItem) pieces++;
        return pieces;
    }

    public static int heat(LivingEntity wearer) {
        return heat(carrier(wearer));
    }

    /** La primera pieza que lleve, de arriba abajo, guarda el calor de todas. */
    private static ItemStack carrier(LivingEntity wearer) {
        for (EquipmentSlot slot : SLOTS) {
            ItemStack stack = wearer.getItemBySlot(slot);
            if (stack.getItem() instanceof WolframArmorItem) return stack;
        }
        return ItemStack.EMPTY;
    }

    private static int heat(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? 0 : data.copyTag().getInt(HEAT);
    }

    private static void store(ItemStack stack, int heat) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            if (heat > 0) tag.putInt(HEAT, heat);
            else tag.remove(HEAT);
        });
    }

    public static void setHeat(LivingEntity wearer, int heat) {
        ItemStack carrier = carrier(wearer);
        if (carrier.isEmpty()) return;
        boolean wasHot = isHot(wearer);
        store(carrier, Math.max(0, Math.min(max(), heat)));
        if (!wasHot && isHot(wearer) && wearer.level() instanceof ServerLevel level) {
            level.playSound(null, wearer.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.7F, 0.6F);
        }
        // En el agua ya suena el vapor.
        if (wasHot && !isHot(wearer) && !wearer.isInWater() && wearer.level() instanceof ServerLevel level) {
            level.playSound(null, wearer.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.35F, 0.7F);
        }
    }

    /** Lo llama cada pieza puesta; solo cuenta la que guarda el calor. */
    public static void tick(ServerPlayer player, ItemStack stack) {
        ItemStack carrier = carrier(player);
        if (stack != carrier) {
            // Si se quita, o se pone otra por encima, la que deja de llevar la cuenta se queda fría.
            if (heat(stack) > 0) store(stack, 0);
            return;
        }
        int heat = heat(stack);
        if (heat > 0 && player.isInWater()) {
            if (isHot(player)) steam(player, (float) heat / max(), Config.get().steamRadius);
            setHeat(player, 0);
            return;
        }
        if (player.tickCount % STEP != 0) return;
        int seconds = player.isInLava() ? LAVA_SECONDS : player.isOnFire() ? FIRE_SECONDS : 0;
        if (seconds > 0) setHeat(player, heat + Math.max(1, max() * STEP * pieces(player) / (SLOTS.length * seconds * TICKS_PER_SECOND)));
        else if (heat > 0) setHeat(player, heat - STEP * (player.isInWaterOrRain() ? 3 : 1));
        if (isHot(player) && player.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.SMOKE, player.getX(), player.getY() + 1.2, player.getZ(), 1, 0.25, 0.4, 0.25, 0);
            if (level.random.nextInt(4) == 0) level.sendParticles(ParticleTypes.SMALL_FLAME, player.getX(), player.getY() + 1, player.getZ(), 1, 0.3, 0.5, 0.3, 0);
        }
    }

    /** Con las cuatro piezas, ni la lava. */
    public static boolean isFireproof(LivingEntity victim) {
        return victim instanceof Player && pieces(victim) >= SLOTS.length;
    }

    /** Devuelve el daño que pasa: cada pieza se queda con parte del fuego. */
    public static float absorb(LivingEntity victim, DamageSource source, float amount) {
        if (!(victim instanceof ServerPlayer) || !source.is(DamageTypeTags.IS_FIRE)) return amount;
        int pieces = pieces(victim);
        if (pieces == 0) return amount;
        // Lava y arder ya calientan en cada tick; esto es para magma, hogueras y bolas de fuego.
        if (!victim.isOnFire() && !victim.isInLava()) setHeat(victim, heat(victim) + (source.getDirectEntity() instanceof Projectile ? max() / 3 : 4));
        return amount * (1 - REDUCTION_PER_PIECE * pieces);
    }

    public static void afterHit(LivingEntity victim, DamageSource source) {
        if (!(source.getEntity() instanceof LivingEntity attacker) || source.getDirectEntity() != attacker || attacker == victim) return;
        if (victim instanceof ServerPlayer player && isHot(player) && !Rivals.isFriend(player, attacker)) attacker.igniteForSeconds(Config.get().armorBurnSeconds);
        if (attacker instanceof ServerPlayer player && isHot(player) && aimedAt(player, victim, source)) victim.igniteForSeconds(Config.get().armorBurnSeconds);
    }

    /** A quien golpeas a propósito, sí; a quien solo pilla la onda de una caída, solo si es un enemigo. */
    private static boolean aimedAt(ServerPlayer player, LivingEntity victim, DamageSource source) {
        return source.is(ModDamage.SLAM) ? Rivals.isFighting(player, victim) : !Rivals.isFriend(player, victim);
    }

    /** Cada impulso de la mochila calienta la armadura. Si ya está al rojo, quema a los que deja debajo. */
    public static void boost(ServerPlayer player) {
        int pieces = pieces(player);
        if (pieces == 0) return;
        if (isHot(player)) {
            ServerLevel level = player.serverLevel();
            for (int i = 0; i < 40; i++) {
                double x = level.random.nextGaussian() * 0.12;
                double z = level.random.nextGaussian() * 0.12;
                level.sendParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 0.3, player.getZ(), 0, x, -0.35 - level.random.nextDouble() * 0.35, z, 1);
            }
            Vec3 at = player.position();
            AABB below = new AABB(at.x - 2.5, at.y - JET_REACH, at.z - 2.5, at.x + 2.5, at.y + 0.5, at.z + 2.5);
            burn(player, below, e -> player.hasLineOfSight(e));
        }
        setHeat(player, heat(player) + max() * pieces / (SLOTS.length * BOOSTS_TO_FILL) + 1);
    }

    /** Al aterrizar en picado. */
    static void fireRing(ServerPlayer player, double radius) {
        if (!isHot(player)) return;
        ServerLevel level = player.serverLevel();
        for (int i = 0; i < 60; i++) {
            double angle = i * Math.PI / 30;
            level.sendParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 0.15, player.getZ(), 0, Math.cos(angle), 0.06, Math.sin(angle), 0.12 + radius * 0.05 * (0.8 + 0.4 * level.random.nextDouble()));
        }
        burn(player, player.getBoundingBox().inflate(radius, 1.5, radius), e -> e.distanceToSqr(player) <= radius * radius);
        level.playSound(null, player.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1, 0.5F);
    }

    /** Uno que va ardiendo se estampa: prende a los que tenga al lado. */
    static void splash(ServerPlayer player, LivingEntity burning) {
        if (!isHot(player)) return;
        Vec3 at = burning.getBoundingBox().getCenter();
        player.serverLevel().sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 40, 0.3, 0.4, 0.3, 0.12);
        burn(player, burning.getBoundingBox().inflate(SPLASH_RADIUS), e -> e != burning && e.hasLineOfSight(burning));
    }

    private static void burn(ServerPlayer player, AABB area, Predicate<LivingEntity> reached) {
        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class, area, e -> Rivals.isFighting(player, e) && reached.test(e))) {
            target.igniteForSeconds(Config.get().armorBurnSeconds);
        }
    }

    /** Caída en picado al agua con la armadura al rojo: todo el vapor de golpe, y hacia arriba otra vez. */
    public static void geyser(ServerPlayer player) {
        if (!isHot(player)) return;
        steam(player, 1, Config.get().steamRadius * 1.6);
        setHeat(player, 0);
        int depth = 0;
        while (depth < 8 && player.level().getFluidState(player.blockPosition().above(depth)).is(FluidTags.WATER)) depth++;
        RISING.put(player, 0);
        tickGeyser(player);
        ServerLevel level = player.serverLevel();
        for (int i = 0; i < 40; i++) {
            level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + depth, player.getZ(), 0, level.random.nextGaussian() * 0.06, 0.4 + level.random.nextDouble() * 0.8, level.random.nextGaussian() * 0.06, 1);
        }
        level.sendParticles(ParticleTypes.SPLASH, player.getX(), player.getY() + depth, player.getZ(), 60, 1, 0.2, 1, 0.3);
        level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_SPLASH, SoundSource.PLAYERS, 1.2F, 0.7F);
        ImpactPayload.send(player, 0.8F);
        Feats.award(player, Feats.GEYSER);
    }

    /** El agua frena mucho: sigue empujando hasta que sale. */
    public static void tickGeyser(ServerPlayer player) {
        Integer ticks = RISING.get(player);
        if (ticks == null) return;
        boolean out = !player.isInWater();
        if (out || ticks >= MAX_RISING_TICKS) RISING.remove(player);
        else RISING.put(player, ticks + 1);
        Vec3 v = player.getDeltaMovement();
        player.setDeltaMovement(v.x, out ? GEYSER_SPEED : RISING_SPEED, v.z);
        player.hurtMarked = true;
        player.resetFallDistance();
        // Como una carga de viento: caer desde donde te ha subido el géiser no hace daño.
        player.currentImpulseImpactPos = player.position();
        player.setIgnoreFallDamageFromCurrentImpulse(true);
    }

    private static void steam(ServerPlayer player, float strength, double radius) {
        ServerLevel level = player.serverLevel();
        Vec3 center = player.getBoundingBox().getCenter();
        for (ServerPlayer viewer : level.players()) {
            if (viewer == player) {
                // A ti no te ciega: solo lo ves salir alrededor de los pies.
                for (int i = 0; i < 32; i++) {
                    double angle = i * Math.PI / 16;
                    level.sendParticles(viewer, ParticleTypes.CLOUD, false, center.x + Math.cos(angle) * 2, player.getY() + 0.2, center.z + Math.sin(angle) * 2, 0, Math.cos(angle), 0.1, Math.sin(angle), 0.25);
                }
                continue;
            }
            level.sendParticles(viewer, ParticleTypes.CLOUD, false, center.x, center.y, center.z, 90, radius * 0.3, 0.7, radius * 0.3, 0.12);
            level.sendParticles(viewer, ParticleTypes.CAMPFIRE_COSY_SMOKE, false, center.x, center.y + 0.5, center.z, 14, radius * 0.25, 0.4, radius * 0.25, 0.02);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 1.6F, 0.6F);
        int hit = 0;
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius), e -> Rivals.isFighting(player, e))) {
            Vec3 away = target.position().subtract(player.position());
            if (away.length() > radius + 1 || !player.hasLineOfSight(target)) continue;
            double push = 1.5 * strength * (1 - Math.min(1, away.length() / (radius + 1)) * 0.5);
            target.knockback(push, -away.x, -away.z);
            target.hurtMarked = true;
            int ticks = (int) (Config.get().steamBlindSeconds * TICKS_PER_SECOND * strength);
            target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, ticks), player);
            // La ceguera no afecta a los monstruos: lo que hacen es perderte de vista.
            if (target instanceof Mob mob) {
                mob.setTarget(null);
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 2), player);
            }
            hit++;
        }
        if (hit >= 3) Feats.award(player, Feats.SAUNA);
    }
}
