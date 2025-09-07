package com.example.maceratormod.datagen;

import com.example.maceratormod.MaceratorMod;
import com.example.maceratormod.init.ModBlocks;
import com.example.maceratormod.recipe.CrusherRecipeBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends RecipeProvider {

    public ModRecipeProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(packOutput, lookupProvider);
    }

    @Override
    protected void buildRecipes(RecipeOutput recipeOutput) {
        // Crusher block recipe
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.CRUSHER_BLOCK.get())
                .pattern("SSS")
                .pattern("SFS")
                .pattern("SSS")
                .define('S', Blocks.COBBLESTONE)
                .define('F', Items.FURNACE)
                .unlockedBy("has_cobblestone", has(Blocks.COBBLESTONE))
                .unlockedBy("has_furnace", has(Items.FURNACE))
                .save(recipeOutput);

        // Crusher recipes
        // Gold Ore -> 4 Gold Ingots
        CrusherRecipeBuilder.crusher(Ingredient.of(Items.GOLD_ORE), RecipeCategory.MISC, Items.GOLD_INGOT, 4, 200, 2000)
                .unlockedBy("has_gold_ore", has(Items.GOLD_ORE))
                .save(recipeOutput, MaceratorMod.MODID + ":gold_ingot_from_crushing_gold_ore");

        // Iron Ore -> 4 Iron Ingots + 1 Copper Ingot
        List<ItemStack> ironOreResults = List.of(
                new ItemStack(Items.IRON_INGOT, 4),
                new ItemStack(Items.COPPER_INGOT, 1)
        );
        CrusherRecipeBuilder.crusherMultiple(Ingredient.of(Items.IRON_ORE), RecipeCategory.MISC, ironOreResults, 200, 2000)
                .unlockedBy("has_iron_ore", has(Items.IRON_ORE))
                .save(recipeOutput, MaceratorMod.MODID + ":iron_ingot_from_crushing_iron_ore");
    }
}