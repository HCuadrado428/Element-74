package com.dougg865.element74.item;

import java.util.function.Consumer;
import net.minecraft.world.item.component.TooltipDisplay;
import com.dougg865.element74.registry.ModSounds;
import com.dougg865.element74.entity.TokenEntity;
import com.dougg865.element74.registry.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;


public class WolframTokenItem extends Item {
    public WolframTokenItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            TokenEntity token = new TokenEntity(ModEntities.TOKEN, level);
            token.tossFrom(player, !player.getAbilities().instabuild);
            level.addFreshEntity(token);
            level.playSound(null, player.blockPosition(), ModSounds.TOKEN_TOSS, SoundSource.PLAYERS, 0.7F, 1);
        }
        stack.consume(1, player);
        player.getCooldowns().addCooldown(new ItemStack(this), 4);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        lines.accept(Component.translatable("tooltip.element74.wolfram_token").withStyle(ChatFormatting.GRAY));
    }
}
