package com.example.maceratormod.datagen;

import com.example.maceratormod.MaceratorMod;
import com.example.maceratormod.init.ModBlocks;
import com.example.maceratormod.init.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.LanguageProvider;

public class ModLanguageProvider extends LanguageProvider {

    public ModLanguageProvider(PackOutput output, String locale) {
        super(output, MaceratorMod.MODID, locale);
    }

    @Override
    protected void addTranslations() {
        // Block translations
        add(ModBlocks.CRUSHER_BLOCK.get(), "Crusher");

        // Item translations
        add(ModItems.BATTERY.get(), "Battery");

        // Container/GUI translations
        add("container.maceratormod.crusher", "Crusher");

        // Recipe category
        add("jei.category.maceratormod.crusher", "Crushing");

        // Creative tab
        add("itemGroup.maceratormod.macerator_tab", "Macerator Mod");
    }
}