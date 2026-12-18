package com.dougg865.element74.item;

import com.dougg865.element74.registry.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.Level;

/** Peto y mochila se enganchan; el peto propulsor, él solo, se separa y deja la mochila en la mesa. */
public class JetChestplateRecipe extends CustomRecipe {
    public static final RecipeSerializer<JetChestplateRecipe> SERIALIZER = new SimpleCraftingRecipeSerializer<>(JetChestplateRecipe::new);

    public JetChestplateRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        boolean chestplate = !find(input, ModItems.WOLFRAM_CHESTPLATE).isEmpty();
        boolean jetpack = !find(input, ModItems.JETPACK).isEmpty();
        boolean joined = !find(input, ModItems.WOLFRAM_JET_CHESTPLATE).isEmpty();
        return input.ingredientCount() == 2 && chestplate && jetpack || input.ingredientCount() == 1 && joined;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack joined = find(input, ModItems.WOLFRAM_JET_CHESTPLATE);
        return joined.isEmpty() ? JetChestplateItem.join(find(input, ModItems.WOLFRAM_CHESTPLATE), find(input, ModItems.JETPACK)) : JetChestplateItem.chestplate(joined);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> left = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        for (int i = 0; i < left.size(); i++) {
            if (input.getItem(i).is(ModItems.WOLFRAM_JET_CHESTPLATE)) left.set(i, JetChestplateItem.jetpack(input.getItem(i)));
        }
        return left;
    }

    private static ItemStack find(CraftingInput input, Item item) {
        for (ItemStack stack : input.items()) if (stack.is(item)) return stack;
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SERIALIZER;
    }
}
