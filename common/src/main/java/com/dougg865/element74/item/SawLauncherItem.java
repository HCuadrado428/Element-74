package com.dougg865.element74.item;

import com.dougg865.element74.network.ShotPayload;
import com.dougg865.element74.registry.ModSounds;
import com.dougg865.element74.network.GlidePayload;
import com.dougg865.element74.registry.ModEnchantments;
import com.dougg865.element74.combat.Friendly;
import net.minecraft.world.entity.Entity;
import net.minecraft.tags.BlockTags;
import com.dougg865.element74.Config;
import com.dougg865.element74.entity.SawDiscEntity;
import com.dougg865.element74.registry.ModDamage;
import com.dougg865.element74.registry.ModEntities;
import com.dougg865.element74.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public class SawLauncherItem extends Item {
    public static final int FIRE_COOLDOWN = 20;
    private static final int RECALL_COOLDOWN = 10;
    public static final int GRIND_INTERVAL = 10;
    private static final double GRIND_REACH = 2.5;
    private static final Map<ServerPlayer, Long> LAST_GRIND = new WeakHashMap<>();

    public SawLauncherItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown() && recallDiscs(level, player)) {
            player.getCooldowns().addCooldown(this, RECALL_COOLDOWN);
            return InteractionResultHolder.consume(stack);
        }
        ItemStack ammo = findAmmo(player);
        boolean free = player.getAbilities().instabuild;
        boolean big = ModEnchantments.has(level, ModEnchantments.BFS, stack);
        if (ammo.isEmpty() && !free) {
            Ammo.empty(player, this, "message.element74.no_discs");
            return InteractionResultHolder.fail(stack);
        }

        if (level instanceof ServerLevel server) {
            if (activeDiscs(server, player) + (big ? 2 : 1) > Config.get().maxDiscsPerPlayer) {
                player.displayClientMessage(Component.translatable("message.element74.too_many_discs"), true);
                return InteractionResultHolder.fail(stack);
            }
            SawDiscEntity disc = new SawDiscEntity(ModEntities.SAW_DISC, level);
            disc.applyEnchantments(stack);
            disc.shootFrom(player, !free);
            level.addFreshEntity(disc);
            if (!free) ammo.shrink(1);
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            level.playSound(null, player.blockPosition(), big ? ModSounds.SAW_SHOOT_BIG : ModSounds.SAW_SHOOT, SoundSource.PLAYERS, 1, 0.95F + level.random.nextFloat() * 0.1F);
        }
        ShotPayload.fired(player, big ? ShotPayload.BIG_SAW : ShotPayload.SAW, hand);
        player.getCooldowns().addCooldown(this, big ? FIRE_COOLDOWN * 2 : FIRE_COOLDOWN);
        return InteractionResultHolder.consume(stack);
    }

    /** Falso si no hay discos clavados cerca: entonces agachado se dispara como siempre. */
    private static boolean recallDiscs(Level level, Player player) {
        List<SawDiscEntity> discs = level.getEntitiesOfClass(SawDiscEntity.class, player.getBoundingBox().inflate(SawDiscEntity.RECALL_RANGE),
                d -> d.isStuck() && d.isOwnedBy(player.getUUID()));
        if (!level.isClientSide) discs.forEach(SawDiscEntity::recall);
        return !discs.isEmpty();
    }

    /** Los de la BFS cuentan por dos. */
    private static int activeDiscs(ServerLevel level, Player player) {
        return level.getEntities(ModEntities.SAW_DISC, d -> !d.isStuck() && d.isOwnedBy(player.getUUID())).stream().mapToInt(d -> d.isBig() ? 2 : 1).sum();
    }

    public static ItemStack findAmmo(Player player) {
        return Ammo.find(player, ModItems.SAW_BLADE);
    }

    public static boolean canGrind(Player player) {
        return player.getMainHandItem().getItem() instanceof SawLauncherItem launcher
                && !player.isSpectator() && player.isAlive() && !player.getCooldowns().isOnCooldown(launcher)
                && (player.getAbilities().instabuild || !findAmmo(player).isEmpty());
    }

    /** El cliente avisa de que mantiene el botón; el servidor comprueba y hace el daño. */
    public static void grind(ServerPlayer player) {
        long now = player.level().getGameTime();
        if (!canGrind(player) || now - LAST_GRIND.getOrDefault(player, -100L) < GRIND_INTERVAL - 1) return;
        LAST_GRIND.put(player, now);

        Vec3 from = player.getEyePosition();
        Vec3 to = from.add(player.getLookAngle().scale(GRIND_REACH));
        AABB area = new AABB(from, to).inflate(0.8);
        boolean hit = false;
        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class, area, e -> e != player && !Friendly.isPetOf(player.getUUID(), e) && e.isPickable())) {
            AABB box = target.getBoundingBox().inflate(0.5);
            if ((box.contains(from) || box.clip(from, to).isPresent()) && player.hasLineOfSight(target)) {
                hit |= target.hurt(ModDamage.source(player.level(), ModDamage.SAW, player, player), Config.get().discGrindDamage);
            }
        }
        if (!hit) TreeFeller.saw(player);
        if (hit) player.getMainHandItem().hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
        // El motor lo pone cada cliente; aquí solo se avisa, y suena la carne.
        GlidePayload.sendSaw(player);
        if (hit) player.level().playSound(null, player.blockPosition(), ModSounds.SAW_CUT, SoundSource.PLAYERS, 0.7F, 0.95F + player.getRandom().nextFloat() * 0.1F);
    }

    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        // El clic izquierdo normal está anulado en el cliente; esto deja que el árbol caiga por la vía habitual.
        return state.is(BlockTags.LOGS);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (selected && entity instanceof ServerPlayer player) TreeFeller.tick(player);
    }

    @Override
    public int getEnchantmentValue() {
        return 14;
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
        return repair.is(ModItems.WOLFRAM_INGOT);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        ItemTooltip.append(lines, "saw_launcher",
                ItemTooltip.line("saw_launcher", "fire"),
                ItemTooltip.line("saw_launcher", "recall"),
                ItemTooltip.line("saw_launcher", "grind"),
                ItemTooltip.line("saw_launcher", "tree"));
    }
}
