package com.dougg865.element74.combat;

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
            if (isHot(player)) steam(player, (float) heat / max());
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
        return victim instanceof ServerPlayer && pieces(victim) >= SLOTS.length;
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
        if (attacker instanceof ServerPlayer player && isHot(player) && !Rivals.isFriend(player, victim)) victim.igniteForSeconds(Config.get().armorBurnSeconds);
    }

    private static void steam(ServerPlayer player, float strength) {
        ServerLevel level = player.serverLevel();
        double radius = Config.get().steamRadius;
        Vec3 center = player.getBoundingBox().getCenter();
        level.sendParticles(ParticleTypes.CLOUD, center.x, center.y, center.z, 90, radius * 0.3, 0.7, radius * 0.3, 0.12);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, center.x, center.y + 0.5, center.z, 14, radius * 0.25, 0.4, radius * 0.25, 0.02);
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
