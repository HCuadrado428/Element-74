package com.dougg865.element74.item;

import com.dougg865.element74.network.ShotPayload;
import com.dougg865.element74.registry.ModSounds;
import com.dougg865.element74.entity.NailEntity;
import com.dougg865.element74.registry.ModEntities;
import com.dougg865.element74.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class NailGunItem extends Item {
    /** El juego repite el clic cada 4 ticks al mantenerlo: salen 5 clavos por segundo sin frenar al jugador. */
    private static final int COOLDOWN = 3;

    public NailGunItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        ItemStack ammo = Ammo.find(player, ModItems.NAIL);
        boolean free = player.getAbilities().instabuild;
        if (ammo.isEmpty() && !free) {
            Ammo.empty(player, this, "message.element74.no_nails");
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide) {
            NailEntity nail = new NailEntity(ModEntities.NAIL, level);
            nail.applyEnchantments(stack);
            nail.shootFrom(player, !free);
            level.addFreshEntity(nail);
            if (!free) ammo.shrink(1);
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            level.playSound(null, player.blockPosition(), ModSounds.NAIL_SHOOT, SoundSource.PLAYERS, 0.6F, 0.95F + level.random.nextFloat() * 0.1F);
        }
        ShotPayload.fired(player, ShotPayload.NAIL, hand);
        player.getCooldowns().addCooldown(this, COOLDOWN);
        return InteractionResultHolder.consume(stack);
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
        ItemTooltip.append(lines, "nail_gun",
                ItemTooltip.line("nail_gun", "fire"),
                ItemTooltip.line("nail_gun", "token"),
                ItemTooltip.line("nail_gun", "pin"));
    }
}
