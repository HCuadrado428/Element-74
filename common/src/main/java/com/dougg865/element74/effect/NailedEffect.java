package com.dougg865.element74.effect;

import java.util.Comparator;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;
import com.dougg865.element74.registry.ModDamage;
import com.dougg865.element74.Element74;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** No puede andar, saltar ni volar, pero sí atacar. Con Conductor, los clavados cercanos se pasan descargas. */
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
        // Una descarga por intervalo con el más cercano: juntar a muchos alarga la cadena, no multiplica el daño.
        LivingEntity other = level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(ARC_RANGE), e -> e != target && e.isAlive() && isConductive(e)).stream()
                .filter(target::hasLineOfSight).min(Comparator.comparingDouble(target::distanceToSqr)).orElse(null);
        if (other == null) return true;
        Vec3 from = target.getBoundingBox().getCenter();
        Vec3 to = other.getBoundingBox().getCenter();
        int steps = (int) (from.distanceTo(to) * 4);
        for (int i = 0; i <= steps; i++) {
            Vec3 at = from.lerp(to, i / (double) Math.max(1, steps));
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 1, 0.06, 0.06, 0.06, 0);
        }
        level.playSound(null, target.blockPosition(), SoundEvents.REDSTONE_TORCH_BURNOUT, SoundSource.PLAYERS, 0.5F, 1.8F);
        target.hurt(ModDamage.source(level, ModDamage.SHOCK, null, target.getLastHurtByMob()), ARC_DAMAGE);
        return true;
    }

    private static boolean isConductive(LivingEntity e) {
        return e.getActiveEffects().stream().anyMatch(effect -> effect.getEffect().value() instanceof NailedEffect && effect.getAmplifier() >= CONDUCTIVE);
    }
}
