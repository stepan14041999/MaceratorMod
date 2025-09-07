package com.example.maceratormod.client;

import com.example.maceratormod.entity.CrusherBlockEntity;
import com.example.maceratormod.init.ModBlocks;
import com.example.maceratormod.init.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;

public class CrusherMenu extends AbstractContainerMenu {
    // CREDIT GOES TO: diesieben07 | https://github.com/diesieben07/SevenCommons
    // must assign a slot number to each of the slots used by the GUI.
    // For this container, we can see both the tile inventory's slots as well as the player inventory slots and the hotbar.
    // Each time we add a Slot to the container, it automatically increases the slotIndex, which means
    //  0 - 6 = TileInventory slots (energy, input and output)
    //  7 - 33 = player inventory slots (which map to the InventoryPlayer slot numbers 9 - 35)
    //  34 - 42 = hotbar slots (which will map to the InventoryPlayer slot numbers 0 - 8)
    private static final int TE_INVENTORY_SLOT_COUNT = 7;  // must be the number of slots you have!
    private static final int TE_INVENTORY_FIRST_SLOT_INDEX = 0;
    private static final int HOTBAR_SLOT_COUNT = 9;
    private static final int PLAYER_INVENTORY_ROW_COUNT = 3;
    private static final int PLAYER_INVENTORY_COLUMN_COUNT = 9;
    private static final int PLAYER_INVENTORY_SLOT_COUNT = PLAYER_INVENTORY_COLUMN_COUNT * PLAYER_INVENTORY_ROW_COUNT;
    private static final int VANILLA_SLOT_COUNT = HOTBAR_SLOT_COUNT + PLAYER_INVENTORY_SLOT_COUNT;
    private static final int VANILLA_FIRST_SLOT_INDEX = TE_INVENTORY_FIRST_SLOT_INDEX + TE_INVENTORY_SLOT_COUNT;

    public final CrusherBlockEntity blockEntity;

    private final Level level;
    private final ContainerData data;

    public CrusherMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, extraData != null ? extraData.readBlockPos() : BlockPos.ZERO);
    }

    public CrusherMenu(int containerId, Inventory playerInventory, BlockPos pos) {
        super(ModMenus.CRUSHER_MENU.get(), containerId);
        System.out.println("[DEBUG_LOG] CrusherMenu constructor 2 called with containerId: " + containerId + ", pos: " + pos);
        this.level = playerInventory.player.level();
        this.blockEntity = (CrusherBlockEntity) this.level.getBlockEntity(pos);
        this.data = blockEntity != null ? blockEntity.getData() : new SimpleContainerData(4);

        checkContainerSize(playerInventory, 7);

        // Add tile entity slots first (indices 0-6)
        if (blockEntity != null) {
            IItemHandler itemHandler = blockEntity.getItemHandler();

            // Energy slot
            this.addSlot(new SlotItemHandler(itemHandler, 0, 8, 53));

            // Input slot
            this.addSlot(new SlotItemHandler(itemHandler, 1, 44, 17));

            // Catalyst slot
            this.addSlot(new SlotItemHandler(itemHandler, 2, 44, 53));

            // Output slots arranged in 2x2 grid
            this.addSlot(new SlotItemHandler(itemHandler, 3, 107, 26) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false; // Output slot, no placing allowed
                }
            });
            this.addSlot(new SlotItemHandler(itemHandler, 4, 125, 26) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false; // Output slot, no placing allowed
                }
            });
            this.addSlot(new SlotItemHandler(itemHandler, 5, 107, 44) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false; // Output slot, no placing allowed
                }
            });
            this.addSlot(new SlotItemHandler(itemHandler, 6, 125, 44) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false; // Output slot, no placing allowed
                }
            });
        } else {
            // Add dummy slots to maintain consistent slot count when blockEntity is null
            ItemStackHandler dummyHandler = new ItemStackHandler(7);
            this.addSlot(new SlotItemHandler(dummyHandler, 0, 8, 53));
            this.addSlot(new SlotItemHandler(dummyHandler, 1, 44, 17));
            this.addSlot(new SlotItemHandler(dummyHandler, 2, 44, 53));
            this.addSlot(new SlotItemHandler(dummyHandler, 3, 107, 26) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
            this.addSlot(new SlotItemHandler(dummyHandler, 4, 125, 26) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
            this.addSlot(new SlotItemHandler(dummyHandler, 5, 107, 44) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
            this.addSlot(new SlotItemHandler(dummyHandler, 6, 125, 44) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        }

        // Add player inventory slots (indices 7-42)
        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);

        addDataSlots(this.data);
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int i = 0; i < 3; ++i) {
            for (int l = 0; l < 9; ++l) {
                this.addSlot(new Slot(playerInventory, l + i * 9 + 9, 8 + l * 18, 84 + i * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int i = 0; i < 9; ++i) {
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 142));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player playerIn, int index) {
        Slot sourceSlot = slots.get(index);
        if (sourceSlot == null || !sourceSlot.hasItem()) {
            return ItemStack.EMPTY;  //EMPTY_ITEM
        }
        ItemStack sourceStack = sourceSlot.getItem();
        ItemStack copyOfSourceStack = sourceStack.copy();

        // Check if the slot clicked is one of the tile entity slots
        if (index < TE_INVENTORY_FIRST_SLOT_INDEX + TE_INVENTORY_SLOT_COUNT) {
            // This is a TE slot so merge the stack into the players inventory
            if (!moveItemStackTo(sourceStack, VANILLA_FIRST_SLOT_INDEX, VANILLA_FIRST_SLOT_INDEX + VANILLA_SLOT_COUNT, false)) {
                return ItemStack.EMPTY;
            }
        } else if (index < VANILLA_FIRST_SLOT_INDEX + VANILLA_SLOT_COUNT) {
            // This is a vanilla container slot so merge the stack into the tile inventory
            if (!moveItemStackTo(sourceStack, TE_INVENTORY_FIRST_SLOT_INDEX, TE_INVENTORY_FIRST_SLOT_INDEX
                    + TE_INVENTORY_SLOT_COUNT, false)) {
                return ItemStack.EMPTY;  // EMPTY_ITEM
            }
        } else {
            System.out.println("Invalid slotIndex:" + index);
            return ItemStack.EMPTY;
        }
        // If stack size == 0 (the entire stack was moved) set slot contents to null
        if (sourceStack.getCount() == 0) {
            sourceSlot.set(ItemStack.EMPTY);
        } else {
            sourceSlot.setChanged();
        }
        sourceSlot.onTake(playerIn, sourceStack);
        return copyOfSourceStack;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()),
                player, ModBlocks.CRUSHER_BLOCK.get());
    }

    public boolean isCrafting() {
        return data.get(0) > 0;
    }

    public int getScaledProgress() {
        int progress = this.data.get(0);
        int maxProgress = this.data.get(1);
        int progressArrowSize = 16; // This is the height in pixels of your arrow

        return maxProgress != 0 && progress != 0 ? progress * progressArrowSize / maxProgress : 0;
    }

    public int getScaledEnergy() {
        int energy = this.data.get(2);
        int maxEnergy = this.data.get(3);
        int energyBarSize = 42; // Height of energy bar in pixels

        return maxEnergy != 0 ? energy * energyBarSize / maxEnergy : 0;
    }

    public int getEnergyStored() {
        return this.data.get(2);
    }

    public int getMaxEnergy() {
        return this.data.get(3);
    }
}