package com.example.maceratormod.recipe;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CrusherRecipeBuilder implements RecipeBuilder {
    private final Ingredient input;
    private final List<ItemStack> results;
    private final int cookingTime;
    private final int energyConsumption;
    private final Map<String, Criterion<?>> criteria = new LinkedHashMap<>();
    private final RecipeCategory category;
    
    private CrusherRecipeBuilder(Ingredient input, RecipeCategory category, List<ItemStack> results, int cookingTime, int energyConsumption) {
        this.input = input;
        this.category = category;
        this.results = results;
        this.cookingTime = cookingTime;
        this.energyConsumption = energyConsumption;
    }
    
    public static CrusherRecipeBuilder crusher(Ingredient input, RecipeCategory category, ItemLike result, int count, int cookingTime, int energyConsumption) {
        return new CrusherRecipeBuilder(input, category, List.of(new ItemStack(result, count)), cookingTime, energyConsumption);
    }
    
    public static CrusherRecipeBuilder crusher(Ingredient input, RecipeCategory category, ItemLike result, int cookingTime) {
        return crusher(input, category, result, 1, cookingTime, 1000); // Default energy consumption
    }
    
    public static CrusherRecipeBuilder crusherMultiple(Ingredient input, RecipeCategory category, List<ItemStack> results, int cookingTime, int energyConsumption) {
        return new CrusherRecipeBuilder(input, category, results, cookingTime, energyConsumption);
    }
    
    @Override
    public RecipeBuilder unlockedBy(String criterionName, Criterion<?> criterion) {
        this.criteria.put(criterionName, criterion);
        return this;
    }
    
    @Override
    public RecipeBuilder group(@Nullable String groupName) {
        return this;
    }
    
    @Override
    public Item getResult() {
        return this.results.isEmpty() ? null : this.results.get(0).getItem();
    }
    
    @Override
    public void save(RecipeOutput recipeOutput, ResourceLocation id) {
        this.ensureValid(id);
        
        Advancement.Builder builder = recipeOutput.advancement()
                .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(id))
                .rewards(AdvancementRewards.Builder.recipe(id))
                .requirements(AdvancementRequirements.Strategy.OR);
                
        this.criteria.forEach(builder::addCriterion);
        
        CrusherRecipe recipe = new CrusherRecipe(this.input, this.results, this.cookingTime, this.energyConsumption);
        recipeOutput.accept(id, recipe, builder.build(id.withPrefix("recipes/" + this.category.getFolderName() + "/")));
    }
    
    private void ensureValid(ResourceLocation id) {
        if (this.criteria.isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + id);
        }
    }
}