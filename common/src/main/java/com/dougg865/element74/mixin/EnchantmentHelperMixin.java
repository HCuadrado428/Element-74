package com.dougg865.element74.mixin;

import com.dougg865.element74.registry.ModEnchantment;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/** La mesa solo mira la categoría del encantamiento, y no hay una para cada arma: se quitan los que no le tocan. */
@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {
    @Inject(method = "getAvailableEnchantmentResults", at = @At("RETURN"))
    private static void element74$onlyItsItem(int power, ItemStack stack, boolean treasure, CallbackInfoReturnable<List<EnchantmentInstance>> cir) {
        if (!stack.is(Items.BOOK)) cir.getReturnValue().removeIf(e -> e.enchantment instanceof ModEnchantment && !e.enchantment.canEnchant(stack));
    }
}
