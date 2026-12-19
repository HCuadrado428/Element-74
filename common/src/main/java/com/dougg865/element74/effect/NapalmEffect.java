package com.dougg865.element74.effect;

import com.dougg865.element74.block.NapalmFireBlock;
import com.dougg865.element74.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/** Lleva napalm pegado: arde y deja un rastro de fuego por donde pasa. El agua se lo quita. */
public class NapalmEffect extends MobEffect {
    public NapalmEffect() {
        super(MobEffectCategory.HARMFUL, 0xF28A24);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 3 == 0;
    }

    @Override
    public boolean applyEffectTick(LivingEntity target, int amplifier) {
        if (!(target.level() instanceof ServerLevel level)) return true;
        if (target.isInWaterOrRain()) return false;
        target.igniteForSeconds(2);
        if (target.onGround()) NapalmFireBlock.place(level, target.blockPosition(), Direction.DOWN, ModBlocks.NAPALM_FIRE);
        return true;
    }
}
