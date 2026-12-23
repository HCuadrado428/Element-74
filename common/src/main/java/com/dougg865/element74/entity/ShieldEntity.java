package com.dougg865.element74.entity;

import java.util.LinkedHashMap;
import com.dougg865.element74.registry.ModSounds;
import com.dougg865.element74.Config;
import com.dougg865.element74.Feats;
import com.dougg865.element74.registry.ModDamage;
import com.dougg865.element74.registry.ModEntities;
import com.dougg865.element74.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Bola de energía: para lo que viene de fuera, deja salir lo de dentro y rueda si le das un puñetazo cargado. */
public class ShieldEntity extends InterpolatedEntity {
    public static final double RADIUS = 4;
    private static final int ROLL_TICKS = 50;
    private static final double ROLL_SPEED = 0.75;
    private static final float PROJECTILE_COST = 4;
    /** Por debajo de esto echa chispas. */
    private static final float WEAK = 0.35F;
    private static final EntityDataAccessor<Float> HEALTH = SynchedEntityData.defineId(ShieldEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> ENDING = SynchedEntityData.defineId(ShieldEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> ROLLING = SynchedEntityData.defineId(ShieldEntity.class, EntityDataSerializers.BOOLEAN);

    private int life;
    private int rollTicks;
    private Vec3 rollDirection = Vec3.ZERO;
    private final Map<UUID, Integer> rolledOver = new HashMap<>();
    /** Lo que ha parado, quieto en el borde. Sale disparado hacia fuera al apagarse. */
    private final Map<Entity, Vec3> held = new LinkedHashMap<>();
    private static final int MAX_HELD = 24;
    private static final double RELEASE_SPEED = 1.6;
    /** Solo en el cliente: destello al recibir un golpe. */
    private float lastHealth = 1;
    private int flash;

    public ShieldEntity(EntityType<? extends ShieldEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(HEALTH, 1F);
        builder.define(ROLLING, false);
        builder.define(ENDING, false);
    }

    @Override
    protected Item asItem() {
        return ModItems.SHIELD_EMITTER;
    }

    public void deploy(Player player, Vec3 at, boolean recoverable) {
        setOwner(player);
        this.recoverable = recoverable;
        setPos(at);
    }

    public Vec3 center() {
        return position().add(0, 1, 0);
    }

    public boolean contains(Vec3 point) {
        return point.distanceToSqr(center()) <= RADIUS * RADIUS;
    }

    /** De 0 a 1. */
    public float health() {
        return entityData.get(HEALTH);
    }

    public boolean isRolling() {
        return entityData.get(ROLLING);
    }

    /** Abierta en el aire: sin suelo justo debajo. */
    public boolean isFloating() {
        return level().noCollision(this, getBoundingBox().move(0, -0.1, 0));
    }

    /** Últimos 3 segundos. */
    public boolean isEnding() {
        return entityData.get(ENDING);
    }

    public float flash(float partialTick) {
        return Math.max(0, flash - partialTick) / 6;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            interpolate();
            if (flash > 0) flash--;
            if (health() <= WEAK) leak();
            if (health() < lastHealth) flash = 6;
            lastHealth = health();
            return;
        }
        if (++life > Config.get().shieldSeconds * 20 || health() <= 0) {
            finish();
            return;
        }
        int left = Config.get().shieldSeconds * 20 - life;
        entityData.set(ENDING, left <= 60);
        if (left <= 60 && left % 20 == 0) playSound(ModSounds.SHIELD_WARN, 1, 1);
        hold();
        stopProjectiles();
        catchDiscs();
        if (isRolling()) roll();
        repelMobs();
    }

    private void leak() {
        Vec3 out = new Vec3(random.nextGaussian(), Math.abs(random.nextGaussian()), random.nextGaussian()).normalize();
        Vec3 at = center().add(out.scale(RADIUS));
        level().addParticle(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, out.x * 0.3, out.y * 0.3, out.z * 0.3);
    }

    private void stopProjectiles() {
        Vec3 center = center();
        for (Entity e : level().getEntities(this, new AABB(center, center).inflate(RADIUS + 6), this::isForeignShot)) {
            Vec3 from = e.position();
            Vec3 motion = e.getDeltaMovement();
            if (motion.lengthSqr() < 0.01 || contains(from)) continue;
            // Punto del recorrido del próximo tick más cercano al centro.
            double t = Math.max(0, Math.min(1, center.subtract(from).dot(motion) / motion.lengthSqr()));
            if (!contains(from.add(motion.scale(t)))) continue;
            Vec3 normal = from.subtract(center).normalize();
            absorb(PROJECTILE_COST, center.add(normal.scale(RADIUS)));
            if (held.size() < MAX_HELD && !held.containsKey(e)) {
                held.put(e, normal.scale(RADIUS + 0.4));
                if (e instanceof OwnedProjectile own) own.heldByShield = true;
                e.setNoGravity(true);
                freeze(e, center.add(normal.scale(RADIUS + 0.4)));
                continue;
            }
            e.setDeltaMovement(motion.subtract(normal.scale(2 * motion.dot(normal))).scale(0.5));
            e.hasImpulse = true;
            e.hurtMarked = true;
        }
    }

    private void hold() {
        Vec3 center = center();
        held.entrySet().removeIf(entry -> !entry.getKey().isAlive());
        held.forEach((e, offset) -> freeze(e, center.add(offset)));
    }

    private static void freeze(Entity e, Vec3 at) {
        e.setPos(at);
        e.setDeltaMovement(Vec3.ZERO);
        e.hasImpulse = true;
        e.hurtMarked = true;
    }

    /** Todo lo parado sale hacia fuera, y ahora es tuyo: le da a quien lo lanzó. */
    private void release() {
        Entity owner = getOwner();
        Vec3 center = center();
        for (Map.Entry<Entity, Vec3> entry : held.entrySet()) {
            Entity e = entry.getKey();
            if (!e.isAlive()) continue;
            Vec3 out = entry.getValue().normalize();
            e.setNoGravity(false);
            e.setPos(center.add(entry.getValue()));
            if (e instanceof OwnedProjectile own) {
                own.heldByShield = false;
                if (owner != null) own.setOwner(owner);
                own.tickCount = 0;
                own.relaunch(out);
            } else {
                if (e instanceof Projectile shot && owner != null) shot.setOwner(owner);
                e.setDeltaMovement(out.scale(RELEASE_SPEED));
                e.hasImpulse = true;
                e.hurtMarked = true;
            }
        }
        if (!held.isEmpty()) playSound(ModSounds.SHIELD_HIT, 1.5F, 0.6F);
        held.clear();
    }

    private boolean isForeignShot(Entity e) {
        if (e instanceof Projectile shot) return !(e instanceof FishingHook) && (shot.getOwner() == null || !isOwnedBy(shot.getOwner().getUUID()));
        return (e instanceof SawDiscEntity || e instanceof NailEntity || e instanceof StickyMineEntity || e instanceof HarpoonEntity harpoon && !harpoon.isCarrying() || e instanceof RocketEntity || e instanceof NapalmGlobEntity) && !((OwnedProjectile) e).isOwnedBy(ownerId());
    }

    /** Tus discos que entran desde fuera se quedan rebotando dentro, si tú no estás en la bola. */
    private void catchDiscs() {
        Entity owner = getOwner();
        if (owner != null && contains(owner.getBoundingBox().getCenter())) return;
        Vec3 center = center();
        for (SawDiscEntity disc : level().getEntitiesOfClass(SawDiscEntity.class, new AABB(center, center).inflate(RADIUS + 1), d -> d.canBeCaged() && d.isOwnedBy(ownerId()))) {
            if (contains(disc.position()) && disc.tickCount > 2) disc.cageIn(this);
        }
    }

    private boolean hasDiscs() {
        Vec3 center = center();
        return !level().getEntitiesOfClass(SawDiscEntity.class, new AABB(center, center).inflate(RADIUS + 1), d -> d.cage() == this).isEmpty();
    }

    /** Punto por el que se saldría de la bola yendo desde dentro en esa dirección. */
    Vec3 exit(Vec3 from, Vec3 direction) {
        Vec3 d = from.subtract(center());
        double b = d.dot(direction);
        double c = d.lengthSqr() - RADIUS * RADIUS;
        return from.add(direction.scale(Math.max(0, -b + Math.sqrt(Math.max(0, b * b - c)))));
    }

    Vec3 keepInside(Vec3 point) {
        if (contains(point)) return point;
        return center().add(point.subtract(center()).normalize().scale(RADIUS - 0.3));
    }

    private void absorb(float amount, Vec3 at) {
        float before = health();
        entityData.set(HEALTH, Math.max(0, before - amount / Config.get().shieldHealth));
        // Avisa una vez de que está a punto de romperse.
        if (before > WEAK && health() <= WEAK) playSound(ModSounds.SHIELD_WARN, 1.5F, 0.7F);
        ((ServerLevel) level()).sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 8, 0.1, 0.1, 0.1, 0.3);
        level().playSound(null, at.x, at.y, at.z, ModSounds.SHIELD_HIT, getSoundSource(), 1, 0.9F + random.nextFloat() * 0.2F);
    }

    private void repelMobs() {
        Vec3 center = center();
        boolean blender = isRolling() && hasDiscs();
        for (LivingEntity mob : level().getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(RADIUS + 1), e -> e.isAlive() && e instanceof Enemy)) {
            Vec3 offset = mob.getBoundingBox().getCenter().subtract(center);
            if (offset.length() > RADIUS + mob.getBbWidth() / 2) continue;
            Vec3 out = new Vec3(offset.x, 0, offset.z);
            out = out.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : out.normalize();
            if (blender) {
                // Con discos dentro no los aparta: se los traga y los lleva consigo.
                mob.setDeltaMovement(rollDirection.scale(ROLL_SPEED).add(out.scale(-0.12)).add(0, 0.05, 0));
                mob.hasImpulse = true;
                continue;
            }
            if (isRolling() && flatten(mob, out)) continue;
            double push = 0.3 + 0.12 * (RADIUS - Math.min(RADIUS, offset.length()));
            mob.setDeltaMovement(out.x * push, Math.max(mob.getDeltaMovement().y, 0.08), out.z * push);
            mob.hasImpulse = true;
        }
    }

    private boolean flatten(LivingEntity mob, Vec3 out) {
        Integer last = rolledOver.get(mob.getUUID());
        if (last != null && tickCount - last < 15) return false;
        rolledOver.put(mob.getUUID(), tickCount);
        mob.hurt(ModDamage.source(level(), ModDamage.SHIELD, this, getOwner()), Config.get().shieldRollDamage);
        Vec3 launch = rollDirection.scale(1.1).add(out.scale(0.4)).add(0, 0.45, 0);
        mob.setDeltaMovement(launch);
        mob.hurtMarked = true;
        playSound(ModSounds.GAUNTLET_HIT, 0.9F, 0.9F);
        if (rolledOver.size() >= 3) Feats.award(getOwner(), Feats.STEAMROLLER);
        return true;
    }

    /** Puñetazo cargado a tu propia bola: estás dentro o la tienes delante. */
    public static boolean tryRoll(ServerPlayer player) {
        Vec3 eye = player.getEyePosition();
        for (ShieldEntity shield : player.level().getEntitiesOfClass(ShieldEntity.class, player.getBoundingBox().inflate(RADIUS + 4),
                s -> s.isOwnedBy(player.getUUID()) && !s.isRolling())) {
            if (!shield.contains(eye) && !shield.contains(eye.add(player.getLookAngle().scale(3.5)))) continue;
            Vec3 look = player.getLookAngle();
            Vec3 flat = new Vec3(look.x, 0, look.z);
            if (flat.lengthSqr() < 1.0E-4) continue;
            shield.rollDirection = flat.normalize();
            shield.entityData.set(ROLLING, true);
            shield.playSound(ModSounds.SHIELD_ROLL, 1.2F, 1);
            return true;
        }
        return false;
    }

    private void roll() {
        double before = getX() * rollDirection.x + getZ() * rollDirection.z;
        setDeltaMovement(rollDirection.scale(ROLL_SPEED).add(0, -0.4, 0));
        move(MoverType.SELF, getDeltaMovement());
        double advanced = getX() * rollDirection.x + getZ() * rollDirection.z - before;
        // Se acaba al chocar contra algo que no puede subir.
        if (++rollTicks > ROLL_TICKS || rollTicks > 1 && advanced < 0.1) finish();
    }

    @Override
    public float maxUpStep() {
        return 1.1F;
    }

    private void finish() {
        release();
        Vec3 c = center();
        ((ServerLevel) level()).sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y, c.z, 60, 2, 2, 2, 0.2);
        playSound(ModSounds.SHIELD_OFF, 1, 1);
        if (getOwner() instanceof Player player && player.isAlive()) {
            if (recoverable) player.getInventory().placeItemBackInInventory(new ItemStack(asItem()));
            if (!player.getAbilities().instabuild) player.getCooldowns().addCooldown(asItem(), Config.get().shieldCooldownSeconds * 20);
            discard();
        } else {
            dropAsItem();
        }
    }

    /** Un jugador solo tiene una bola: colocar otra cierra la anterior. */
    public static void closeOthers(ServerPlayer player) {
        for (ServerLevel level : player.server.getAllLevels()) {
            level.getEntities(ModEntities.SHIELD, s -> s.isAlive() && s.isOwnedBy(player.getUUID())).forEach(ShieldEntity::finish);
        }
    }

    /** ¿Un escudo evita este daño? Cuenta lo que llega de fuera, y las minas de su dueño aunque exploten dentro. */
    public static boolean blocks(LivingEntity victim, DamageSource source, float amount) {
        if (victim.level().isClientSide) return false;
        boolean explosion = source.is(DamageTypeTags.IS_EXPLOSION);
        if (!explosion && !source.is(DamageTypeTags.IS_PROJECTILE) && !(source.getDirectEntity() instanceof OwnedProjectile)) return false;
        Vec3 origin = source.getSourcePosition();
        if (origin == null || source.getDirectEntity() instanceof ShieldEntity) return false;
        Vec3 point = victim.getBoundingBox().getCenter();
        for (ShieldEntity shield : victim.level().getEntitiesOfClass(ShieldEntity.class, victim.getBoundingBox().inflate(RADIUS + 1), s -> s.isAlive() && s.contains(point))) {
            if (!shield.contains(origin)) {
                shield.absorb(amount, shield.center().add(origin.subtract(shield.center()).normalize().scale(RADIUS)));
                return true;
            }
            if (explosion && victim instanceof Player && source.getDirectEntity() instanceof StickyMineEntity mine && shield.isOwnedBy(mine.ownerId())) return true;
        }
        return false;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return new AABB(center(), center()).inflate(RADIUS + 0.5);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 160 * 160;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Life", life);
        tag.putFloat("Health", health());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        life = tag.getInt("Life");
        entityData.set(HEALTH, tag.getFloat("Health"));
    }
}
