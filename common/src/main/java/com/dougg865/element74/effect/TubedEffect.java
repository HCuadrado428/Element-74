package com.dougg865.element74.effect;

import com.dougg865.element74.registry.ModItems;
import com.dougg865.element74.registry.ModSounds;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;

/** Con un tubo encajado en la cabeza no ve nada: olvida a quién perseguía y anda sin rumbo hasta que se le sale. */
public class TubedEffect extends MobEffect {
    private static final int INTERVAL = 5;
    private static final float USUAL_DROP_CHANCE = 0.085F;

    public TubedEffect() {
        super(MobEffectCategory.HARMFUL, 0x44424F);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % INTERVAL == 0;
    }

    @Override
    public boolean applyEffectTick(LivingEntity target, int amplifier) {
        if (!(target.level() instanceof ServerLevel)) return true;
        MobEffectInstance effect = target.getEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(this));
        if (effect != null && effect.getDuration() <= INTERVAL) popOff(target);
        if (target instanceof Mob mob) {
            mob.setTarget(null);
            if (effect != null && effect.getDuration() % (INTERVAL * 3) == 0) {
                double angle = mob.getRandom().nextDouble() * Math.PI * 2;
                mob.getNavigation().moveTo(mob.getX() + Math.cos(angle) * 5, mob.getY(), mob.getZ() + Math.sin(angle) * 5, 1.4);
            }
        }
        return true;
    }

    private static void popOff(LivingEntity target) {
        if (!target.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.EMPTY_TUBE)) return;
        target.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        if (target instanceof Mob mob) mob.setDropChance(EquipmentSlot.HEAD, USUAL_DROP_CHANCE);
        target.spawnAtLocation(ModItems.EMPTY_TUBE, 1);
        target.playSound(ModSounds.TUBE_POP, 1, 1);
    }
}
