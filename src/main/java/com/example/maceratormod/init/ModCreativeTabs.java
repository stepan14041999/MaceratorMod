package com.example.maceratormod.init;

import com.example.maceratormod.item.BatteryItem;
import com.example.maceratormod.MaceratorMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MaceratorMod.MODID);

    public static final RegistryObject<CreativeModeTab> MACERATOR_TAB =
        CREATIVE_MODE_TABS.register("macerator_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.maceratormod.macerator_tab"))
            .withTabsBefore(CreativeModeTabs.BUILDING_BLOCKS)
            .icon(() -> ModItems.CRUSHER_BLOCK_ITEM.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(ModItems.CRUSHER_BLOCK_ITEM.get());
                
                // Add empty battery
                output.accept(ModItems.BATTERY.get());
                
                // Add charged battery
                ItemStack chargedBattery = new ItemStack(ModItems.BATTERY.get());
                BatteryItem.setEnergyStored(chargedBattery, BatteryItem.getMaxEnergyStored());
                BatteryItem.updateCustomModelData(chargedBattery);
                output.accept(chargedBattery);
            }).build());
}