package com.example.maceratormod.recipe;

import com.example.maceratormod.init.ModRecipes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

import java.util.List;

public class CrusherRecipe implements Recipe<RecipeInput> {
    private final Ingredient input;
    private final List<ItemStack> outputs;
    private final int cookingTime;
    private final int energyConsumption;

    public CrusherRecipe(Ingredient input, List<ItemStack> outputs, int cookingTime, int energyConsumption) {
        this.input = input;
        this.outputs = outputs;
        this.cookingTime = cookingTime;
        this.energyConsumption = energyConsumption;
    }
    
    // Constructor for single output (backward compatibility)
    public CrusherRecipe(Ingredient input, ItemStack output, int cookingTime, int energyConsumption) {
        this.input = input;
        this.outputs = List.of(output);
        this.cookingTime = cookingTime;
        this.energyConsumption = energyConsumption;
    }

    @Override
    public boolean matches(RecipeInput container, Level level) {
        if (level.isClientSide()) {
            return false;
        }
        return input.test(container.getItem(0));
    }

    @Override
    public ItemStack assemble(RecipeInput container, HolderLookup.Provider registries) {
        return outputs.isEmpty() ? ItemStack.EMPTY : outputs.get(0).copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return outputs.isEmpty() ? ItemStack.EMPTY : outputs.get(0);
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.CRUSHER_RECIPE_TYPE.get();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.CRUSHER_RECIPE_SERIALIZER.get();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> ingredients = NonNullList.create();
        ingredients.add(input);
        return ingredients;
    }

    public Ingredient getInput() {
        return input;
    }

    public ItemStack getOutput() {
        return outputs.isEmpty() ? ItemStack.EMPTY : outputs.get(0);
    }
    
    public List<ItemStack> getOutputs() {
        return outputs;
    }

    public int getCookingTime() {
        return cookingTime;
    }

    public int getEnergyConsumption() {
        return energyConsumption;
    }

    public static class Serializer implements RecipeSerializer<CrusherRecipe> {
        public static final MapCodec<CrusherRecipe> CODEC = RecordCodecBuilder.mapCodec(instance ->
                instance.group(
                        Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(CrusherRecipe::getInput),
                        ItemStack.CODEC.listOf().fieldOf("results").forGetter(CrusherRecipe::getOutputs),
                        Codec.INT.fieldOf("cookingtime").forGetter(CrusherRecipe::getCookingTime),
                        Codec.INT.fieldOf("energy").forGetter(CrusherRecipe::getEnergyConsumption)
                ).apply(instance, CrusherRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, CrusherRecipe> STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, CrusherRecipe::getInput,
                ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list()), CrusherRecipe::getOutputs,
                ByteBufCodecs.VAR_INT, CrusherRecipe::getCookingTime,
                ByteBufCodecs.VAR_INT, CrusherRecipe::getEnergyConsumption,
                CrusherRecipe::new);

        @Override
        public MapCodec<CrusherRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, CrusherRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}