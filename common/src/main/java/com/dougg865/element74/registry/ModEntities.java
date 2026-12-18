package com.dougg865.element74.registry;

import com.dougg865.element74.Element74;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import com.dougg865.element74.entity.DroneEntity;
import com.dougg865.element74.entity.ShieldEntity;
import com.dougg865.element74.entity.NailEntity;
import com.dougg865.element74.entity.SawDiscEntity;
import com.dougg865.element74.entity.StickyMineEntity;
import com.dougg865.element74.entity.TokenEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {
    public static final EntityType<SawDiscEntity> SAW_DISC = EntityType.Builder.<SawDiscEntity>of(SawDiscEntity::new, MobCategory.MISC)
            .sized(0.8F, 0.15F).clientTrackingRange(8).updateInterval(10).build(key("saw_disc"));
    public static final EntityType<StickyMineEntity> STICKY_MINE = EntityType.Builder.<StickyMineEntity>of(StickyMineEntity::new, MobCategory.MISC)
            .sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(2).build(key("sticky_mine"));

    public static final EntityType<NailEntity> NAIL = EntityType.Builder.<NailEntity>of(NailEntity::new, MobCategory.MISC)
            .sized(0.2F, 0.2F).clientTrackingRange(6).updateInterval(20).build(key("nail"));
    public static final EntityType<TokenEntity> TOKEN = EntityType.Builder.<TokenEntity>of(TokenEntity::new, MobCategory.MISC)
            .sized(0.4F, 0.4F).clientTrackingRange(6).updateInterval(10).build(key("wolfram_token"));
    public static final EntityType<ShieldEntity> SHIELD = EntityType.Builder.<ShieldEntity>of(ShieldEntity::new, MobCategory.MISC)
            .sized(0.8F, 0.8F).clientTrackingRange(10).updateInterval(1).build(key("shield"));
    public static final EntityType<DroneEntity> DRONE = EntityType.Builder.<DroneEntity>of(DroneEntity::new, MobCategory.MISC)
            .sized(0.6F, 0.4F).clientTrackingRange(8).updateInterval(1).build(key("drone"));

    private ModEntities() {}

    private static ResourceKey<EntityType<?>> key(String name) {
        return ResourceKey.create(Registries.ENTITY_TYPE, Element74.id(name));
    }

    public static void register(Registrar<EntityType<?>> r) {
        r.register("saw_disc", SAW_DISC);
        r.register("sticky_mine", STICKY_MINE);
        r.register("nail", NAIL);
        r.register("wolfram_token", TOKEN);
        r.register("shield", SHIELD);
        r.register("drone", DRONE);
    }
}
