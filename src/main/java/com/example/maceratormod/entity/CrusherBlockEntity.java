package com.example.maceratormod.entity;

import com.example.maceratormod.item.BatteryItem;
import com.example.maceratormod.block.CrusherBlock;
import com.example.maceratormod.client.CrusherMenu;
import com.example.maceratormod.recipe.CrusherRecipe;
import com.example.maceratormod.init.ModBlockEntities;
import com.example.maceratormod.init.ModItems;
import com.example.maceratormod.init.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.EnergyStorage;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

import java.util.List;
import java.util.Optional;

public class CrusherBlockEntity extends BlockEntity implements MenuProvider, Container {
    private static final int BATTERY_SLOT = 0;
    private static final int INPUT_SLOT = 1;
    private static final int OUTPUT_SLOT = 3;
    private static final int OUTPUT_SLOT_2 = 4;
    private static final int OUTPUT_SLOT_3 = 5;
    private static final int OUTPUT_SLOT_4 = 6;
    private static final int SLOTS = 7;

    // Energy settings
    private static final int ENERGY_CAPACITY = 32000;  // Reduced to fit in short range for ContainerData
    private static final int ENERGY_RECEIVE = 100;
    // Inventory
    private final ItemStackHandler itemHandler = new ItemStackHandler(SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (level != null && !level.isClientSide()) {
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            }
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return switch (slot) {
                case BATTERY_SLOT -> isBattery(stack);
                case INPUT_SLOT -> canProcess(stack);
                case OUTPUT_SLOT, OUTPUT_SLOT_2, OUTPUT_SLOT_3, OUTPUT_SLOT_4 -> false;
                default -> super.isItemValid(slot, stack);
            };
        }
    };
    // Energy
    private final EnergyStorage energyStorage = new EnergyStorage(ENERGY_CAPACITY, ENERGY_RECEIVE, ENERGY_CAPACITY, 0) {
        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            int result = super.receiveEnergy(maxReceive, simulate);
            if (!simulate && result > 0) {
                setChanged();
                if (level != null && !level.isClientSide()) {
                    level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
                }
            }
            return result;
        }

        @Override
        public int extractEnergy(int maxExtract, boolean simulate) {
            int result = super.extractEnergy(maxExtract, simulate);
            if (!simulate && result > 0) {
                setChanged();
                if (level != null && !level.isClientSide()) {
                    level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
                }
            }
            return result;
        }
    };
    private final LazyOptional<IItemHandler> itemHandlerOptional = LazyOptional.of(() -> itemHandler);
    private final LazyOptional<IEnergyStorage> energyStorageOptional = LazyOptional.of(() -> energyStorage);
    // Processing
    private int progress = 0;
    private int maxProgress = 0;
    // Container data for GUI
    protected final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> progress;
                case 1 -> maxProgress;
                case 2 -> energyStorage.getEnergyStored();
                case 3 -> energyStorage.getMaxEnergyStored();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> progress = value;
                case 1 -> maxProgress = value;
            }
        }

        @Override
        public int getCount() {
            return 4;
        }
    };

    public CrusherBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.CRUSHER_BLOCK_ENTITY.get(), pos, blockState);
    }

    public ItemStackHandler getItemHandler() {
        return itemHandler;
    }

    public ContainerData getData() {
        return data;
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        itemHandlerOptional.invalidate();
        energyStorageOptional.invalidate();
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            return itemHandlerOptional.cast();
        } else if (cap == ForgeCapabilities.ENERGY) {
            return energyStorageOptional.cast();
        }
        return super.getCapability(cap);
    }

    public void tick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide()) {
            return;
        }

        // Try to extract energy from battery in slot 0
        transferEnergyFromBattery();

        boolean hasRecipe = hasRecipe();
        boolean wasLit = state.getValue(CrusherBlock.LIT);
        boolean isLit = false;

        if (hasRecipe && hasEnoughEnergy()) {
            progress++;
            energyStorage.extractEnergy(getEnergyConsumption(), false);
            isLit = true;

            if (progress >= maxProgress) {
                craftItem();
                progress = 0;
            }
        } else {
            progress = 0;
        }

        if (wasLit != isLit) {
            level.setBlock(pos, state.setValue(CrusherBlock.LIT, isLit), 3);
        }

        setChanged();
    }

    private boolean hasRecipe() {
        Optional<RecipeHolder<CrusherRecipe>> recipe = getCurrentRecipe();
        if (recipe.isEmpty()) {
            return false;
        }

        List<ItemStack> results = recipe.get().value().getOutputs();
        maxProgress = recipe.get().value().getCookingTime();

        return canInsertMultipleOutputs(results);
    }

    private Optional<RecipeHolder<CrusherRecipe>> getCurrentRecipe() {
        RecipeInput recipeInput = new RecipeInput() {
            @Override
            public ItemStack getItem(int index) {
                return index == 0 ? itemHandler.getStackInSlot(INPUT_SLOT) : ItemStack.EMPTY;
            }

            @Override
            public int size() {
                return 1;
            }
        };

        return level.getRecipeManager().getRecipeFor(ModRecipes.CRUSHER_RECIPE_TYPE.get(), recipeInput, level);
    }
    
    private boolean canInsertMultipleOutputs(List<ItemStack> results) {
        int[] outputSlots = {OUTPUT_SLOT, OUTPUT_SLOT_2, OUTPUT_SLOT_3, OUTPUT_SLOT_4};
        
        for (int i = 0; i < results.size() && i < outputSlots.length; i++) {
            ItemStack result = results.get(i);
            int slot = outputSlots[i];
            ItemStack outputStack = itemHandler.getStackInSlot(slot);
            
            if (!outputStack.isEmpty()) {
                if (!outputStack.is(result.getItem()) || !ItemStack.isSameItemSameComponents(outputStack, result)) {
                    return false;
                }
                if (outputStack.getCount() + result.getCount() > outputStack.getMaxStackSize()) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean hasEnoughEnergy() {
        return energyStorage.getEnergyStored() >= getEnergyConsumption();
    }

    private int getEnergyConsumption() {
        Optional<RecipeHolder<CrusherRecipe>> recipe = getCurrentRecipe();
        return recipe.map(crusherRecipeRecipeHolder -> crusherRecipeRecipeHolder.value().getEnergyConsumption()).orElse(0);
    }

    private void craftItem() {
        Optional<RecipeHolder<CrusherRecipe>> recipe = getCurrentRecipe();
        if (recipe.isEmpty()) {
            return;
        }

        CrusherRecipe crusherRecipe = recipe.get().value();
        List<ItemStack> results = crusherRecipe.getOutputs();
        
        // Process each output
        int[] outputSlots = {OUTPUT_SLOT, OUTPUT_SLOT_2, OUTPUT_SLOT_3, OUTPUT_SLOT_4};
        
        for (int i = 0; i < results.size() && i < outputSlots.length; i++) {
            ItemStack result = results.get(i).copy();
            int slot = outputSlots[i];
            ItemStack outputStack = itemHandler.getStackInSlot(slot);
            
            if (outputStack.isEmpty()) {
                itemHandler.setStackInSlot(slot, result);
            } else if (outputStack.getItem() == result.getItem()) {
                outputStack.grow(result.getCount());
            }
        }
        
        itemHandler.extractItem(INPUT_SLOT, 1, false);
    }

    private boolean canProcess(ItemStack stack) {
        RecipeInput recipeInput = new RecipeInput() {
            @Override
            public ItemStack getItem(int index) {
                return index == 0 ? stack : ItemStack.EMPTY;
            }

            @Override
            public int size() {
                return 1;
            }
        };
        return level.getRecipeManager().getRecipeFor(ModRecipes.CRUSHER_RECIPE_TYPE.get(), recipeInput, level).isPresent();
    }
    
    private boolean isBattery(ItemStack stack) {
        return stack.getItem() == ModItems.BATTERY.get();
    }
    
    private void transferEnergyFromBattery() {
        ItemStack batteryStack = itemHandler.getStackInSlot(BATTERY_SLOT);
        if (!batteryStack.isEmpty() && isBattery(batteryStack)) {
            // Calculate how much energy we can accept
            int energyNeeded = energyStorage.getMaxEnergyStored() - energyStorage.getEnergyStored();
            if (energyNeeded > 0) {
                // Extract energy from battery (max 100 FE per tick)
                int energyToTransfer = Math.min(energyNeeded, 100);
                int extractedEnergy = BatteryItem.extractEnergy(batteryStack, energyToTransfer);
                
                if (extractedEnergy > 0) {
                    // Add energy to crusher's internal storage
                    energyStorage.receiveEnergy(extractedEnergy, false);
                    
                    // If battery is empty, remove it
//                    if (BatteryItem.getEnergyStored(batteryStack) <= 0) {
//                        itemHandler.setStackInSlot(BATTERY_SLOT, ItemStack.EMPTY);
//                    }
                }
            }
        }
    }

    @Override
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        itemHandler.deserializeNBT(registries, tag.getCompound("inventory"));
        energyStorage.deserializeNBT(registries, tag.get("energy"));
        progress = tag.getInt("progress");
        maxProgress = tag.getInt("max_progress");
    }

    @Override
    public void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("inventory", itemHandler.serializeNBT(registries));
        tag.put("energy", energyStorage.serializeNBT(registries));
        tag.putInt("progress", progress);
        tag.putInt("max_progress", maxProgress);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        saveAdditional(tag, registries);
        return tag;
    }

    // MenuProvider implementation
    @Override
    public Component getDisplayName() {
        return Component.translatable("block.maceratormod.crusher");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new CrusherMenu(containerId, playerInventory, this.worldPosition);
    }

    // Container implementation for dropping items
    @Override
    public int getContainerSize() {
        return SLOTS;
    }

    @Override
    public boolean isEmpty() {
        for (int i = 0; i < SLOTS; i++) {
            if (!itemHandler.getStackInSlot(i).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return itemHandler.getStackInSlot(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        return itemHandler.extractItem(slot, amount, false);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack stack = itemHandler.getStackInSlot(slot);
        itemHandler.setStackInSlot(slot, ItemStack.EMPTY);
        return stack;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        itemHandler.setStackInSlot(slot, stack);
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        for (int i = 0; i < SLOTS; i++) {
            itemHandler.setStackInSlot(i, ItemStack.EMPTY);
        }
    }
}