package com.example.maceratormod.item;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class BatteryItem extends Item {
    private static final int ENERGY_CAPACITY = 10000;
    private static final String ENERGY_TAG = "Energy";
    
    public BatteryItem() {
        super(new Properties().stacksTo(1));
    }
    
    public static int getEnergyStored(ItemStack stack) {
        return stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.EMPTY).copyTag().getInt(ENERGY_TAG);
    }
    
    public static void setEnergyStored(ItemStack stack, int energy) {
        energy = Math.max(0, Math.min(energy, ENERGY_CAPACITY));
        CompoundTag tag = new CompoundTag();
        tag.putInt(ENERGY_TAG, energy);
        stack.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(tag));
        updateCustomModelData(stack);
    }
    
    public static int extractEnergy(ItemStack stack, int maxExtract) {
        int stored = getEnergyStored(stack);
        int extracted = Math.min(stored, maxExtract);
        setEnergyStored(stack, stored - extracted);
        return extracted;
    }
    
    public static int getMaxEnergyStored() {
        return ENERGY_CAPACITY;
    }
    
    public static int getChargeStage(ItemStack stack) {
        int energy = getEnergyStored(stack);
        float ratio = (float) energy / ENERGY_CAPACITY;
        
        // Convert ratio to stages 0-4
        if (ratio <= 0.0f) return 0;
        if (ratio <= 0.25f) return 1;
        if (ratio <= 0.50f) return 2;
        if (ratio <= 0.75f) return 3;
        return 4;
    }
    
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        int energy = getEnergyStored(stack);
        tooltip.add(Component.literal("Energy: " + energy + "/" + ENERGY_CAPACITY + " FE")
                .withStyle(ChatFormatting.GRAY));
        
        if (energy > 0) {
            tooltip.add(Component.literal("Can be used to power machines")
                    .withStyle(ChatFormatting.DARK_GREEN));
        } else {
            tooltip.add(Component.literal("Empty - needs recharging")
                    .withStyle(ChatFormatting.RED));
        }
    }
    
    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true; // Always show durability bar for energy indication
    }
    
    @Override
    public int getBarWidth(ItemStack stack) {
        int energy = getEnergyStored(stack);
        return Math.round(13.0f * energy / ENERGY_CAPACITY);
    }
    
    @Override
    public int getBarColor(ItemStack stack) {
        int energy = getEnergyStored(stack);
        float ratio = (float) energy / ENERGY_CAPACITY;
        
        if (ratio > 0.6f) {
            return 0x00FF00; // Green
        } else if (ratio > 0.3f) {
            return 0xFFFF00; // Yellow
        } else {
            return 0xFF0000; // Red
        }
    }
    
    public static void updateCustomModelData(ItemStack stack) {
        int stage = getChargeStage(stack);
        stack.set(net.minecraft.core.component.DataComponents.CUSTOM_MODEL_DATA, 
                  new net.minecraft.world.item.component.CustomModelData(stage));
    }
}