package com.dougg865.element74.item;

import java.util.function.Consumer;
import net.minecraft.world.item.component.TooltipDisplay;
import com.dougg865.element74.registry.ModSounds;
import com.dougg865.element74.entity.NailEntity;
import com.dougg865.element74.registry.ModEntities;
import com.dougg865.element74.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;


public class NailGunItem extends Item {
    /** El juego repite el clic cada 4 ticks al mantenerlo: salen 5 clavos por segundo sin frenar al jugador. */
    private static final int COOLDOWN = 3;

    public NailGunItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        ItemStack ammo = Ammo.find(player, ModItems.NAIL);
        boolean free = player.getAbilities().instabuild;
        if (ammo.isEmpty() && !free) {
            Ammo.empty(player, this, "message.element74.no_nails");
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide()) {
            NailEntity nail = new NailEntity(ModEntities.NAIL, level);
            nail.applyEnchantments(stack);
            nail.shootFrom(player, !free);
            level.addFreshEntity(nail);
            if (!free) ammo.shrink(1);
            stack.hurtAndBreak(1, player, hand);
            level.playSound(null, player.blockPosition(), ModSounds.NAIL_SHOOT, SoundSource.PLAYERS, 0.6F, 0.95F + level.random.nextFloat() * 0.1F);
        }
        player.getCooldowns().addCooldown(new ItemStack(this), COOLDOWN);
        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        ItemTooltip.append(lines, "nail_gun",
                ItemTooltip.line("nail_gun", "fire"),
                ItemTooltip.line("nail_gun", "pin"));
    }
}
