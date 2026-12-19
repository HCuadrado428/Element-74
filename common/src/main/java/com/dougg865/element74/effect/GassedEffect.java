package com.dougg865.element74.effect;

import com.dougg865.element74.registry.ModDamage;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

/** Entre el gas no distingue a nadie: se tambalea y ataca a lo primero que tenga al lado. */
public class GassedEffect extends MobEffect {
    private static final int STAGGER_INTERVAL = 5;
    private static final int DAMAGE_INTERVAL = 20;
    private static final double REACH = 8;
    private static final TargetingConditions ANYONE = TargetingConditions.forCombat().range(REACH).ignoreLineOfSight().ignoreInvisibilityTesting();

    public GassedEffect() {
        super(MobEffectCategory.HARMFUL, 0x93B03A);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % STAGGER_INTERVAL == 0;
    }

    @Override
    public boolean applyEffectTick(LivingEntity target, int amplifier) {
        if (!(target.level() instanceof ServerLevel level)) return true;
        if (target.onGround()) {
            double angle = target.getRandom().nextDouble() * Math.PI * 2;
            target.push(Math.cos(angle) * 0.14, 0, Math.sin(angle) * 0.14);
            target.hurtMarked = true;
        }
        if (target.tickCount % DAMAGE_INTERVAL < STAGGER_INTERVAL) target.hurt(ModDamage.source(level, ModDamage.GAS, null, null), 1);
        if (target instanceof Mob mob) {
            LivingEntity near = level.getNearestEntity(level.getEntitiesOfClass(LivingEntity.class, mob.getBoundingBox().inflate(REACH, 3, REACH), e -> e != mob && mob.canAttackType(e.getType())),
                    ANYONE, mob, mob.getX(), mob.getY(), mob.getZ());
            if (near != null) mob.setTarget(near);
        }
        return true;
    }
}
