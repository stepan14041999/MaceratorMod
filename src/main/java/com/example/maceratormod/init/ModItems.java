package com.example.maceratormod.init;

import com.example.maceratormod.item.BatteryItem;
import com.example.maceratormod.MaceratorMod;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MaceratorMod.MODID);
    
    public static final RegistryObject<Item> CRUSHER_BLOCK_ITEM = ITEMS.register("crusher",
        () -> new BlockItem(ModBlocks.CRUSHER_BLOCK.get(), new Item.Properties()));
    
    public static final RegistryObject<Item> BATTERY = ITEMS.register("battery",
        () -> new BatteryItem());
}