package com.example.maceratormod.compat;

import com.example.maceratormod.client.CrusherScreen;
import com.example.maceratormod.recipe.CrusherRecipe;
import com.example.maceratormod.MaceratorMod;
import com.example.maceratormod.init.ModBlocks;
import com.example.maceratormod.init.ModRecipes;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

import java.util.List;

@JeiPlugin
public class JEIPlugin implements IModPlugin {
    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(MaceratorMod.MODID, "jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new CrusherRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        RecipeManager rm = Minecraft.getInstance().level.getRecipeManager();
        List<CrusherRecipe> recipes = rm.getAllRecipesFor(ModRecipes.CRUSHER_RECIPE_TYPE.get())
                .stream()
                .map(RecipeHolder::value)
                .toList();
        
        registration.addRecipes(CrusherRecipeCategory.CRUSHER_TYPE, recipes);
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addRecipeClickArea(
                CrusherScreen.class, 67, 36, 34, 13,
                CrusherRecipeCategory.CRUSHER_TYPE
        );
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.CRUSHER_BLOCK.get()), CrusherRecipeCategory.CRUSHER_TYPE);
    }
}