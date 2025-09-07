package com.example.maceratormod.datagen;

import com.example.maceratormod.MaceratorMod;
import com.example.maceratormod.init.ModBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraftforge.common.data.BlockTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

public class ModBlockTagsProvider extends BlockTagsProvider {

    public ModBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, MaceratorMod.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        // Add crusher block to mineable with pickaxe tag
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(ModBlocks.CRUSHER_BLOCK.get());

        // Add crusher block to needs stone tool tag (requires stone pickaxe or better)
        this.tag(BlockTags.NEEDS_STONE_TOOL)
                .add(ModBlocks.CRUSHER_BLOCK.get());
    }
}