package com.dougg865.element74.registry;

import com.dougg865.element74.entity.SawDiscEntity;
import com.dougg865.element74.entity.StickyMineEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {
    public static final EntityType<SawDiscEntity> SAW_DISC = EntityType.Builder.<SawDiscEntity>of(SawDiscEntity::new, MobCategory.MISC)
            .sized(0.8F, 0.15F).clientTrackingRange(8).updateInterval(10).build("saw_disc");
    public static final EntityType<StickyMineEntity> STICKY_MINE = EntityType.Builder.<StickyMineEntity>of(StickyMineEntity::new, MobCategory.MISC)
            .sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(2).build("sticky_mine");

    private ModEntities() {}

    public static void register(Registrar<EntityType<?>> r) {
        r.register("saw_disc", SAW_DISC);
        r.register("sticky_mine", STICKY_MINE);
    }
}
