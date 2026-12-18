package com.dougg865.element74.combat;

import com.dougg865.element74.registry.ModSounds;
import com.dougg865.element74.effect.NailedEffect;
import com.dougg865.element74.Element74;
import com.dougg865.element74.registry.ModEffects;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

import java.util.Map;
import java.util.WeakHashMap;

/** Tres clavos en menos de 3 segundos dejan clavado al enemigo. */
public final class NailPins {
    public static final TagKey<EntityType<?>> IMMUNE = TagKey.create(Registries.ENTITY_TYPE, Element74.id("cannot_be_nailed"));
    public static final int NAILS = 3;
    private static final int WINDOW = 60;
    private static final int PIN_TICKS = 40;
    private static final int IMMUNITY = 80;

    private static final class State {
        int count;
        long first;
        long immuneUntil;
    }

    private static final Map<LivingEntity, State> STATES = new WeakHashMap<>();

    private NailPins() {}

    public static void hit(LivingEntity target, boolean conductive) {
        if (!target.isAlive() || target.getType().is(IMMUNE)) return;
        long now = target.level().getGameTime();
        State state = STATES.computeIfAbsent(target, t -> new State());
        if (now < state.immuneUntil) return;
        if (now - state.first > WINDOW) state.count = 0;
        if (state.count++ == 0) state.first = now;
        if (state.count < NAILS) return;
        state.count = 0;
        int ticks = conductive ? PIN_TICKS * 3 / 2 : PIN_TICKS;
        state.immuneUntil = now + ticks + IMMUNITY;
        target.addEffect(new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.NAILED), ticks, conductive ? NailedEffect.CONDUCTIVE : 0));
        target.playSound(ModSounds.NAILED, 0.9F, 1);
    }
}
