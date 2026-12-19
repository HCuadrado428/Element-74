package com.dougg865.element74.registry;

import com.dougg865.element74.entity.TubeEntity;
import com.dougg865.element74.entity.FoamBlobEntity;
import com.dougg865.element74.entity.GasCloudEntity;
import com.dougg865.element74.entity.NapalmGlobEntity;
import com.dougg865.element74.entity.RocketEntity;
import com.dougg865.element74.entity.HarpoonEntity;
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
            .sized(0.8F, 0.15F).clientTrackingRange(8).updateInterval(10).build("saw_disc");
    public static final EntityType<StickyMineEntity> STICKY_MINE = EntityType.Builder.<StickyMineEntity>of(StickyMineEntity::new, MobCategory.MISC)
            .sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(2).build("sticky_mine");

    public static final EntityType<NailEntity> NAIL = EntityType.Builder.<NailEntity>of(NailEntity::new, MobCategory.MISC)
            .sized(0.2F, 0.2F).clientTrackingRange(6).updateInterval(20).build("nail");
    public static final EntityType<TokenEntity> TOKEN = EntityType.Builder.<TokenEntity>of(TokenEntity::new, MobCategory.MISC)
            .sized(0.4F, 0.4F).clientTrackingRange(6).updateInterval(10).build("wolfram_token");
    public static final EntityType<ShieldEntity> SHIELD = EntityType.Builder.<ShieldEntity>of(ShieldEntity::new, MobCategory.MISC)
            .sized(0.8F, 0.8F).clientTrackingRange(10).updateInterval(1).build("shield");
    public static final EntityType<DroneEntity> DRONE = EntityType.Builder.<DroneEntity>of(DroneEntity::new, MobCategory.MISC)
            .sized(0.6F, 0.4F).clientTrackingRange(8).updateInterval(1).build("drone");
    public static final EntityType<HarpoonEntity> HARPOON = EntityType.Builder.<HarpoonEntity>of(HarpoonEntity::new, MobCategory.MISC)
            .sized(0.4F, 0.4F).clientTrackingRange(8).updateInterval(2).build("harpoon");
    public static final EntityType<RocketEntity> ROCKET = EntityType.Builder.<RocketEntity>of(RocketEntity::new, MobCategory.MISC)
            .sized(0.4F, 0.4F).clientTrackingRange(8).updateInterval(20).noSave().build("rocket");
    public static final EntityType<NapalmGlobEntity> NAPALM_GLOB = EntityType.Builder.<NapalmGlobEntity>of(NapalmGlobEntity::new, MobCategory.MISC)
            .sized(0.25F, 0.25F).clientTrackingRange(8).updateInterval(20).noSave().build("napalm_glob");
    public static final EntityType<GasCloudEntity> GAS_CLOUD = EntityType.Builder.<GasCloudEntity>of(GasCloudEntity::new, MobCategory.MISC)
            .sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(20).noSave().build("gas_cloud");
    public static final EntityType<FoamBlobEntity> FOAM_BLOB = EntityType.Builder.<FoamBlobEntity>of(FoamBlobEntity::new, MobCategory.MISC)
            .sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(20).noSave().build("foam_blob");
    public static final EntityType<TubeEntity> TUBE = EntityType.Builder.<TubeEntity>of(TubeEntity::new, MobCategory.MISC)
            .sized(0.4F, 0.4F).clientTrackingRange(8).updateInterval(20).build("empty_tube");

    private ModEntities() {}

    public static void register(Registrar<EntityType<?>> r) {
        r.register("saw_disc", SAW_DISC);
        r.register("sticky_mine", STICKY_MINE);
        r.register("nail", NAIL);
        r.register("wolfram_token", TOKEN);
        r.register("shield", SHIELD);
        r.register("drone", DRONE);
        r.register("harpoon", HARPOON);
        r.register("rocket", ROCKET);
        r.register("napalm_glob", NAPALM_GLOB);
        r.register("gas_cloud", GAS_CLOUD);
        r.register("foam_blob", FOAM_BLOB);
        r.register("empty_tube", TUBE);
    }
}
