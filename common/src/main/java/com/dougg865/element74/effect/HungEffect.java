package com.dougg865.element74.effect;

import com.dougg865.element74.Element74;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Colgado de la pared: ni se mueve, ni cae, ni lo mueven. */
public class HungEffect extends NailedEffect {
    public HungEffect() {
        addAttributeModifier(Attributes.GRAVITY, Element74.id("hung"), -1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        addAttributeModifier(Attributes.KNOCKBACK_RESISTANCE, Element74.id("hung"), 1, AttributeModifier.Operation.ADD_VALUE);
    }
}
