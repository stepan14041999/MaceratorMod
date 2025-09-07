package com.example.maceratormod.init;

import com.example.maceratormod.MaceratorMod;
import com.example.maceratormod.recipe.CrusherRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModRecipes {
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = 
        DeferredRegister.create(ForgeRegistries.RECIPE_TYPES, MaceratorMod.MODID);
    
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = 
        DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, MaceratorMod.MODID);
    
    public static final RegistryObject<RecipeType<CrusherRecipe>> CRUSHER_RECIPE_TYPE = 
        RECIPE_TYPES.register("crushing",
            () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return "crushing";
                }
            });
    
    public static final RegistryObject<RecipeSerializer<CrusherRecipe>> CRUSHER_RECIPE_SERIALIZER = 
        RECIPE_SERIALIZERS.register("crushing", CrusherRecipe.Serializer::new);
}