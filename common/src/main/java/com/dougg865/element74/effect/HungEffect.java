package com.dougg865.element74.effect;

import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Colgado de la pared: ni se mueve, ni cae, ni lo mueven. Lo de no caer está en LivingEntityMixin. */
public class HungEffect extends NailedEffect {
    public HungEffect() {
        addAttributeModifier(Attributes.KNOCKBACK_RESISTANCE, "5c1f2f0e-74a1-4b5a-9d0e-0a7474747403", 1, AttributeModifier.Operation.ADDITION);
    }
}
