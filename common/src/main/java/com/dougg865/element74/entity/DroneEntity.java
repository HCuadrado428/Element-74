package com.dougg865.element74.entity;

import com.dougg865.element74.registry.ModSounds;
import com.dougg865.element74.Config;
import com.dougg865.element74.item.DroneItem;
import com.dougg865.element74.registry.ModEntities;
import com.dougg865.element74.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Te sigue, te trae lo que hay por el suelo y reparte minas. */
public class DroneEntity extends InterpolatedEntity implements Relay {
    private static final double LEAN = 1.6, MAX_LEAN = 0.5;
    private Vec3 lean = Vec3.ZERO, leanO = Vec3.ZERO;
    private static final double COLLECT_RANGE = 8;
    private static final double LEASH = 32;
    public static final double SEND_RANGE = 32;
    private static final int MAX_STACKS = 9;
    private static final double CATCH_DISTANCE = 1.7;
    private static final int STARE_TICKS = 30;
    /** Lo que acabas de tirar tú no te lo devuelve enseguida. */
    private static final int THROWN_GRACE = 100;
    private static final int DELIVERY_TIMEOUT = 200;
    /** Solo en el cliente: si no estás agachado, los clics lo atraviesan y no te estorba. */
    public static boolean clientCanPick;
    private static final EntityDataAccessor<Boolean> CARRIES_MINE = SynchedEntityData.defineId(DroneEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> HOLDS_TOKEN = SynchedEntityData.defineId(DroneEntity.class, EntityDataSerializers.BOOLEAN);
    /** Sin nada a lo que apuntar, sujeta la moneda a esta distancia. */
    private static final double TOKEN_DISTANCE = 10;

    private float health = Config.get().droneHealth;
    private final List<ItemStack> loot = new ArrayList<>();
    private ItemEntity wanted;
    private Vec3 catchPoint;
    /** Sitio respecto a tu cabeza, en coordenadas del mundo: no depende de hacia dónde mires. */
    private Vec3 idleOffset;
    private int idleUntil;
    private int staredTicks;
    private BlockHitResult dropBlock;
    private LivingEntity dropTarget;
    private Vec3 dropPoint;
    private boolean mineRecoverable;
    private boolean tokenRecoverable;
    private Vec3 tokenPoint;
    private int deliveryTicks;

    public DroneEntity(EntityType<? extends DroneEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(CARRIES_MINE, false);
        builder.define(HOLDS_TOKEN, false);
    }

    @Override
    protected Item asItem() {
        return ModItems.DRONE;
    }

    public void deploy(Player player, float health, boolean recoverable) {
        setOwner(player);
        this.recoverable = recoverable;
        this.health = health;
        // Sale de la mano, por un lado, y sube él solo a su sitio.
        setPos(player.getEyePosition().add(Vec3.directionFromRotation(0, player.getYRot() + 48).scale(1.9)).subtract(0, 0.5, 0));
        setYRot(player.getYRot());
    }

    public boolean carriesMine() {
        return entityData.get(CARRIES_MINE);
    }

    public static DroneEntity of(ServerPlayer player) {
        for (ServerLevel level : player.server.getAllLevels()) {
            for (DroneEntity drone : level.getEntities(ModEntities.DRONE, d -> d.isAlive() && d.isOwnedBy(player.getUUID()))) return drone;
        }
        return null;
    }

    // --- Comportamiento

    /** Hacia dónde se inclina al volar, en radianes. Solo para dibujarlo. */
    public Vec3 lean(float partialTick) {
        return leanO.lerp(lean, partialTick);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            interpolate();
            leanO = lean;
            lean = lean.lerp(new Vec3(getX() - xo, 0, getZ() - zo).scale(LEAN), 0.25);
            if (lean.length() > MAX_LEAN) lean = lean.normalize().scale(MAX_LEAN);
            return;
        }
        ServerPlayer owner = level().getServer().getPlayerList().getPlayer(ownerId());
        if (owner == null || !owner.isAlive()) return;
        if (owner.level() != level()) {
            followTo(owner);
            return;
        }
        if (carriesMine()) {
            deliver(owner);
            return;
        }
        if (holdsToken()) {
            if (distanceToSqr(owner) > LEASH * LEASH * 1.5) returnToken(owner);
            else flyTo(tokenPoint, 1);
            return;
        }
        if (distanceToSqr(owner) > LEASH * LEASH) setPos(owner.getEyePosition().add(pickIdleOffset(owner)));

        if (tickCount % 5 == 0 || wanted != null && !wanted.isAlive()) wanted = loot.size() < MAX_STACKS ? findItem(owner) : null;
        if (wanted != null) {
            flyTo(wanted.position().add(0, 0.4, 0), 0.5);
            if (distanceToSqr(wanted) < 1) collect(owner);
        } else {
            accompany(owner);
        }
    }

    private static Vec3 inFrontOf(Player owner) {
        Vec3 look = owner.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0, look.z);
        flat = flat.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : flat.normalize();
        return owner.getEyePosition().add(flat.scale(CATCH_DISTANCE)).add(0, -0.2, 0);
    }

    /** Sin nada que hacer: entrega lo que lleve, se deja coger o da vueltas por los alrededores. */
    private void accompany(ServerPlayer owner) {
        Vec3 eye = owner.getEyePosition();
        double distance = position().distanceTo(eye);
        if (!loot.isEmpty()) {
            flyTo(eye, 0.7);
            if (distance < 2) handOver(owner);
            return;
        }
        if (owner.isShiftKeyDown()) {
            // Agachado lo llamas: viene delante una vez y se queda quieto, aunque te gires.
            if (catchPoint == null) catchPoint = distance < CATCH_DISTANCE + 0.8 ? position() : inFrontOf(owner);
            if (catchPoint.distanceTo(eye) > 3.5) catchPoint = inFrontOf(owner);
            flyTo(catchPoint, 0.7);
            faceTowards(eye);
            return;
        }
        catchPoint = null;
        if (distance < 6 && position().subtract(eye).normalize().dot(owner.getLookAngle()) > 0.97) {
            // Lo estás mirando: espera un momento por si vas a cogerlo. Si no, se aparta para no taparte la vista.
            if (++staredTicks <= STARE_TICKS) {
                flyTo(position(), 0.7);
                faceTowards(eye);
                idleOffset = position().subtract(eye);
                idleUntil = tickCount + 20;
                return;
            }
            if (staredTicks == STARE_TICKS + 1) idleOffset = null;
        } else {
            staredTicks = 0;
        }
        if (idleOffset == null || tickCount >= idleUntil) {
            idleOffset = pickIdleOffset(owner);
            idleUntil = tickCount + 60 + random.nextInt(80);
        }
        // Va contigo al andar, pero girar la cabeza no lo mueve.
        flyTo(eye.add(idleOffset), distance > 8 ? 1 : 0.35);
    }

    private Vec3 pickIdleOffset(Player owner) {
        Vec3 eye = owner.getEyePosition();
        for (int i = 0; i < 8; i++) {
            // Por delante y a los lados, dejando libre el centro de la vista.
            double side = random.nextBoolean() ? 1 : -1;
            double angle = Math.toRadians(owner.getYRot() + side * (30 + random.nextInt(80)));
            double radius = 1.8 + random.nextDouble() * 1.4;
            Vec3 offset = new Vec3(-Math.sin(angle) * radius, random.nextDouble() * 1.1 - 0.1, Math.cos(angle) * radius);
            if (isClear(eye, eye.add(offset.scale(1.2)))) return offset;
        }
        return new Vec3(0, 0.9, 0);
    }

    private void faceTowards(Vec3 point) {
        Vec3 to = point.subtract(position());
        setYRot(Mth.rotLerp(0.25F, getYRot(), (float) Math.toDegrees(Math.atan2(-to.x, to.z))));
    }

    private void flyTo(Vec3 target, double maxSpeed) {
        Vec3 path = target.subtract(position());
        double speed = Math.min(maxSpeed, path.length() * 0.25);
        Vec3 wantedMotion = path.lengthSqr() < 1.0E-4 ? Vec3.ZERO : path.normalize().scale(speed);
        Vec3 motion = getDeltaMovement().lerp(wantedMotion, 0.35);
        setDeltaMovement(motion);
        setPos(position().add(motion));
        if (motion.horizontalDistanceSqr() > 0.004) {
            float yaw = (float) Math.toDegrees(Math.atan2(-motion.x, motion.z));
            setYRot(Mth.rotLerp(0.3F, getYRot(), yaw));
        }
    }

    private ItemEntity findItem(ServerPlayer owner) {
        return level().getEntitiesOfClass(ItemEntity.class, owner.getBoundingBox().inflate(COLLECT_RANGE), i -> wants(owner, i)).stream()
                .min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
    }

    private static boolean wants(ServerPlayer owner, ItemEntity item) {
        if (!item.isAlive() || item.hasPickUpDelay() || item.getOwner() == owner && item.getAge() < THROWN_GRACE) return false;
        Inventory inventory = owner.getInventory();
        return inventory.getFreeSlot() >= 0 || inventory.getSlotWithRemainingSpace(item.getItem()) >= 0;
    }

    private void collect(ServerPlayer owner) {
        for (ItemEntity item : level().getEntitiesOfClass(ItemEntity.class, getBoundingBox().inflate(1.5), i -> wants(owner, i))) {
            if (loot.size() >= MAX_STACKS) break;
            loot.add(item.getItem().copy());
            item.discard();
        }
        wanted = null;
        playSound(SoundEvents.ITEM_PICKUP, 0.3F, 1.6F);
    }

    private void handOver(ServerPlayer owner) {
        for (ItemStack stack : loot) owner.getInventory().placeItemBackInInventory(stack);
        loot.clear();
        playSound(SoundEvents.ITEM_PICKUP, 0.4F, 1.1F);
    }

    /** Cambio de dimensión: aparece otro igual junto al dueño. */
    private void followTo(ServerPlayer owner) {
        DroneEntity next = new DroneEntity(ModEntities.DRONE, owner.level());
        next.deploy(owner, health, recoverable);
        next.loot.addAll(loot);
        if (carriesMine() && mineRecoverable) next.loot.add(new ItemStack(ModItems.STICKY_MINE));
        if (holdsToken() && tokenRecoverable) next.loot.add(new ItemStack(ModItems.WOLFRAM_TOKEN));
        loot.clear();
        discard();
        owner.level().addFreshEntity(next);
    }

    // --- Moneda

    public boolean holdsToken() {
        return entityData.get(HOLDS_TOKEN);
    }

    @Override
    public boolean relays(OwnedProjectile shot) {
        return isAlive() && holdsToken() && isOwnedBy(shot.ownerId());
    }

    @Override
    public AABB relayBox() {
        return getBoundingBox();
    }

    @Override
    public void onRelay(OwnedProjectile shot) {
        ((ServerLevel) level()).sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 0.2, getZ(), 12, 0.1, 0.1, 0.1, 0.4);
        playSound(ModSounds.RELAY, 1.2F, 0.9F);
    }

    private void returnToken(ServerPlayer owner) {
        entityData.set(HOLDS_TOKEN, false);
        tokenPoint = null;
        if (tokenRecoverable) owner.getInventory().placeItemBackInInventory(new ItemStack(ModItems.WOLFRAM_TOKEN));
    }

    /** Tecla del dron: agachado, lo guarda. Con una moneda en la mano la sujeta donde apuntes; sin ella, devuelve la que tenga o lleva una mina. */
    public static boolean command(ServerPlayer player) {
        DroneEntity drone = of(player);
        // Guardado en el inventario: la tecla lo suelta.
        if (drone == null) return DroneItem.deployFromInventory(player) || tell(player, "message.element74.no_drone");
        if (drone.level() != player.level()) return tell(player, "message.element74.no_drone");
        if (player.isShiftKeyDown()) {
            // Como la carga cae junto a él, primero lo trae a tu lado.
            drone.setPos(player.getEyePosition());
            drone.putAway(player);
            return true;
        }
        ItemStack held = player.getMainHandItem().is(ModItems.WOLFRAM_TOKEN) ? player.getMainHandItem() : player.getOffhandItem();
        if (!held.is(ModItems.WOLFRAM_TOKEN)) {
            if (!drone.holdsToken()) return sendWithMine(player);
            drone.returnToken(player);
            return true;
        }
        if (drone.carriesMine()) return false;
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        BlockHitResult hit = player.level().clip(new ClipContext(eye, eye.add(look.scale(SEND_RANGE)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        double distance = hit.getType() == HitResult.Type.MISS ? TOKEN_DISTANCE : Math.max(1, hit.getLocation().distanceTo(eye) - 1.2);
        drone.tokenPoint = eye.add(look.scale(distance));
        if (!drone.holdsToken()) {
            drone.tokenRecoverable = !player.getAbilities().instabuild;
            held.consume(1, player);
            drone.entityData.set(HOLDS_TOKEN, true);
        }
        drone.playSound(ModSounds.DRONE_ORDER, 0.8F, 1.15F);
        return true;
    }

    // --- Minas

    public static boolean sendWithMine(ServerPlayer player) {
        DroneEntity drone = of(player);
        if (drone == null || drone.level() != player.level()) return tell(player, "message.element74.no_drone");
        if (drone.carriesMine()) return false;

        Vec3 eye = player.getEyePosition();
        BlockHitResult block = player.level().clip(new ClipContext(eye, eye.add(player.getLookAngle().scale(SEND_RANGE)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 end = block.getLocation();
        EntityHitResult entity = ProjectileUtil.getEntityHitResult(player.level(), player, eye, end, new AABB(eye, end).inflate(1),
                e -> e != player && e instanceof LivingEntity && e.isAlive() && e.isPickable() && !(e instanceof Player other && !player.canHarmPlayer(other)));
        if (entity == null && block.getType() != HitResult.Type.BLOCK) return tell(player, "message.element74.drone_too_far");

        boolean free = player.getAbilities().instabuild;
        if (!free) {
            int slot = player.getInventory().findSlotMatchingItem(new ItemStack(ModItems.STICKY_MINE));
            if (slot < 0) return tell(player, "message.element74.drone_no_mine");
            player.getInventory().removeItem(slot, 1);
        }
        drone.mineRecoverable = !free;
        drone.dropTarget = entity == null ? null : (LivingEntity) entity.getEntity();
        drone.dropBlock = block;
        drone.dropPoint = entity == null ? end : entity.getLocation();
        drone.deliveryTicks = 0;
        drone.entityData.set(CARRIES_MINE, true);
        drone.playSound(ModSounds.DRONE_ORDER, 0.8F, 1);
        return true;
    }

    private static boolean tell(ServerPlayer player, String message) {
        player.displayClientMessage(Component.translatable(message), true);
        return false;
    }

    private void deliver(ServerPlayer owner) {
        boolean onMob = dropTarget != null && dropTarget.isAlive() && dropTarget.level() == level();
        if (onMob) dropPoint = dropTarget.position().add(0, dropTarget.getBbHeight(), 0);
        if (dropPoint == null) dropPoint = position();
        flyTo(dropPoint.add(0, 0.6, 0), 1);
        if (position().distanceToSqr(dropPoint) > 1.5 && ++deliveryTicks < DELIVERY_TIMEOUT) return;

        MineManager.makeRoom(owner);
        StickyMineEntity mine = new StickyMineEntity(ModEntities.STICKY_MINE, level());
        mine.setOwner(owner);
        mine.recoverable = mineRecoverable;
        mine.fromDrone = true;
        mine.setPos(position());
        // Si el mob ya no está, la suelta y cae ahí mismo.
        if (onMob) mine.attachTo(dropTarget);
        else if (dropTarget == null && dropBlock != null) mine.attachTo(dropBlock);
        level().addFreshEntity(mine);
        dropTarget = null;
        dropBlock = null;
        entityData.set(CARRIES_MINE, false);
    }

    // --- Daño y recogida

    @Override
    public boolean isPickable() {
        return !isRemoved() && (!level().isClientSide || clientCanPick);
    }

    @Override
    public float getPickRadius() {
        return 0.3F;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (!player.isShiftKeyDown()) return InteractionResult.PASS;
        if (player instanceof ServerPlayer) {
            if (!isOwnedBy(player.getUUID())) return InteractionResult.PASS;
            putAway(player);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    private void putAway(Player player) {
        if (recoverable) player.getInventory().placeItemBackInInventory(DroneItem.withHealth(health));
        dropCargo();
        playSound(ModSounds.DRONE_OFF, 0.8F, 1);
        discard();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || isRemoved() || isInvulnerableTo(source)) return false;
        if (source.getEntity() != null && isOwnedBy(source.getEntity().getUUID())) return false;
        health -= amount;
        playSound(ModSounds.DRONE_HURT, 0.8F, 1);
        if (health <= 0) {
            ((ServerLevel) level()).sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY(), getZ(), 10, 0.2, 0.2, 0.2, 0.02);
            playSound(ModSounds.DRONE_BREAK, 1, 1);
            if (recoverable) spawnAtLocation(DroneItem.withHealth(0));
            dropCargo();
            discard();
        }
        return true;
    }

    private void dropCargo() {
        loot.forEach(this::spawnAtLocation);
        loot.clear();
        if (carriesMine() && mineRecoverable) spawnAtLocation(new ItemStack(ModItems.STICKY_MINE));
        if (holdsToken() && tokenRecoverable) spawnAtLocation(new ItemStack(ModItems.WOLFRAM_TOKEN));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("Health", health);
        ListTag items = new ListTag();
        for (ItemStack stack : loot) items.add(stack.save(registryAccess()));
        if (carriesMine() && mineRecoverable) items.add(new ItemStack(ModItems.STICKY_MINE).save(registryAccess()));
        if (holdsToken() && tokenRecoverable) items.add(new ItemStack(ModItems.WOLFRAM_TOKEN).save(registryAccess()));
        tag.put("Loot", items);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        health = tag.getFloat("Health");
        loot.clear();
        for (Tag item : tag.getList("Loot", Tag.TAG_COMPOUND)) ItemStack.parse(registryAccess(), item).ifPresent(loot::add);
    }
}
