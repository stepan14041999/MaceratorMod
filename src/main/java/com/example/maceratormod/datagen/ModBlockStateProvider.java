package com.example.maceratormod.datagen;

import com.example.maceratormod.MaceratorMod;
import com.example.maceratormod.block.CrusherBlock;
import com.example.maceratormod.init.ModBlocks;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.client.model.generators.ConfiguredModel;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;

public class ModBlockStateProvider extends BlockStateProvider {

    public ModBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, MaceratorMod.MODID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        // Crusher block with facing and lit states
        crusherBlock(ModBlocks.CRUSHER_BLOCK.get(), "crusher");
    }

    private void crusherBlock(Block block, String name) {
        // Create models for off and on states
        ModelFile crusherOff = models().orientable(name,
                modLoc("block/" + name + "_side"),
                modLoc("block/" + name + "_front"),
                modLoc("block/" + name + "_side"));

        ModelFile crusherOn = models().orientable(name + "_on",
                modLoc("block/" + name + "_side"),
                modLoc("block/" + name + "_front_on"),
                modLoc("block/" + name + "_side"));

        // Create blockstate with facing and lit properties
        getVariantBuilder(block)
                .forAllStates(state -> {
                    ModelFile model = state.getValue(CrusherBlock.LIT) ? crusherOn : crusherOff;
                    int yRot = switch (state.getValue(CrusherBlock.FACING)) {
                        case NORTH -> 0;
                        case EAST -> 90;
                        case SOUTH -> 180;
                        case WEST -> 270;
                        default -> 0;
                    };
                    return ConfiguredModel.builder()
                            .modelFile(model)
                            .rotationY(yRot)
                            .build();
                });
    }
}