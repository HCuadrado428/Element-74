package com.dougg865.element74.item;

import net.minecraft.sounds.SoundEvents;
import com.dougg865.element74.network.ShotPayload;
import com.dougg865.element74.entity.HarpoonEntity;
import com.dougg865.element74.network.ImpactPayload;
import com.dougg865.element74.registry.ModEntities;
import com.dougg865.element74.registry.ModItems;
import com.dougg865.element74.registry.ModSounds;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class HarpoonGunItem extends Item {
    private static final int RELOAD = 50;

    public HarpoonGunItem(Properties properties) {
        super(properties);
    }

    /** Clic derecho: mira. Se dispara con el izquierdo, apuntando o no. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        player.playSound(SoundEvents.SPYGLASS_USE, 1, 1);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        entity.playSound(SoundEvents.SPYGLASS_STOP_USING, 1, 1);
    }

    public static boolean isAiming(LivingEntity entity) {
        return entity.isUsingItem() && entity.getUseItem().getItem() instanceof HarpoonGunItem;
    }

    /** Mano con la que dispararía, o null si el clic izquierdo no es suyo. */
    public static InteractionHand triggerHand(Player player) {
        if (isAiming(player)) return player.getUsedItemHand();
        return player.getMainHandItem().getItem() instanceof HarpoonGunItem ? InteractionHand.MAIN_HAND : null;
    }

    /** En los dos lados: el cliente se adelanta con el retroceso y el servidor lanza el arpón. */
    public static boolean shoot(Player player) {
        InteractionHand hand = triggerHand(player);
        if (hand == null || !player.isAlive() || player.isSpectator()) return false;
        ItemStack stack = player.getItemInHand(hand);
        Item gun = stack.getItem();
        if (player.getCooldowns().isOnCooldown(gun)) return false;
        ItemStack ammo = Ammo.find(player, ModItems.HARPOON);
        boolean free = player.getAbilities().instabuild;
        if (ammo.isEmpty() && !free) {
            Ammo.empty(player, gun, "message.element74.no_harpoons");
            return true;
        }
        if (player instanceof ServerPlayer server) {
            HarpoonEntity harpoon = new HarpoonEntity(ModEntities.HARPOON, player.level());
            harpoon.shootFrom(player, !free);
            player.level().addFreshEntity(harpoon);
            if (!free) ammo.shrink(1);
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            player.level().playSound(null, player.blockPosition(), ModSounds.HARPOON_SHOOT, SoundSource.PLAYERS, 1.2F, 1);
            ImpactPayload.send(server, 0.25F);
        }
        Vec3 kick = player.getLookAngle().scale(-0.25);
        player.push(kick.x, kick.y * 0.5, kick.z);
        ShotPayload.fired(player, ShotPayload.HARPOON, hand);
        player.getCooldowns().addCooldown(gun, RELOAD);
        return true;
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
        return repair.is(ModItems.WOLFRAM_INGOT);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        ItemTooltip.append(lines, "harpoon_gun",
                ItemTooltip.line("harpoon_gun", "aim"),
                ItemTooltip.line("harpoon_gun", "fire"),
                ItemTooltip.line("harpoon_gun", "gas"),
                ItemTooltip.line("harpoon_gun", "spark"));
    }
}
