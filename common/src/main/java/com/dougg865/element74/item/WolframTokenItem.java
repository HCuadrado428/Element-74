package com.dougg865.element74.item;

import com.dougg865.element74.Compat;
import com.dougg865.element74.registry.ModSounds;
import com.dougg865.element74.entity.TokenEntity;
import com.dougg865.element74.registry.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class WolframTokenItem extends Item {
    public WolframTokenItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            TokenEntity token = new TokenEntity(ModEntities.TOKEN, level);
            token.tossFrom(player, !player.getAbilities().instabuild);
            level.addFreshEntity(token);
            level.playSound(null, player.blockPosition(), ModSounds.TOKEN_TOSS, SoundSource.PLAYERS, 0.7F, 1);
        }
        Compat.consume(stack, player);
        player.getCooldowns().addCooldown(this, 4);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.element74.wolfram_token").withStyle(ChatFormatting.GRAY));
    }
}
