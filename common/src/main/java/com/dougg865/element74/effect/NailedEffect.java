package com.dougg865.element74.effect;

import com.dougg865.element74.Element74;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** No puede andar, saltar ni volar, pero sí atacar. */
public class NailedEffect extends MobEffect {
    public NailedEffect() {
        super(MobEffectCategory.HARMFUL, 0x7A8597);
        addAttributeModifier(Attributes.MOVEMENT_SPEED, Element74.id("nailed"), -1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        addAttributeModifier(Attributes.FLYING_SPEED, Element74.id("nailed"), -1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        addAttributeModifier(Attributes.JUMP_STRENGTH, Element74.id("nailed"), -1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }
}
