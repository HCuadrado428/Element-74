package com.dougg865.element74.registry;

import com.dougg865.element74.Element74;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public final class ModDamage {
    public static final ResourceKey<DamageType> SAW = ResourceKey.create(Registries.DAMAGE_TYPE, Element74.id("saw"));
    public static final ResourceKey<DamageType> MINE = ResourceKey.create(Registries.DAMAGE_TYPE, Element74.id("mine"));

    public static final ResourceKey<DamageType> NAIL = ResourceKey.create(Registries.DAMAGE_TYPE, Element74.id("nail"));
    public static final ResourceKey<DamageType> GAUNTLET = ResourceKey.create(Registries.DAMAGE_TYPE, Element74.id("gauntlet"));
    public static final ResourceKey<DamageType> SHIELD = ResourceKey.create(Registries.DAMAGE_TYPE, Element74.id("shield"));
    public static final ResourceKey<DamageType> SLAM = ResourceKey.create(Registries.DAMAGE_TYPE, Element74.id("slam"));
    public static final ResourceKey<DamageType> SHOCK = ResourceKey.create(Registries.DAMAGE_TYPE, Element74.id("shock"));
    public static final ResourceKey<DamageType> HARPOON = ResourceKey.create(Registries.DAMAGE_TYPE, Element74.id("harpoon"));
    public static final ResourceKey<DamageType> GAS = ResourceKey.create(Registries.DAMAGE_TYPE, Element74.id("gas"));
    public static final ResourceKey<DamageType> GAS_BLAST = ResourceKey.create(Registries.DAMAGE_TYPE, Element74.id("gas_blast"));
    public static final ResourceKey<DamageType> NAPALM = ResourceKey.create(Registries.DAMAGE_TYPE, Element74.id("napalm"));
    public static final ResourceKey<DamageType> TUBE = ResourceKey.create(Registries.DAMAGE_TYPE, Element74.id("tube"));

    private ModDamage() {}

    public static DamageSource source(Level level, ResourceKey<DamageType> type, Entity direct, Entity owner) {
        return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(type), direct, owner);
    }
}
