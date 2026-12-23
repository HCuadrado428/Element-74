package com.dougg865.element74.entity;

import java.util.List;
import java.util.Comparator;
import java.util.ArrayList;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.sounds.SoundEvents;
import com.dougg865.element74.registry.ModSounds;
import com.dougg865.element74.registry.ModEnchantments;
import com.dougg865.element74.combat.Friendly;
import net.minecraft.server.level.ServerLevel;
import com.dougg865.element74.Feats;
import com.dougg865.element74.Config;
import com.dougg865.element74.combat.Ricochet;
import com.dougg865.element74.registry.ModDamage;
import com.dougg865.element74.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Disco de sierra: vuela recto, atraviesa, rebota, se clava y orbita las minas de su dueño. */
public class SawDiscEntity extends OwnedProjectile {
    public static final double SPEED = 1.4;
    public static final double ATTRACT_RANGE = 10;
    public static final double ORBIT_RADIUS = 3;
    public static final int ORBIT_TICKS = 400;
    private static final int FLY_TICKS = 200;
    /** Sin chocar con nada en este tiempo, empieza a caer y se clava en el suelo. */
    private static final int MISS_TICKS = 25;
    private static final double FALL = 0.07;
    /** Luego se suelta y cae al suelo, para que no se pierda en un techo. */
    private static final int STUCK_TICKS = 600;
    private static final int HIT_COOLDOWN = 10;
    private static final int OWNER_GRACE = 10;
    /** Congelado un instante tras el puñetazo. Sale hacia donde mires al acabar. */
    private static final int HELD_TICKS = 3;
    private static final int CLASH_COOLDOWN = 20;
    private static final int FLING_BOUNCES = 2;
    private static final double ORBIT_SPEED = 0.42;
    /** La órbita se cierra y se abre: no queda un hueco seguro en medio. */
    private static final double PULSE_SPEED = 0.07;
    private static final double PULSE = 0.3;
    private static final int MAGNET_CHECK = 10;
    /** Dos campos se tocan si las minas están a menos del doble de su alcance. */
    private static final double GROUP_RANGE = ATTRACT_RANGE * 2;
    /** Distancia del centro del disco a la pared cuando la roza. */
    private static final double SCRAPE_MARGIN = 0.45;

    private static final byte FLYING = 0, STUCK = 1, ORBITING = 2, HELD = 3;
    private static final EntityDataAccessor<Byte> MODE = SynchedEntityData.defineId(SawDiscEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> HOT = SynchedEntityData.defineId(SawDiscEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> CAGE = SynchedEntityData.defineId(SawDiscEntity.class, EntityDataSerializers.INT);
    /** Hueco que le toca en la órbita, en radianes. */
    private static final EntityDataAccessor<Float> SLOT = SynchedEntityData.defineId(SawDiscEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> BIG = SynchedEntityData.defineId(SawDiscEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> MINE = SynchedEntityData.defineId(SawDiscEntity.class, EntityDataSerializers.INT);

    /** BFS: daño respecto a un disco normal. */
    private static final float BIG_DAMAGE = 1.67F;
    private int maxBounces = Config.get().discBounces;
    private int bouncesLeft = maxBounces;
    private int modeTicks;
    private int ticksSinceBounce;
    private int safeForOwnerUntil = OWNER_GRACE;
    private int nextClash = OWNER_GRACE;
    private double phase = Double.NaN;
    private BlockPos stuckIn;
    private final Map<UUID, Integer> lastHit = new HashMap<>();

    public SawDiscEntity(EntityType<? extends SawDiscEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(MODE, FLYING);
        builder.define(MINE, -1);
        builder.define(HOT, false);
        builder.define(CAGE, -1);
        builder.define(BIG, false);
        builder.define(SLOT, 0F);
    }

    @Override
    protected Item asItem() {
        return ModItems.SAW_BLADE;
    }

    public void shootFrom(Player player, boolean recoverable) {
        setOwner(player);
        this.recoverable = recoverable;
        setPos(player.getX(), player.getEyeY() - 0.3, player.getZ());
        launch(player.getLookAngle());
        Ricochet.aimAtCoin(this, player);
    }

    /** Encantamientos del lanzasierras. Antes de dispararlo. */
    public void applyEnchantments(ItemStack launcher) {
        boolean big = ModEnchantments.has(level(), ModEnchantments.BFS, launcher);
        entityData.set(BIG, big);
        int base = Config.get().discBounces;
        maxBounces = big ? Math.max(1, base - 2) : base + 2 * ModEnchantments.level(level(), ModEnchantments.REBOUND, launcher);
        bouncesLeft = maxBounces;
    }

    /** Disco de la BFS: más grande, más daño, menos rebotes. */
    public boolean isBig() {
        return entityData.get(BIG);
    }

    /** Pegada a alguien, la mina los lleva tan cerca que lo cortan en cada vuelta. */
    private double orbitRadius(StickyMineEntity mine) {
        LivingEntity host = mine.host();
        if (host != null) return host.getBbWidth() / 2 + (isBig() ? 0.8 : 0.3);
        return baseRadius(isBig()) * open(level().getGameTime());
    }

    private static double baseRadius(boolean big) {
        return big ? ORBIT_RADIUS + 0.7 : ORBIT_RADIUS;
    }

    /** El campo de la mina se abre y se cierra despacio. */
    private static double open(long time) {
        return 1 - PULSE * (0.5 + 0.5 * Math.sin(time * PULSE_SPEED));
    }

    /** Dónde va una sierra que recorre varias minas en este momento. */
    public static Vec3 tourTarget(List<StickyMineEntity> group, long time, double share, boolean big) {
        double base = baseRadius(big);
        return MineTour.at(group, base * open(time), base, time * ORBIT_SPEED * base, share);
    }

    private double scrapeMargin() {
        return isBig() ? 1 : SCRAPE_MARGIN;
    }

    public void launch(Vec3 direction) {
        setDeltaMovement(direction.normalize().scale((isHot() ? SPEED * 2 : SPEED) * (isBig() ? 0.85 : 1)));
        hasImpulse = true;
    }

    public boolean isStuck() {
        return entityData.get(MODE) == STUCK;
    }

    public boolean isOrbiting() {
        return entityData.get(MODE) == ORBITING;
    }

    /** Al rojo: devuelto de un puñetazo o pasado por el fuego. Más rápido, más daño, quema e ignora las minas. */
    public boolean isHot() {
        return entityData.get(HOT);
    }

    public boolean canBeParriedBy(Player player) {
        // Las de otro, solo al vuelo: las que giran en su mina o rebotan en su bola son suyas.
        if (!isOwnedBy(player.getUUID())) return canBeCaged();
        return !isStuck() && entityData.get(MODE) != HELD && tickCount >= 4;
    }

    public void parry(Player player) {
        setOwner(player);
        seek(null);
        entityData.set(HOT, true);
        entityData.set(MINE, -1);
        setMode(HELD);
        bouncesLeft = maxBounces;
        safeForOwnerUntil = tickCount + OWNER_GRACE;
        lastHit.clear();
        setDeltaMovement(Vec3.ZERO);
        hold(player);
    }

    private void hold(Entity owner) {
        Vec3 front = owner.getEyePosition().add(owner.getLookAngle().scale(1.2));
        setPos(isClear(owner.getEyePosition(), front) ? front : owner.getEyePosition());
        hasImpulse = true;
    }

    private void tickHeld() {
        if (level().isClientSide) return;
        Entity owner = getOwner();
        if (owner == null) {
            dropAsItem();
            return;
        }
        hold(owner);
        if (modeTicks < HELD_TICKS) return;
        safeForOwnerUntil = tickCount + OWNER_GRACE;
        setMode(FLYING);
        launch(owner.getLookAngle());
    }

    /** Dos discos tuyos que se cruzan: chispazo y cada uno a por un enemigo. */
    private boolean clash(Vec3 from, Vec3 to) {
        if (tickCount < nextClash) return false;
        for (SawDiscEntity other : level().getEntitiesOfClass(SawDiscEntity.class, new AABB(from, to).inflate(0.8),
                d -> d != this && d.entityData.get(MODE) == FLYING && d.tickCount >= d.nextClash && ownerId() != null && d.isOwnedBy(ownerId()))) {
            if (other.getDeltaMovement().normalize().dot(getDeltaMovement().normalize()) > 0.5) continue;
            Vec3 point = other.position();
            if (!isClear(from, point)) continue;
            setPos(point);
            scatter();
            other.scatter();
            ((ServerLevel) level()).sendParticles(ParticleTypes.ELECTRIC_SPARK, point.x, point.y, point.z, 25, 0.1, 0.1, 0.1, 0.8);
            playSound(ModSounds.SAW_CLASH, 1.2F, 1);
            Feats.award(getOwner(), Feats.CLASH);
            return true;
        }
        return false;
    }

    private void scatter() {
        nextClash = tickCount + CLASH_COOLDOWN;
        modeTicks = 0;
        LivingEntity target = Ricochet.nearestEnemy(this, position());
        if (target != null) launch(target.getBoundingBox().getCenter().subtract(position()));
        else launch(new Vec3(random.nextGaussian(), random.nextDouble() * 0.3, random.nextGaussian()).add(0.01, 0, 0));
    }

    public void setBouncesLeft(int bounces) {
        bouncesLeft = bounces;
    }

    public int bouncesLeft() {
        return bouncesLeft;
    }

    /** Mina que orbita, o null. */
    public StickyMineEntity orbitedMine() {
        return isOrbiting() && level().getEntity(entityData.get(MINE)) instanceof StickyMineEntity mine && mine.isAlive() ? mine : null;
    }

    /** Escudo en el que está atrapado, o null. */
    public ShieldEntity cage() {
        int id = entityData.get(CAGE);
        return id >= 0 && level().getEntity(id) instanceof ShieldEntity shield && shield.isAlive() ? shield : null;
    }

    public boolean canBeCaged() {
        return entityData.get(MODE) == FLYING && entityData.get(CAGE) < 0;
    }

    public void cageIn(ShieldEntity shield) {
        entityData.set(CAGE, shield.getId());
    }

    private void setMode(byte mode) {
        entityData.set(MODE, mode);
        phase = Double.NaN;
        if (mode != FLYING) entityData.set(CAGE, -1);
        modeTicks = 0;
        ticksSinceBounce = 0;
    }

    @Override
    protected void relaunch(Vec3 direction) {
        setMode(FLYING);
        entityData.set(MINE, -1);
        launch(direction);
    }

    @Override
    public void tick() {
        super.tick();
        if (heldByShield) return;
        modeTicks++;
        switch (entityData.get(MODE)) {
            case STUCK -> tickStuck();
            case ORBITING -> tickOrbit();
            case HELD -> tickHeld();
            default -> tickFlight();
        }
    }

    private void tickFlight() {
        if (!level().isClientSide) {
            if (modeTicks > FLY_TICKS || getDeltaMovement().lengthSqr() < 1.0E-4) {
                dropAsItem();
                return;
            }
            if (entityData.get(CAGE) >= 0) {
                if (cage() == null) {
                    // Se ha acabado la bola: cae donde esté.
                    entityData.set(CAGE, -1);
                    ticksSinceBounce = MISS_TICKS;
                } else {
                    modeTicks = 0;
                    ticksSinceBounce = 0;
                }
            }
            if (isFalling(++ticksSinceBounce)) {
                setDeltaMovement(getDeltaMovement().scale(0.97).add(0, -FALL, 0));
                hasImpulse = true;
            }
            StickyMineEntity mine = isHot() || entityData.get(CAGE) >= 0 ? null : findMine();
            if (mine != null) {
                orbit(mine);
                return;
            }
        }
        if (!level().isClientSide) steer();
        ShieldEntity cage = cage();
        // La bola puede estar rodando: si lo ha dejado fuera, lo arrastra con ella.
        Vec3 pos = cage == null ? position() : cage.keepInside(position());
        double remaining = getDeltaMovement().length();
        if (level() instanceof ServerLevel server) touchFire(server, pos, pos.add(getDeltaMovement()));
        // Varios tramos por tick: en una esquina rebota en las dos caras sin atravesarla.
        for (int i = 0; i < 4 && remaining > 1.0E-3; i++) {
            Vec3 direction = getDeltaMovement().normalize();
            Vec3 to = pos.add(direction.scale(remaining));
            BlockHitResult hit = clip(pos, to);
            boolean blocked = hit.getType() != HitResult.Type.MISS;
            Vec3 end = blocked ? hit.getLocation() : to;
            boolean caged = cage != null && !cage.contains(end);
            if (caged) end = cage.exit(pos, direction);
            if (!level().isClientSide && (Ricochet.redirect(this, pos, end) || clash(pos, end))) return;
            if (!level().isClientSide) hitAlong(pos, end, Config.get().discDamage * (!isHot() ? 1 : isBig() ? 1.5F : 2));
            if (isRemoved()) return;
            remaining -= pos.distanceTo(end);
            pos = end;
            if (caged) {
                Vec3 inward = cage.center().subtract(pos).normalize();
                Vec3 v = getDeltaMovement();
                // Un pequeño desvío para que no repita siempre el mismo camino.
                Vec3 bounced = v.subtract(inward.scale(2 * v.dot(inward))).add(random.nextGaussian() * 0.15, random.nextGaussian() * 0.04, random.nextGaussian() * 0.15);
                setDeltaMovement(bounced.normalize().scale(v.length()));
                pos = pos.add(inward.scale(0.1));
                hasImpulse = true;
                if (!level().isClientSide) playSound(ModSounds.SHIELD_HIT, 0.5F, 1.2F);
                continue;
            }
            if (!blocked) break;

            // Un paso atrás además de separarse de la cara: en una arista exacta el siguiente tramo empezaría dentro del bloque vecino.
            pos = pos.subtract(direction.scale(0.02)).add(Vec3.atLowerCornerOf(hit.getDirection().getNormal()).scale(0.05));
            if (cage == null && (bouncesLeft <= 0 || isFalling(ticksSinceBounce) && hit.getDirection() == Direction.UP)) {
                setPos(pos);
                if (!level().isClientSide) stick(hit);
                return;
            }
            if (cage == null) bouncesLeft--;
            ticksSinceBounce = 0;
            setDeltaMovement(reflect(getDeltaMovement(), hit.getDirection()));
            hasImpulse = true;
            if (!level().isClientSide) playSound(ModSounds.SAW_BOUNCE, 1, 0.9F + random.nextFloat() * 0.2F);
        }
        setPos(pos);
        if (level().isClientSide && isHot()) level().addParticle(ParticleTypes.FLAME, getX(), getY() + 0.1, getZ(), 0, 0, 0);
    }

    /** Cruzar fuego o lava la pone al rojo. Ya al rojo, prende el gas por el que pase. */
    private void touchFire(ServerLevel server, Vec3 from, Vec3 to) {
        if (!isHot() && crossesFire(server, from, to)) {
            entityData.set(HOT, true);
            launch(getDeltaMovement());
            server.sendParticles(ParticleTypes.FLAME, from.x, from.y, from.z, 12, 0.2, 0.1, 0.2, 0.05);
            server.playSound(null, from.x, from.y, from.z, SoundEvents.FIRECHARGE_USE, getSoundSource(), 0.8F, 1.2F);
        }
        if (isHot()) GasCloudEntity.igniteAlong(server, from, to);
    }

    private static boolean crossesFire(ServerLevel server, Vec3 from, Vec3 to) {
        int steps = Math.max(1, (int) Math.ceil(from.distanceTo(to) * 2));
        for (int i = 0; i <= steps; i++) {
            BlockState state = server.getBlockState(BlockPos.containing(from.lerp(to, (double) i / steps)));
            if (state.is(BlockTags.FIRE) || state.getFluidState().is(FluidTags.LAVA)) return true;
        }
        return false;
    }

    private static boolean isFalling(int ticks) {
        return ticks > MISS_TICKS;
    }

    public static Vec3 reflect(Vec3 v, Direction face) {
        return switch (face.getAxis()) {
            case X -> new Vec3(-v.x, v.y, v.z);
            case Y -> new Vec3(v.x, -v.y, v.z);
            case Z -> new Vec3(v.x, v.y, -v.z);
        };
    }

    private void stick(BlockHitResult hit) {
        stuckIn = hit.getBlockPos();
        setDeltaMovement(Vec3.ZERO);
        setMode(STUCK);
        playSound(ModSounds.SAW_STICK, 0.8F, 1);
    }

    private void tickStuck() {
        if (level().isClientSide) return;
        boolean gone = stuckIn == null || level().getBlockState(stuckIn).getCollisionShape(level(), stuckIn).isEmpty();
        StickyMineEntity mine = !gone && modeTicks % MAGNET_CHECK == 0 ? findMine() : null;
        if (mine != null) {
            // El imán también arranca los que estaban clavados.
            stuckIn = null;
            orbit(mine);
            playSound(ModSounds.SAW_BOUNCE, 0.8F, 1.3F);
            return;
        }
        if (gone || modeTicks > STUCK_TICKS) dropAsItem();
        else pickUpNearby();
    }

    private void orbit(StickyMineEntity mine) {
        lastHit.clear();
        seek(null);
        entityData.set(MINE, mine.getId());
        setMode(ORBITING);
        tickOrbit();
    }

    private StickyMineEntity findMine() {
        StickyMineEntity best = null;
        for (StickyMineEntity mine : level().getEntitiesOfClass(StickyMineEntity.class, getBoundingBox().inflate(ATTRACT_RANGE),
                m -> m.isAttached() && !m.isHidden() && ownerId() != null && m.isOwnedBy(ownerId()) && m.distanceToSqr(this) <= ATTRACT_RANGE * ATTRACT_RANGE
                        && isClear(position(), orbitCenter(m)))) {
            if (best == null || mine.distanceToSqr(this) < best.distanceToSqr(this)) best = mine;
        }
        return best;
    }

    private void tickOrbit() {
        StickyMineEntity mine = orbitedMine();
        if (mine == null || modeTicks > ORBIT_TICKS) {
            if (!level().isClientSide) dropAsItem();
            return;
        }
        if (!level().isClientSide) takeSlot(mine);
        // Gira en el plano de la cara donde está pegada la mina, para no meterse en la pared.
        Vec3 normal = Vec3.atLowerCornerOf(mine.face().getNormal());
        Vec3 u = mine.face().getAxis() == Direction.Axis.Y ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 w = normal.cross(u);
        // Se acerca poco a poco a su hueco, para que al llegar otro disco se recoloquen sin saltos.
        double slot = entityData.get(SLOT);
        phase = Double.isNaN(phase) ? slot : phase + Math.IEEEremainder(slot - phase, 2 * Math.PI) * 0.12;
        double angle = level().getGameTime() * ORBIT_SPEED + phase;
        Vec3 spoke = u.scale(Math.cos(angle)).add(w.scale(Math.sin(angle)));
        Vec3 center = orbitCenter(mine);
        double radius = orbitRadius(mine);
        Vec3 target = center.add(spoke.scale(radius));
        List<StickyMineEntity> group = group(mine);
        boolean touring = group.size() > 1;
        if (touring) target = tourTarget(group, level().getGameTime(), phase / (2 * Math.PI), isBig());
        // Si hay un bloque en medio, la órbita se aplasta y el disco recorre la pared.
        BlockHitResult wall = clip(center, center.add(spoke.scale(radius + scrapeMargin())));
        boolean scraping = !touring && wall.getType() != HitResult.Type.MISS;
        if (scraping) target = center.add(spoke.scale(Math.max(0, center.distanceTo(wall.getLocation()) - scrapeMargin())));

        Vec3 from = position();
        Vec3 next = from.lerp(target, Math.min(1, 0.25 + modeTicks * 0.05));
        boolean clear = isClear(from, next);
        // Al rodear una columna el atajo en línea recta la cruzaría: salta al punto siguiente, que sí está libre.
        if (!clear) next = target;
        setDeltaMovement(next.subtract(from));
        setPos(next);

        if (level() instanceof ServerLevel server) touchFire(server, from, next);
        if (scraping) scrape(wall);
        if (!level().isClientSide) {
            hitAlong(clear ? from : next, next, Config.get().discOrbitDamage, isBig() ? 1.4 : 0.9);
            if (modeTicks == 20 && mine.host() != null && level().getEntitiesOfClass(SawDiscEntity.class, mine.getBoundingBox().inflate(4), d -> d.orbitedMine() == mine).size() >= 3) {
                Feats.award(getOwner(), Feats.BLENDER);
            }
        }
    }

    /** Cuántas minas recorre ahora mismo: 1 si solo gira alrededor de una. */
    public int tourSize() {
        StickyMineEntity mine = orbitedMine();
        return mine == null ? 0 : group(mine).size();
    }

    /** Minas tuyas pegadas hacia el mismo lado y cuyos campos se tocan: las sierras las recorren todas en una sola vuelta. */
    private List<StickyMineEntity> group(StickyMineEntity mine) {
        List<StickyMineEntity> group = new ArrayList<>();
        group.add(mine);
        if (mine.host() != null || ownerId() == null) return group;
        for (int i = 0; i < group.size() && group.size() < MineTour.MAX; i++) {
            StickyMineEntity from = group.get(i);
            for (StickyMineEntity other : level().getEntitiesOfClass(StickyMineEntity.class, from.getBoundingBox().inflate(GROUP_RANGE),
                    m -> m.isAttached() && !m.isHidden() && m.host() == null && m.face() == mine.face() && m.isOwnedBy(ownerId()) && m.distanceToSqr(from) <= GROUP_RANGE * GROUP_RANGE)) {
                if (!group.contains(other)) group.add(other);
            }
        }
        // Siempre en el mismo orden, para que todas las sierras calculen la misma ruta.
        group.sort(Comparator.comparingInt(Entity::getId));
        return group;
    }

    /** Reparto a partes iguales: tres discos, uno cada 120 grados. */
    private void takeSlot(StickyMineEntity mine) {
        int before = 0;
        int total = 0;
        List<StickyMineEntity> group = group(mine);
        for (SawDiscEntity disc : level().getEntitiesOfClass(SawDiscEntity.class, mine.getBoundingBox().inflate(GROUP_RANGE * 2), d -> group.contains(d.orbitedMine()))) {
            total++;
            if (disc.getId() < getId()) before++;
        }
        float slot = (float) (2 * Math.PI * before / Math.max(1, total));
        if (Math.abs(slot - entityData.get(SLOT)) > 1.0E-3) entityData.set(SLOT, slot);
    }

    private void scrape(BlockHitResult wall) {
        if (level().isClientSide) {
            Vec3 at = wall.getLocation();
            Vec3 away = Vec3.atLowerCornerOf(wall.getDirection().getNormal()).scale(0.15);
            for (int i = 0; i < 3; i++) {
                level().addParticle(ParticleTypes.ELECTRIC_SPARK, at.x + away.x, at.y + away.y + getBbHeight() / 2, at.z + away.z,
                        away.x * 4 + random.nextGaussian() * 0.6, random.nextDouble() * 0.8, away.z * 4 + random.nextGaussian() * 0.6);
            }
        } else if (modeTicks % 12 == 0) {
            playSound(ModSounds.SAW_GRIND, 0.35F, 1.3F);
        }
    }

    private static Vec3 orbitCenter(StickyMineEntity mine) {
        LivingEntity host = mine.host();
        if (host != null) return host.getBoundingBox().getCenter();
        return mine.center().add(Vec3.atLowerCornerOf(mine.face().getNormal()).scale(0.35));
    }

    /** La mina explota: el disco sale hacia fuera con dos rebotes. */
    public void fling(Vec3 center) {
        Vec3 out = position().subtract(center);
        entityData.set(MINE, -1);
        setMode(FLYING);
        bouncesLeft = FLING_BOUNCES;
        launch(out.lengthSqr() < 1.0E-4 ? new Vec3(0, 1, 0) : out);
    }

    private void hitAlong(Vec3 from, Vec3 to, float damage) {
        hitAlong(from, to, damage, isBig() ? 0.95 : 0.35);
    }

    /** Girando corta a lo ancho: así la órbita barre una franja y no una línea. */
    private void hitAlong(Vec3 from, Vec3 to, float damage, double reach) {
        Entity owner = getOwner();
        AABB area = new AABB(from, to).inflate(1 + reach);
        if (isBig()) damage *= BIG_DAMAGE;
        for (LivingEntity target : level().getEntitiesOfClass(LivingEntity.class, area, e -> e.isAlive() && !e.isSpectator() && !Friendly.isPetOf(ownerId(), e))) {
            boolean self = isOwnedBy(target.getUUID());
            if (self && tickCount < safeForOwnerUntil) continue;
            AABB box = target.getBoundingBox().inflate(reach, 0.1, reach);
            Vec3 contact = box.contains(from) ? from : box.clip(from, to).orElse(null);
            if (contact == null || !isClear(contact, target.getBoundingBox().getCenter())) continue;
            Integer last = lastHit.get(target.getUUID());
            if (last != null && tickCount - last < HIT_COOLDOWN) continue;
            float amount = self ? damage * Config.get().discSelfDamageFactor : damage * power;
            if (amount <= 0) continue;
            lastHit.put(target.getUUID(), tickCount);
            if (target == seeking()) seek(null);
            if (target.hurt(ModDamage.source(level(), ModDamage.SAW, this, owner), amount)) {
                playSound(ModSounds.SAW_CUT, 0.7F, 0.9F + random.nextFloat() * 0.2F);
                if (isHot()) target.igniteForSeconds(4);
            }
        }
    }

    @Override
    public void playerTouch(Player player) {
        if (level().isClientSide || !isStuck() || isRemoved()) return;
        if (!recoverable) {
            if (player.getAbilities().instabuild) discard();
            return;
        }
        if (player.getInventory().add(new ItemStack(asItem()))) {
            player.take(this, 1);
            discard();
        }
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        // En órbita el cliente calcula la posición; las correcciones darían tirones.
        if (!isOrbiting()) super.lerpTo(x, y, z, yRot, xRot, steps);
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(1);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Big", isBig());
        tag.putBoolean("Stuck", isStuck());
        tag.putInt("Bounces", bouncesLeft);
        tag.putInt("ModeTicks", modeTicks);
        if (stuckIn != null) tag.putLong("StuckIn", stuckIn.asLong());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(BIG, tag.getBoolean("Big"));
        setMode(tag.getBoolean("Stuck") ? STUCK : FLYING);
        bouncesLeft = tag.getInt("Bounces");
        modeTicks = tag.getInt("ModeTicks");
        stuckIn = tag.contains("StuckIn") ? BlockPos.of(tag.getLong("StuckIn")) : null;
    }
}
