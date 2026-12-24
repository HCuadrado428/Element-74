package com.dougg865.element74.entity;

import java.util.UUID;
import com.dougg865.element74.combat.BlastEffects;
import com.dougg865.element74.item.StickyMineItem;
import com.dougg865.element74.registry.ModSounds;
import com.dougg865.element74.combat.Friendly;
import com.dougg865.element74.network.ImpactPayload;
import com.dougg865.element74.Feats;
import com.dougg865.element74.Config;
import com.dougg865.element74.registry.ModDamage;
import com.dougg865.element74.registry.ModEntities;
import com.dougg865.element74.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Mina que se pega a bloques y criaturas y explota cuando lo dice su dueño. */
public class StickyMineEntity extends OwnedProjectile {
    private static final double GRAVITY = 0.05;
    private static final int OWNER_GRACE = 5;
    private static final int FLY_TICKS = 400;
    /** Lo que tarda en explotar desde que salta: el margen para darle un puñetazo. */
    public static final int FUSE_TICKS = 14;
    private static final float PARRY_BOOST = 1.5F;
    /** Recién puesta no salta al pisarla: da tiempo a colocarla y prepararse. */
    public static final int ARM_TICKS = 12;

    private static final byte FLYING = 0, ON_BLOCK = 1, ON_ENTITY = 2, PRIMED = 3;
    private static final EntityDataAccessor<Byte> STATE = SynchedEntityData.defineId(StickyMineEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> FACE = SynchedEntityData.defineId(StickyMineEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Integer> HOST = SynchedEntityData.defineId(StickyMineEntity.class, EntityDataSerializers.INT);

    /** Oculta: no se ve, no suena, no salta al pisarla y solo estalla con su propia orden. */
    private static final EntityDataAccessor<Boolean> HIDDEN = SynchedEntityData.defineId(StickyMineEntity.class, EntityDataSerializers.BOOLEAN);
    /** Puede haber miles: cada una comprueba su bloque una vez por segundo, no en cada tick. */
    private static final int HIDDEN_CHECK = 20;
    /** Solo en el cliente: quién ve sus minas ocultas, si lleva una en la mano. */
    public static UUID clientViewer;

    private BlockPos attachedTo;
    /** Ticks que faltan para que estalle una oculta ya detonada, o 0. */
    private int countdown;
    /** Lanzada de un puñetazo: explota al primer contacto. */
    private boolean punched;
    private int age;
    private int primedTicks;
    private int settledTicks;
    /** Desde que se pegó, también en el cliente: para dibujar cómo saca las patas. */
    private int openTicks;

    public StickyMineEntity(EntityType<? extends StickyMineEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(STATE, FLYING);
        builder.define(FACE, (byte) Direction.UP.get3DDataValue());
        builder.define(HOST, -1);
        builder.define(HIDDEN, false);
    }

    @Override
    protected Item asItem() {
        return ModItems.STICKY_MINE;
    }

    public void throwFrom(Player player, boolean recoverable) {
        setOwner(player);
        this.recoverable = recoverable;
        setPos(player.getX(), player.getEyeY() - 0.3, player.getZ());
        setDeltaMovement(player.getLookAngle().scale(0.75).add(0, 0.25, 0));
    }

    /** La pega al bloque o criatura que el jugador tiene delante y a su alcance. Falso si no hay nada. */
    public boolean placeWhereLooking(Player player) {
        Vec3 eye = player.getEyePosition();
        BlockHitResult block = clip(eye, eye.add(player.getLookAngle().scale(player.blockInteractionRange())));
        Vec3 end = block.getLocation();
        EntityHitResult entity = ProjectileUtil.getEntityHitResult(level(), player, eye, end, new AABB(eye, end).inflate(1),
                e -> e != player && canHitEntity(e));
        if (entity != null && entity.getEntity() instanceof LivingEntity target) {
            attachTo(target);
            return true;
        }
        if (block.getType() != HitResult.Type.BLOCK) return false;
        attachTo(block);
        return true;
    }

    public boolean isHidden() {
        return entityData.get(HIDDEN);
    }

    public void setHidden(boolean hidden) {
        entityData.set(HIDDEN, hidden);
        // Para que tampoco se vea su caja con F3+B.
        setInvisible(hidden);
    }

    /** Estalla dentro de estos ticks, sin salto ni aviso. */
    public void detonateIn(int ticks) {
        countdown = Math.max(1, ticks);
    }

    public int age() {
        return age;
    }

    public boolean isAttached() {
        byte state = entityData.get(STATE);
        return state == ON_BLOCK || state == ON_ENTITY;
    }

    public float openTime(float partialTick) {
        return openTicks == 0 ? 0 : openTicks + partialTick;
    }

    /** Va dando tumbos por el aire. */
    public boolean isTumbling() {
        return entityData.get(STATE) == FLYING && !isNoGravity();
    }

    public boolean isPrimed() {
        return entityData.get(STATE) == PRIMED;
    }

    public int primedTicks() {
        return primedTicks;
    }

    public Direction face() {
        return Direction.from3DDataValue(entityData.get(FACE));
    }

    public Vec3 center() {
        return position().add(0, getBbHeight() / 2, 0);
    }

    public LivingEntity host() {
        return entityData.get(STATE) == ON_ENTITY && level().getEntity(entityData.get(HOST)) instanceof LivingEntity living && living.isAlive() ? living : null;
    }

    @Override
    protected void relaunch(Vec3 direction) {
        setDeltaMovement(direction.normalize().scale(1.2));
    }

    @Override
    public void tick() {
        super.tick();
        if (heldByShield) return;
        age++;
        openTicks = isAttached() ? openTicks + 1 : 0;
        if (countdown > 0 && --countdown == 0) {
            detonate();
            return;
        }
        if (level() instanceof ServerLevel server && tickCount % 20 == 0 && !isHidden() && ownerLeft(server)) {
            dropAsItem();
            return;
        }
        switch (entityData.get(STATE)) {
            case ON_BLOCK -> tickOnBlock();
            case ON_ENTITY -> tickOnEntity();
            case PRIMED -> tickPrimed();
            default -> tickFlight();
        }
    }

    private boolean ownerLeft(ServerLevel level) {
        return ownerId() != null && level.getServer().getPlayerList().getPlayer(ownerId()) == null;
    }

    private void tickFlight() {
        if (!level().isClientSide && tickCount > FLY_TICKS) {
            dropAsItem();
            return;
        }
        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (!level().isClientSide && punched && hit.getType() != HitResult.Type.MISS) {
            // Un poco antes de la superficie, para que la explosión no quede tapada por el bloque.
            setPos(hit.getLocation().subtract(getDeltaMovement().normalize().scale(0.3)));
            if (hit instanceof EntityHitResult) Feats.award(getOwner(), Feats.EXPRESS_DELIVERY);
            detonate();
            return;
        }
        if (!level().isClientSide && hit instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof LivingEntity target) {
            attachTo(target);
            return;
        }
        if (!level().isClientSide && hit.getType() == HitResult.Type.BLOCK) {
            attachTo((BlockHitResult) hit);
            return;
        }
        setPos(position().add(getDeltaMovement()));
        if (!isNoGravity()) setDeltaMovement(getDeltaMovement().scale(0.99).add(0, -GRAVITY, 0));
    }

    private boolean canHitEntity(Entity target) {
        if (!(target instanceof LivingEntity) || !target.isAlive() || target.isSpectator()) return false;
        if (isOwnedBy(target.getUUID()) && tickCount < OWNER_GRACE) return false;
        if (target instanceof Player player && getOwner() instanceof Player owner && !owner.canHarmPlayer(player)) return false;
        return true;
    }

    public void attachTo(BlockHitResult hit) {
        Direction face = hit.getDirection();
        attachedTo = hit.getBlockPos();
        entityData.set(FACE, (byte) face.get3DDataValue());
        // El centro queda a medio cuerpo de la superficie, sea cual sea la cara.
        Vec3 center = hit.getLocation().add(Vec3.atLowerCornerOf(face.getNormal()).scale(getBbHeight() / 2));
        setPos(center.x, center.y - getBbHeight() / 2, center.z);
        settle(ON_BLOCK);
    }

    public void attachTo(LivingEntity host) {
        entityData.set(HOST, host.getId());
        entityData.set(FACE, (byte) Direction.UP.get3DDataValue());
        settle(ON_ENTITY);
        followHost(host);
    }

    private void settle(byte state) {
        entityData.set(STATE, state);
        settledTicks = 0;
        setDeltaMovement(Vec3.ZERO);
        hasImpulse = true;
        if (!isHidden()) playSound(ModSounds.MINE_STICK, 0.8F, 1);
    }

    private void fall() {
        attachedTo = null;
        entityData.set(STATE, FLYING);
        entityData.set(HOST, -1);
        tickCount = 0;
        hasImpulse = true;
    }

    private void tickOnBlock() {
        if (level().isClientSide || isHidden() && (tickCount + getId()) % HIDDEN_CHECK != 0) return;
        if (attachedTo == null || level().getBlockState(attachedTo).getCollisionShape(level(), attachedTo).isEmpty()) {
            fall();
            return;
        }
        if (isHidden()) return;
        if (++settledTicks == ARM_TICKS && face() == Direction.UP) playSound(ModSounds.MINE_ARM, 0.6F, 1);
        if (settledTicks >= ARM_TICKS && face() == Direction.UP && isSteppedOn() && !hasDiscs()) detonate();
    }

    /** Pisarla la hace estallar al momento, sin salto: el salto y el puñetazo son solo para la detonación a mano. */
    private boolean isSteppedOn() {
        Vec3 base = position();
        AABB plate = new AABB(base.x - 0.35, base.y, base.z - 0.35, base.x + 0.35, base.y + 0.35, base.z + 0.35);
        return !level().getEntitiesOfClass(LivingEntity.class, plate, this::setsOff).isEmpty();
    }

    private boolean setsOff(LivingEntity e) {
        if (!e.isAlive() || e.isSpectator() || Friendly.isPetOf(ownerId(), e)) return false;
        // Volando por encima no cuenta.
        if (!e.onGround() && e.getDeltaMovement().y >= 0) return false;
        // Agachado pasas por encima de las tuyas sin peligro.
        if (isOwnedBy(e.getUUID())) return !e.isShiftKeyDown();
        return !(e instanceof Player player) || !(getOwner() instanceof Player owner) || owner.canHarmPlayer(player);
    }

    /** Con discos girando es una trampa: solo estalla si la detonas tú. */
    public boolean hasDiscs() {
        return !level().getEntitiesOfClass(SawDiscEntity.class, getBoundingBox().inflate(4), d -> d.orbitedMine() == this).isEmpty();
    }

    private void tickOnEntity() {
        LivingEntity host = host();
        if (host != null) followHost(host);
        else if (!level().isClientSide) fall();
    }

    private void followHost(LivingEntity host) {
        setPos(host.getX(), host.getY() + host.getBbHeight(), host.getZ());
    }

    /** Orden de detonar: se despega de un salto y explota al acabar la mecha. */
    public void prime() {
        if (level().isClientSide || !isAttached()) return;
        Direction face = face();
        Vec3 normal = Vec3.atLowerCornerOf(face.getNormal());
        setDeltaMovement(face == Direction.DOWN ? new Vec3(0, -0.1, 0) : normal.scale(face == Direction.UP ? 0 : 0.15).add(0, 0.42, 0));
        attachedTo = null;
        entityData.set(HOST, -1);
        entityData.set(STATE, PRIMED);
        primedTicks = 0;
        hasImpulse = true;
        playSound(ModSounds.MINE_HOP, 0.9F, 1);
    }

    private void tickPrimed() {
        primedTicks++;
        BlockHitResult hit = clip(position(), position().add(getDeltaMovement()));
        if (hit.getType() == HitResult.Type.MISS) {
            setPos(hit.getLocation());
            setDeltaMovement(getDeltaMovement().add(0, -GRAVITY, 0));
        } else {
            setDeltaMovement(Vec3.ZERO);
        }
        if (level().isClientSide) {
            level().addParticle(ParticleTypes.SMOKE, getX(), getY() + 0.2, getZ(), 0, 0.02, 0);
            return;
        }
        if (primedTicks == 4 || primedTicks == 8 || primedTicks == 11) playSound(ModSounds.MINE_BEEP, 1, 0.8F + primedTicks * 0.06F);
        if (primedTicks >= FUSE_TICKS) detonate();
    }

    /** Solo en el aire: recién lanzada o saltando al detonarla. Una mina puesta no se mueve de su sitio. */
    public boolean canBePunchedBy(Player player) {
        return !punched && !isHidden() && !isAttached() && (isPrimed() || !isOwnedBy(player.getUUID()) || tickCount >= 4);
    }

    /** Golpeada en pleno salto hace más daño y explota más fuerte. */
    public void punch(Player player) {
        setOwner(player);
        if (isPrimed()) power = PARRY_BOOST;
        fall();
        punched = true;
        // Golpeada va en línea recta, justo hacia la mira.
        setNoGravity(true);
        setPos(player.getEyePosition().add(player.getLookAngle().scale(0.6)));
        setDeltaMovement(player.getLookAngle().scale(2));
    }

    public void detonate() {
        if (!(level() instanceof ServerLevel server) || isRemoved()) return;
        Vec3 center = center();
        if (!isHidden()) {
            for (SawDiscEntity disc : server.getEntities(ModEntities.SAW_DISC, d -> d.orbitedMine() == this)) disc.fling(center);
        }

        Entity owner = getOwner();
        float radius = Config.get().mineRadius * (power > 1 ? 1.25F : 1);
        discard();
        BlastEffects.show(server, center);
        GasCloudEntity.igniteNear(server, center, radius / 2);
        // Daño propio en vez de Level.explode: no rompe bloques ni destruye objetos del suelo.
        for (LivingEntity target : server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(radius), LivingEntity::isAlive)) {
            if (Friendly.isPetOf(ownerId(), target)) continue;
            Vec3 offset = target.getBoundingBox().getCenter().subtract(center);
            double power = 1 - Math.min(1, Math.sqrt(target.getBoundingBox().distanceToSqr(center)) / radius);
            power *= Explosion.getSeenPercent(center, target);
            if (power <= 0) continue;
            boolean self = isOwnedBy(target.getUUID());
            float damage = (float) (Config.get().mineDamage * this.power * power) * (self ? Config.get().mineSelfDamageFactor : 1);
            if (damage > 0) target.hurt(ModDamage.source(server, ModDamage.MINE, this, owner), damage);
            if (self) {
                mineJump(target, offset, power);
                continue;
            }
            Vec3 push = offset.normalize().scale(power * 0.9).add(0, 0.25 * power, 0);
            target.push(push.x, push.y, push.z);
            target.hurtMarked = true;
        }
    }

    /** Salto con mina: te lanza hacia arriba y la caída solo cuenta desde donde despegaste. */
    private static void mineJump(LivingEntity target, Vec3 offset, double power) {
        Vec3 away = new Vec3(offset.x, 0, offset.z);
        if (away.lengthSqr() > 0.01) away = away.normalize().scale(0.7 * power);
        target.setDeltaMovement(away.x, 0.35 + 0.95 * power, away.z);
        target.hurtMarked = true;
        if (target instanceof ServerPlayer player) {
            player.currentImpulseImpactPos = player.position();
            player.setIgnoreFallDamageFromCurrentImpulse(true);
            ImpactPayload.send(player, 0.8F);
            if (power > 0.6) Feats.award(player, Feats.ELEVATOR);
        }
    }

    @Override
    public boolean isPickable() {
        if (!isAttached() || isRemoved()) return false;
        // Ni el punto de mira ni una flecha descubren una oculta.
        return !isHidden() || level().isClientSide && clientViewer != null && isOwnedBy(clientViewer);
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (isAttached() && isOwnedBy(player.getUUID()) && player.isShiftKeyDown() && player.getItemInHand(hand).getItem() instanceof StickyMineItem) return hideOrPickUp(player);
        // Solo quien la puso puede quitarla. Las que no tienen dueño, cualquiera.
        if (!player.getItemInHand(hand).isEmpty() || !isAttached() || ownerId() != null && !isOwnedBy(player.getUUID())) return InteractionResult.PASS;
        if (player instanceof ServerPlayer) {
            if (recoverable) player.getInventory().placeItemBackInInventory(new ItemStack(asItem()));
            discard();
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    /** Agachado y con una mina en la mano: oculta la que ya está puesta, o recoge la que estaba oculta. */
    private InteractionResult hideOrPickUp(Player player) {
        if (player instanceof ServerPlayer server) {
            if (isHidden()) {
                if (recoverable) player.getInventory().placeItemBackInInventory(new ItemStack(asItem()));
                discard();
            } else {
                setHidden(true);
            }
            MineManager.tellHidden(server);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("MineAge", age);
        tag.putBoolean("Hidden", isHidden());
        if (attachedTo != null) {
            tag.putLong("AttachedTo", attachedTo.asLong());
            tag.putByte("Face", entityData.get(FACE));
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        age = tag.getInt("MineAge");
        setHidden(tag.getBoolean("Hidden"));
        if (tag.contains("AttachedTo")) {
            attachedTo = BlockPos.of(tag.getLong("AttachedTo"));
            entityData.set(FACE, tag.getByte("Face"));
            entityData.set(STATE, ON_BLOCK);
        }
    }
}
