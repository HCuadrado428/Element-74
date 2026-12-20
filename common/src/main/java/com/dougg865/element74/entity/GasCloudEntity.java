package com.dougg865.element74.entity;

import net.minecraft.world.phys.HitResult;
import com.dougg865.element74.registry.ModParticles;
import com.dougg865.element74.Config;
import com.dougg865.element74.Feats;
import com.dougg865.element74.combat.Friendly;
import com.dougg865.element74.network.ImpactPayload;
import com.dougg865.element74.registry.ModDamage;
import com.dougg865.element74.registry.ModEffects;
import com.dougg865.element74.registry.ModEntities;
import com.dougg865.element74.registry.ModItems;
import com.dougg865.element74.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Gas más pesado que el aire: cae, llena los huecos y no cruza paredes. Si toca fuego, revienta entera. */
public class GasCloudEntity extends OwnedProjectile {
    private static final EntityDataAccessor<Boolean> BURNING = SynchedEntityData.defineId(GasCloudEntity.class, EntityDataSerializers.BOOLEAN);
    private static final int GROWTH = 9;
    private static final int REFRESH = 8;
    private static final int RANGE = 9;
    private static final int DEPTH = 14;
    /** Bloques por tick que avanza la explosión. */
    private static final double BURN_SPEED = 2.5;
    /** Lo que se sale el fuego de la nube. */
    private static final double REACH = 0.8;
    private static final int PUFFS = 9;

    /** En el cliente, la última nube que ha ardido: su humo se consume con ella. */
    private static Vec3 burntAt = Vec3.ZERO;
    private static long burntTime = Long.MIN_VALUE / 2;

    private Set<BlockPos> cells = Set.of();
    private BlockPos[] order = {};
    private Vec3 spark;
    private double burned;
    private final Set<UUID> blasted = new HashSet<>();
    private int victims;

    public GasCloudEntity(EntityType<? extends GasCloudEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    public static void release(ServerLevel level, Vec3 at, Entity owner) {
        GasCloudEntity cloud = new GasCloudEntity(ModEntities.GAS_CLOUD, level);
        cloud.setOwner(owner);
        cloud.setPos(at);
        level.addFreshEntity(cloud);
        level.playSound(null, at.x, at.y, at.z, ModSounds.GAS_RELEASE, SoundSource.PLAYERS, 1.5F, 1);
    }

    /** Una explosión o una llamarada en ese punto prende las nubes que alcance. */
    public static void igniteNear(ServerLevel level, Vec3 at, double radius) {
        for (GasCloudEntity cloud : level.getEntities(ModEntities.GAS_CLOUD, c -> c.isAlive() && c.position().closerThan(at, RANGE + DEPTH + radius))) {
            for (BlockPos cell : cloud.cells) {
                if (cell.getCenter().closerThan(at, radius + 0.7)) {
                    cloud.ignite(at);
                    break;
                }
            }
        }
    }

    /** Algo ardiendo cruza de un punto a otro. */
    static void igniteAlong(ServerLevel level, Vec3 from, Vec3 to) {
        List<? extends GasCloudEntity> clouds = level.getEntities(ModEntities.GAS_CLOUD, c -> c.isAlive() && !c.isBurning() && c.position().closerThan(from, RANGE + DEPTH + from.distanceTo(to)));
        int steps = Math.max(1, (int) Math.ceil(from.distanceTo(to) * 2));
        for (GasCloudEntity cloud : clouds) {
            for (int i = 0; i <= steps; i++) {
                Vec3 at = from.lerp(to, (double) i / steps);
                if (!cloud.cells.contains(BlockPos.containing(at))) continue;
                cloud.ignite(at);
                break;
            }
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(BURNING, false);
    }

    @Override
    protected Item asItem() {
        return ModItems.HARPOON;
    }

    public Set<BlockPos> cells() {
        return cells;
    }

    public static boolean burntAway(Level level, double x, double y, double z) {
        long ago = level.getGameTime() - burntTime;
        return ago >= 0 && ago < 12 && burntAt.closerThan(new Vec3(x, y, z), (ago + 1) * BURN_SPEED + 1);
    }

    public boolean isBurning() {
        return entityData.get(BURNING);
    }

    private void ignite(Vec3 at) {
        if (isBurning()) return;
        spark = at;
        entityData.set(BURNING, true);
        level().playSound(null, at.x, at.y, at.z, ModSounds.GAS_BLAST, SoundSource.PLAYERS, 4, 0.9F + random.nextFloat() * 0.1F);
    }

    @Override
    public void tick() {
        super.tick();
        if (isBurning()) {
            if (level() instanceof ServerLevel server) {
                burn(server);
            } else {
                burntAt = position();
                burntTime = level().getGameTime();
            }
            return;
        }
        int life = Config.get().gasCloudSeconds * 20;
        if (tickCount % REFRESH == 1 || tickCount * GROWTH < Config.get().gasCloudBlocks + GROWTH) spread();
        if (level().isClientSide) {
            puff();
            return;
        }
        if (tickCount > life) {
            discard();
            return;
        }
        if (tickCount % 2 == 0 && checkFire()) return;
        if (tickCount % 5 == 0) for (LivingEntity target : inside()) poison(target);
    }

    private void spread() {
        BlockPos origin = blockPosition();
        List<ShieldEntity> shields = level().getEntitiesOfClass(ShieldEntity.class, new AABB(origin).inflate(RANGE + ShieldEntity.RADIUS), ShieldEntity::isAlive);
        Vec3 start = origin.getCenter();
        cells = CellFlood.fill(origin, Math.min(Config.get().gasCloudBlocks, tickCount * GROWTH), pos -> {
            if (Math.abs(pos.getX() - origin.getX()) > RANGE || Math.abs(pos.getZ() - origin.getZ()) > RANGE || Math.abs(pos.getY() - origin.getY()) > DEPTH || !level().isLoaded(pos)) return false;
            BlockState state = level().getBlockState(pos);
            if (!state.getFluidState().isEmpty() || !state.getCollisionShape(level(), pos).isEmpty()) return false;
            // Ni entra ni sale de una bola de energía.
            for (ShieldEntity shield : shields) if (shield.contains(pos.getCenter()) != shield.contains(start)) return false;
            return true;
        }, pos -> {
            double flat = Math.sqrt(Mth.square(pos.getX() - origin.getX()) + Mth.square(pos.getZ() - origin.getZ()));
            int up = pos.getY() - origin.getY();
            return up > 0 ? flat + up * 1.7 : flat * 0.9 + up * 1.4;
        });
        order = cells.toArray(BlockPos[]::new);
    }

    private void puff() {
        if (order.length == 0) return;
        for (int i = 0; i < PUFFS; i++) {
            BlockPos cell = order[random.nextInt(order.length)];
            level().addParticle(ModParticles.GAS, true, cell.getX() + random.nextDouble(), cell.getY() + 0.2 + random.nextDouble() * 0.7, cell.getZ() + random.nextDouble(), 0, 0, 0);
        }
    }

    private List<LivingEntity> inside() {
        return within(0).stream().filter(this::touches).toList();
    }

    private List<LivingEntity> within(double margin) {
        if (order.length == 0) return List.of();
        AABB box = new AABB(order[0]);
        for (BlockPos cell : order) box = box.minmax(new AABB(cell));
        return level().getEntitiesOfClass(LivingEntity.class, box.inflate(margin), e -> e.isAlive() && !e.isSpectator());
    }

    private boolean touches(Entity e) {
        return cells.contains(e.blockPosition()) || cells.contains(BlockPos.containing(e.getX(), e.getEyeY(), e.getZ()));
    }

    private void poison(LivingEntity target) {
        if (target instanceof Player player && player.getAbilities().invulnerable || Friendly.isPetOf(ownerId(), target)) return;
        target.addEffect(new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ModEffects.GASSED), 30));
        if (target instanceof Player && !isOwnedBy(target.getUUID())) target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0, false, false));
    }

    private boolean checkFire() {
        for (BlockPos cell : order) {
            BlockState state = level().getBlockState(cell);
            if (state.is(BlockTags.FIRE) || nextToHeat(cell)) {
                ignite(cell.getCenter());
                return true;
            }
        }
        for (LivingEntity target : inside()) {
            if (target.isOnFire()) {
                ignite(target.getBoundingBox().getCenter());
                return true;
            }
        }
        return false;
    }

    private boolean nextToHeat(BlockPos cell) {
        for (Direction side : Direction.values()) {
            BlockState state = level().getBlockState(cell.relative(side));
            if (state.getFluidState().is(FluidTags.LAVA) || CampfireBlock.isLitCampfire(state)) return true;
        }
        return false;
    }

    /** El fuego corre por la nube desde la chispa. No rompe bloques. */
    private void burn(ServerLevel server) {
        double from = burned;
        burned += BURN_SPEED;
        int shown = 0;
        boolean left = false;
        Set<BlockPos> now = new HashSet<>();
        for (BlockPos cell : order) {
            double distance = cell.getCenter().distanceTo(spark);
            if (distance >= burned) left = true;
            if (distance < from && from > 0 || distance >= burned) continue;
            now.add(cell);
            Vec3 at = cell.getCenter();
            server.sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 5, 0.4, 0.4, 0.4, 0.09);
            if (shown % 22 == 0) server.sendParticles(ParticleTypes.EXPLOSION_EMITTER, at.x, at.y, at.z, 1, 0, 0, 0, 0);
            if (shown % 4 == 0) server.sendParticles(ParticleTypes.LAVA, at.x, at.y, at.z, 2, 0.4, 0.3, 0.4, 0);
            if (shown % 3 == 0) server.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y, at.z, 1, 0.3, 0.3, 0.3, 0);
            if (shown++ % 12 == 0) server.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y, at.z, 6, 0.6, 0.4, 0.6, 0.04);
        }
        for (LivingEntity target : within(REACH)) {
            if (!blasted.contains(target.getUUID()) && reached(target)) {
                blasted.add(target.getUUID());
                blast(server, target);
            }
        }
        for (GasCloudEntity other : server.getEntities(ModEntities.GAS_CLOUD, c -> c != this && c.isAlive() && !c.isBurning())) {
            for (BlockPos cell : now) {
                if (other.cells.contains(cell)) {
                    other.ignite(cell.getCenter());
                    break;
                }
            }
        }
        if (left) return;
        if (victims >= 3) Feats.award(getOwner(), Feats.GAS_LEAK);
        discard();
    }

    /** Alcanza a quien esté dentro de lo que ya ha ardido o pegado a ello, si no hay una pared en medio. */
    private boolean reached(LivingEntity target) {
        AABB near = target.getBoundingBox().inflate(REACH);
        Vec3 center = target.getBoundingBox().getCenter();
        for (BlockPos cell : order) {
            Vec3 at = cell.getCenter();
            if (at.distanceTo(spark) < burned && near.intersects(new AABB(cell)) && (touches(target) || clip(at, center).getType() == HitResult.Type.MISS)) return true;
        }
        return false;
    }

    private void blast(ServerLevel server, LivingEntity target) {
        if (Friendly.isPetOf(ownerId(), target)) return;
        boolean self = isOwnedBy(target.getUUID());
        Vec3 away = target.getBoundingBox().getCenter().subtract(spark);
        away = new Vec3(away.x, 0, away.z);
        if (away.lengthSqr() > 0.01) away = away.normalize().scale(0.6);
        target.hurt(ModDamage.source(server, ModDamage.GAS_BLAST, this, getOwner()), Config.get().gasBlastDamage * (self ? Config.get().gasBlastSelfFactor : 1));
        target.push(away.x, 0.45, away.z);
        target.hurtMarked = true;
        target.igniteForSeconds(3);
        if (!self) victims++;
        if (target instanceof ServerPlayer player) ImpactPayload.send(player, 0.8F);
    }
}
