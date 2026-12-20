package com.dougg865.element74.item;

import com.dougg865.element74.registry.ModItems;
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
        if (!level.isClientSide) toss(player);
        stack.consume(1, player);
        player.getCooldowns().addCooldown(this, 4);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static void toss(Player player) {
        TokenEntity token = new TokenEntity(ModEntities.TOKEN, player.level());
        token.tossFrom(player, !player.getAbilities().instabuild);
        player.level().addFreshEntity(token);
        player.level().playSound(null, player.blockPosition(), ModSounds.TOKEN_TOSS, SoundSource.PLAYERS, 0.7F, 1);
    }

    /** Con la pistola de clavos en la mano: una de las que lleve encima. */
    static boolean tossFromInventory(Player player) {
        if (player.getCooldowns().isOnCooldown(ModItems.WOLFRAM_TOKEN)) return false;
        ItemStack tokens = Ammo.find(player, ModItems.WOLFRAM_TOKEN);
        if (tokens.isEmpty() && !player.getAbilities().instabuild) {
            Ammo.empty(player, ModItems.WOLFRAM_TOKEN, "message.element74.no_tokens");
            return true;
        }
        if (!player.level().isClientSide) {
            toss(player);
            tokens.consume(1, player);
        }
        player.getCooldowns().addCooldown(ModItems.WOLFRAM_TOKEN, 4);
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.element74.wolfram_token").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("tooltip.element74.wolfram_token.gun").withStyle(ChatFormatting.GRAY));
    }
}
