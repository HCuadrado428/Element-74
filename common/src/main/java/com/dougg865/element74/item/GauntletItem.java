package com.dougg865.element74.item;

import com.dougg865.element74.combat.Friendly;
import com.dougg865.element74.combat.RocketPunch;
import com.dougg865.element74.entity.ShieldEntity;
import com.dougg865.element74.entity.StickyMineEntity;
import com.dougg865.element74.network.ImpactPayload;
import com.dougg865.element74.Feats;
import com.dougg865.element74.Config;
import com.dougg865.element74.combat.LaunchedTargets;
import com.dougg865.element74.entity.SawDiscEntity;
import com.dougg865.element74.registry.ModDamage;
import com.dougg865.element74.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public class GauntletItem extends Item {
    public static final int CHARGE_TICKS = 20;
    private static final int USE_TICKS = 72000;
    private static final int HIT_COOLDOWN = 30;
    private static final int MISS_COOLDOWN = 10;
    /** Tras el puñetazo, margen para devolver lo que llegue. */
    private static final int PARRY_TICKS = 6;
    private static final double REACH = 3.5;
    private static final double PARRY_REACH = 4.5;
    private static final Map<ServerPlayer, Long> PUNCHED_AT = new WeakHashMap<>();
    private static final Map<ServerPlayer, Long> CHARGING_SINCE = new WeakHashMap<>();

    public GauntletItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return USE_TICKS;
    }

    public static float charge(LivingEntity entity, float partialTick) {
        return Math.min(1, (USE_TICKS - entity.getUseItemRemainingTicks() + partialTick) / CHARGE_TICKS);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        player.playSound(SoundEvents.PISTON_CONTRACT, 0.3F, 0.7F);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (!(entity instanceof Player player)) return;
        player.swing(player.getUsedItemHand());
        if (player instanceof ServerPlayer server) strike(server, stack, USE_TICKS - timeLeft);
    }

    private static void strike(ServerPlayer player, ItemStack stack, long heldTicks) {
        Item gauntlet = stack.getItem();
        boolean hit = punch(player, Math.min(1, heldTicks / (float) CHARGE_TICKS));
        if (hit) stack.hurtAndBreak(1, player.serverLevel(), player, item -> {});
        player.getCooldowns().addCooldown(gauntlet, hit ? HIT_COOLDOWN : MISS_COOLDOWN);
    }

    public static ItemStack find(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.getItem() instanceof GauntletItem) return stack;
        }
        return ItemStack.EMPTY;
    }

    /** Puñetazo con la tecla propia: basta con llevar el guantelete encima. La carga la mide el servidor. */
    public static void quickPunch(ServerPlayer player, boolean pressed) {
        ItemStack stack = find(player);
        boolean ready = !stack.isEmpty() && player.isAlive() && !player.isSpectator() && !player.getCooldowns().isOnCooldown(stack.getItem());
        if (pressed) {
            if (ready) CHARGING_SINCE.put(player, player.level().getGameTime());
            return;
        }
        Long since = CHARGING_SINCE.remove(player);
        if (since == null || !ready) return;
        player.swing(InteractionHand.OFF_HAND, false);
        strike(player, stack, player.level().getGameTime() - since);
    }

    /** Devuelve verdadero si ha golpeado algo. */
    public static boolean punch(ServerPlayer player, float charge) {
        PUNCHED_AT.put(player, player.level().getGameTime());
        player.level().playSound(null, player.blockPosition(), SoundEvents.PISTON_EXTEND, SoundSource.PLAYERS, 0.9F, 0.9F + charge * 0.4F);
        if (parry(player)) return true;
        if (JetpackItem.boostedRecently(player)) {
            RocketPunch.start(player);
            return true;
        }

        LivingEntity target = null;
        for (LivingEntity e : player.level().getEntitiesOfClass(LivingEntity.class, reachBox(player, REACH), e -> e != player && !Friendly.isPetOf(player.getUUID(), e) && e.isAlive() && e.isPickable())) {
            if (inFront(player, e, REACH) && player.hasLineOfSight(e) && (target == null || e.distanceToSqr(player) < target.distanceToSqr(player))) target = e;
        }
        if (target == null) {
            if (charge < 1 || !ShieldEntity.tryRoll(player)) return false;
            player.level().playSound(null, player.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 1.2F, 0.8F);
            ImpactPayload.send(player, 0.8F);
            return true;
        }

        Config config = Config.get();
        float damage = config.gauntletMinDamage + (config.gauntletMaxDamage - config.gauntletMinDamage) * charge;
        if (!target.hurt(ModDamage.source(player.level(), ModDamage.GAUNTLET, player, player), damage)) return false;
        double resistance = target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
        Vec3 look = player.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0, look.z).normalize();
        Vec3 velocity = flat.scale(0.6 + 1.4 * charge).add(0, 0.2 + 0.2 * charge + Math.max(0, look.y) * 0.5, 0).scale(Math.max(0, 1 - resistance));
        target.setDeltaMovement(velocity);
        target.hurtMarked = true;
        target.hasImpulse = true;
        if (resistance < 1) LaunchedTargets.launch(player, target, velocity);
        player.serverLevel().sendParticles(ParticleTypes.CRIT, target.getX(), target.getY(0.6), target.getZ(), 10, 0.2, 0.2, 0.2, 0.4);
        return true;
    }

    /** Devuelve el disco propio o el proyectil ajeno que venga de frente. */
    public static boolean parry(ServerPlayer player) {
        AABB area = reachBox(player, PARRY_REACH);
        Vec3 look = player.getLookAngle();
        for (SawDiscEntity disc : player.level().getEntitiesOfClass(SawDiscEntity.class, area, d -> d.canBeParriedBy(player))) {
            if (!inFront(player, disc, PARRY_REACH)) continue;
            disc.parry(player);
            parried(player, disc);
            Feats.award(player, Feats.VOLLEY);
            return true;
        }
        for (StickyMineEntity mine : player.level().getEntitiesOfClass(StickyMineEntity.class, area, m -> m.canBePunchedBy(player))) {
            if (!inFront(player, mine, PARRY_REACH)) continue;
            mine.punch(player);
            parried(player, mine);
            return true;
        }
        for (Projectile shot : player.level().getEntitiesOfClass(Projectile.class, area, p -> !(p instanceof FishingHook) && p.getOwner() != player)) {
            double speed = shot.getDeltaMovement().length();
            if (speed < 0.1 || !inFront(player, shot, PARRY_REACH)) continue;
            if (!shot.deflect(ProjectileDeflection.AIM_DEFLECT, player, player, true)) continue;
            shot.setDeltaMovement(look.scale(Math.max(1, speed * 1.5)));
            shot.hurtMarked = true;
            parried(player, shot);
            Feats.award(player, Feats.RETURN_TO_SENDER);
            return true;
        }
        return false;
    }

    /** Para el aviso de la mira: hay algo que devolver ahora mismo. */
    public static boolean hasParryTarget(Player player) {
        return !player.level().getEntities(player, reachBox(player, PARRY_REACH), e -> {
            boolean target = e instanceof SawDiscEntity disc ? disc.canBeParriedBy(player)
                    : e instanceof StickyMineEntity mine ? mine.isPrimed() && mine.canBePunchedBy(player)
                    : e instanceof Projectile shot && !(e instanceof FishingHook) && shot.getOwner() != player && e.getDeltaMovement().lengthSqr() > 0.01 && !e.onGround();
            return target && inFront(player, e, PARRY_REACH);
        }).isEmpty();
    }

    private static void parried(ServerPlayer player, Entity shot) {
        PUNCHED_AT.remove(player);
        player.serverLevel().sendParticles(ParticleTypes.FLASH, shot.getX(), shot.getY(), shot.getZ(), 1, 0, 0, 0, 0);
        player.level().playSound(null, player.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.6F, 1.8F);
        player.level().playSound(null, player.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 1.2F, 1.4F);
        ImpactPayload.send(player, 1);
    }

    private static AABB reachBox(Player player, double reach) {
        Vec3 eye = player.getEyePosition();
        return new AABB(eye, eye.add(player.getLookAngle().scale(reach))).inflate(1.5);
    }

    private static boolean inFront(Player player, Entity e, double reach) {
        Vec3 to = e.getBoundingBox().getCenter().subtract(player.getEyePosition());
        double distance = Math.sqrt(e.getBoundingBox().distanceToSqr(player.getEyePosition()));
        return distance <= reach && (distance < 0.8 || to.normalize().dot(player.getLookAngle()) > 0.6);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!(entity instanceof ServerPlayer player)) return;
        RocketPunch.tick(player);
        LaunchedTargets.tick(player);
        Long punched = PUNCHED_AT.get(player);
        if (punched == null) return;
        if (level.getGameTime() - punched > PARRY_TICKS) PUNCHED_AT.remove(player);
        else parry(player);
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
        return repair.is(ModItems.WOLFRAM_INGOT);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        ItemTooltip.append(lines, "hydraulic_gauntlet",
                ItemTooltip.line("hydraulic_gauntlet", "punch"),
                ItemTooltip.line("hydraulic_gauntlet", "key", Component.keybind("key.element74.punch")),
                ItemTooltip.line("hydraulic_gauntlet", "parry"));
    }
}
