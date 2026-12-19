package com.dougg865.element74.item;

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

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        ItemStack ammo = Ammo.find(player, ModItems.HARPOON);
        boolean free = player.getAbilities().instabuild;
        if (ammo.isEmpty() && !free) {
            Ammo.empty(player, this, "message.element74.no_harpoons");
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide) {
            HarpoonEntity harpoon = new HarpoonEntity(ModEntities.HARPOON, level);
            harpoon.shootFrom(player, !free);
            level.addFreshEntity(harpoon);
            if (!free) ammo.shrink(1);
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            level.playSound(null, player.blockPosition(), ModSounds.HARPOON_SHOOT, SoundSource.PLAYERS, 1.2F, 1);
            if (player instanceof ServerPlayer server) ImpactPayload.send(server, 0.25F);
        }
        Vec3 kick = player.getLookAngle().scale(-0.25);
        player.push(kick.x, kick.y * 0.5, kick.z);
        ShotPayload.fired(player, ShotPayload.HARPOON, hand);
        player.getCooldowns().addCooldown(this, RELOAD);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
        return repair.is(ModItems.WOLFRAM_INGOT);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        ItemTooltip.append(lines, "harpoon_gun",
                ItemTooltip.line("harpoon_gun", "fire"),
                ItemTooltip.line("harpoon_gun", "gas"),
                ItemTooltip.line("harpoon_gun", "spark"));
    }
}
