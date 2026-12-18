package com.dougg865.element74.effect;

import net.minecraft.world.entity.player.Player;
import java.util.function.Predicate;
import com.dougg865.element74.combat.Rivals;
import com.dougg865.element74.registry.ModSounds;
import java.util.Comparator;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;
import com.dougg865.element74.registry.ModDamage;
import com.dougg865.element74.Element74;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** No puede andar, saltar ni volar, pero sí atacar. Con Conductor, da descargas al enemigo más cercano, y entre clavados se las pasan. */
public class NailedEffect extends MobEffect {
    /** Nivel del efecto con el encantamiento Conductor. */
    public static final int CONDUCTIVE = 1;
    private static final int ARC_INTERVAL = 10;
    private static final double ARC_RANGE = 8;
    private static final float ARC_DAMAGE = 2;

    public NailedEffect() {
        super(MobEffectCategory.HARMFUL, 0x7A8597);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, Element74.id("nailed"), -1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        addAttributeModifier(Attributes.FLYING_SPEED, Element74.id("nailed"), -1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        addAttributeModifier(Attributes.JUMP_STRENGTH, Element74.id("nailed"), -1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return amplifier >= CONDUCTIVE && duration % ARC_INTERVAL == 0;
    }

    @Override
    public boolean applyEffectTick(LivingEntity target, int amplifier) {
        if (!(target.level() instanceof ServerLevel level)) return true;
        // Entre clavados se reparten la descarga: cada uno recibe la suya, así juntar a muchos alarga la cadena y no multiplica el daño.
        LivingEntity linked = nearest(level, target, NailedEffect::isConductive);
        if (linked != null) {
            arc(level, target, linked);
            target.hurt(ModDamage.source(level, ModDamage.SHOCK, null, target.getLastHurtByMob()), ARC_DAMAGE);
        }
        // Y el clavado hace de torre: alcanza también al enemigo suelto más cercano.
        if (target.getLastHurtByMob() instanceof Player player) {
            LivingEntity loose = nearest(level, target, e -> !isConductive(e) && Rivals.isFighting(player, e));
            if (loose != null) {
                arc(level, target, loose);
                loose.hurt(ModDamage.source(level, ModDamage.SHOCK, null, player), ARC_DAMAGE);
            }
        }
        return true;
    }

    private static LivingEntity nearest(ServerLevel level, LivingEntity from, Predicate<LivingEntity> wanted) {
        return level.getEntitiesOfClass(LivingEntity.class, from.getBoundingBox().inflate(ARC_RANGE), e -> e != from && e.isAlive() && wanted.test(e)).stream()
                .filter(from::hasLineOfSight).min(Comparator.comparingDouble(from::distanceToSqr)).orElse(null);
    }

    private static void arc(ServerLevel level, LivingEntity a, LivingEntity b) {
        Vec3 from = a.getBoundingBox().getCenter();
        Vec3 to = b.getBoundingBox().getCenter();
        int steps = (int) (from.distanceTo(to) * 4);
        for (int i = 0; i <= steps; i++) {
            Vec3 at = from.lerp(to, i / (double) Math.max(1, steps));
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 1, 0.06, 0.06, 0.06, 0);
        }
        level.playSound(null, a.blockPosition(), ModSounds.SHOCK, SoundSource.PLAYERS, 0.6F, 1);
    }

    private static boolean isConductive(LivingEntity e) {
        return e.getActiveEffects().stream().anyMatch(effect -> effect.getEffect().value() instanceof NailedEffect && effect.getAmplifier() >= CONDUCTIVE);
    }
}
