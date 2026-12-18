package com.dougg865.element74.combat;

import com.dougg865.element74.Config;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;

import java.util.UUID;

/** Tus mascotas y monturas no reciben daño de tus armas. */
public final class Friendly {
    private Friendly() {}

    public static boolean isPetOf(UUID owner, LivingEntity target) {
        return owner != null && Config.get().protectPets && target instanceof OwnableEntity pet && pet.getOwnerReference() != null && owner.equals(pet.getOwnerReference().getUUID());
    }
}
