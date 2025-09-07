package com.example.maceratormod.datagen;

import com.example.maceratormod.MaceratorMod;
import com.example.maceratormod.init.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.model.generators.ItemModelBuilder;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.RegistryObject;

public class ModItemModelProvider extends ItemModelProvider {

    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, MaceratorMod.MODID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        // Crusher block item - uses the block model
        withExistingParent(ModItems.CRUSHER_BLOCK_ITEM.getId().getPath(),
                modLoc("block/crusher"));
                
        // Battery item with charge-based textures
        generateBatteryModels();
    }
    
    private void generateBatteryModels() {
        // Generate individual battery stage models first
        for (int stage = 0; stage < 5; stage++) {
            withExistingParent("battery_" + stage, "item/generated")
                    .texture("layer0", "maceratormod:item/xp_crystal_" + stage);
        }
        
        // Generate main battery model with overrides
        ItemModelBuilder batteryModel = withExistingParent("battery", "item/generated")
                .texture("layer0", "maceratormod:item/xp_crystal_0");
                
        // Add overrides for different charge stages
        for (int stage = 0; stage < 5; stage++) {
            batteryModel.override()
                    .predicate(ResourceLocation.fromNamespaceAndPath("minecraft", "custom_model_data"), stage)
                    .model(getExistingFile(modLoc("item/battery_" + stage)));
        }
    }

    private ItemModelBuilder simpleItem(RegistryObject<Item> item) {
        return withExistingParent(item.getId().getPath(),
                ResourceLocation.fromNamespaceAndPath("minecraft", "item/generated")).texture("layer0",
                ResourceLocation.fromNamespaceAndPath(MaceratorMod.MODID, "item/" + item.getId().getPath()));
    }

    private ItemModelBuilder handheldItem(RegistryObject<Item> item) {
        return withExistingParent(item.getId().getPath(),
                ResourceLocation.fromNamespaceAndPath("minecraft", "item/handheld")).texture("layer0",
                ResourceLocation.fromNamespaceAndPath(MaceratorMod.MODID, "item/" + item.getId().getPath()));
    }

    private ItemModelBuilder complexBlock(RegistryObject<Item> item) {
        return withExistingParent(item.getId().getPath(), ResourceLocation.fromNamespaceAndPath(MaceratorMod.MODID,
                "block/" + item.getId().getPath()));
    }
}