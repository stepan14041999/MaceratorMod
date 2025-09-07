package com.example.maceratormod.compat;

import com.example.maceratormod.recipe.CrusherRecipe;
import com.example.maceratormod.MaceratorMod;
import com.example.maceratormod.init.ModBlocks;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class CrusherRecipeCategory implements IRecipeCategory<CrusherRecipe> {
    public static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(MaceratorMod.MODID, "crushing");
    public static final RecipeType<CrusherRecipe> CRUSHER_TYPE = new RecipeType<>(UID, CrusherRecipe.class);
    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(MaceratorMod.MODID, "textures/gui/jei_handler.png");

    private final IDrawable slot;
    private final IDrawable progress;
    private final IDrawable icon;

    public CrusherRecipeCategory(IGuiHelper helper) {
        this.slot = helper.createDrawable(TEXTURE, 0, 96, 18, 18);
        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(ModBlocks.CRUSHER_BLOCK.get()));

        progress = helper.createAnimatedDrawable(
                helper.createDrawable(
                        TEXTURE,
                        239,
                        128,
                        16,
                        16
                ),
                10,
                IDrawableAnimated.StartDirection.LEFT,
                false
        );
    }

    @Override
    public RecipeType<CrusherRecipe> getRecipeType() {
        return CRUSHER_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.category.maceratormod.crusher");
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public int getWidth() {
        return 176;
    }

    @Override
    public int getHeight() {
        return 85;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, CrusherRecipe recipe, IFocusGroup focuses) {
        // Input slot
        builder.addSlot(RecipeIngredientRole.INPUT, 36, 34)
                .addIngredients(recipe.getInput());

        // Output slots - handle multiple outputs
        List<ItemStack> outputs = recipe.getOutputs();
        int[][] outputPositions = {
                {88, 25},   // First output (main position)
                {106, 25},  // Second output (to the right)
                {88, 43},   // Third output (below first)
                {106, 43}   // Fourth output (below second)
        };

        for (int i = 0; i < outputs.size() && i < outputPositions.length; i++) {
            int[] pos = outputPositions[i];
            builder.addSlot(RecipeIngredientRole.OUTPUT, pos[0], pos[1])
                    .addItemStack(outputs.get(i));
        }
    }

    @Override
    public void draw(CrusherRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        // Draw processing time if available
        if (recipe.getCookingTime() > 0) {
            String timeText = recipe.getCookingTime() + " t";
            guiGraphics.drawString(net.minecraft.client.Minecraft.getInstance().font, timeText, 
                getWidth() - net.minecraft.client.Minecraft.getInstance().font.width(timeText) - 3, 5, 0xFF808080, false);
        }
        
        // Draw energy consumption if available
        if (recipe.getEnergyConsumption() > 0) {
            String energyText = recipe.getEnergyConsumption() + " FE/t";
            guiGraphics.drawString(net.minecraft.client.Minecraft.getInstance().font, energyText, 
                getWidth() - net.minecraft.client.Minecraft.getInstance().font.width(energyText) - 3, 15, 0xFF808080, false);
        }

        slot.draw(guiGraphics, 35, 33);
        slot.draw(guiGraphics, 87, 24);
        slot.draw(guiGraphics, 105, 24);
        slot.draw(guiGraphics, 87, 42);
        slot.draw(guiGraphics, 105, 42);
        progress.draw(guiGraphics, 62, 35);
    }
}