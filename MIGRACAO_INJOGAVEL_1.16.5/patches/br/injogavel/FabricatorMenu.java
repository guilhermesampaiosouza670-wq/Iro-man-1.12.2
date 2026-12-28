package br.injogavel;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class FabricatorMenu extends Container {
    public static final int INPUT_SLOTS = 13;
    private final PlayerEntity player;
    private final Inventory input = new Inventory(INPUT_SLOTS);
    private final Inventory result = new Inventory(1);
    private final BlockPos position;
    private final int tier;
    private boolean refreshing;

    public FabricatorMenu(int windowId, PlayerInventory inventory, PacketBuffer data) {
        this(windowId, inventory, data.readBlockPos(), data.readVarInt());
    }

    public FabricatorMenu(int windowId, PlayerInventory inventory, BlockPos position, int tier) {
        super(FabricatorRegistry.FABRICATOR_MENU.get(), windowId);
        this.player = inventory.player;
        this.position = position;
        this.tier = Math.max(1, Math.min(5, tier));

        for (int i = 0; i < INPUT_SLOTS; i++) {
            final int slotIndex = i;
            int x = 8 + (i % 4) * 18;
            int y = 18 + (i / 4) * 18;
            addSlot(new Slot(input, i, x, y) {
                @Override
                public void onSlotChanged() {
                    super.onSlotChanged();
                    refreshOutput();
                }
            });
        }

        addSlot(new Slot(result, 0, 190, 54) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public boolean mayPickup(PlayerEntity playerIn) {
                return !getItem().isEmpty()
                        && FabricatorRecipeCatalog.find(input, FabricatorMenu.this.tier) != null;
            }

            @Override
            public ItemStack onTake(PlayerEntity playerIn, ItemStack stack) {
                FabricatorRecipeCatalog.RecipeSpec recipe =
                        FabricatorRecipeCatalog.find(input, FabricatorMenu.this.tier);
                if (recipe != null) {
                    recipe.consume(input);
                    refreshOutput();
                }
                return super.onTake(playerIn, stack);
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9,
                        8 + col * 18, 130 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, 188));
        }
        refreshOutput();
    }

    private void refreshOutput() {
        if (refreshing) return;
        refreshing = true;
        try {
            FabricatorRecipeCatalog.RecipeSpec recipe =
                    FabricatorRecipeCatalog.find(input, tier);
            result.setInventorySlotContents(0, recipe == null ? ItemStack.EMPTY : recipe.output.copy());
        } finally {
            refreshing = false;
        }
    }

    @Override
    public ItemStack quickMoveStack(PlayerEntity playerIn, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasItem()) return ItemStack.EMPTY;
        ItemStack original = slot.getItem().copy();

        if (index == INPUT_SLOTS) {
            ItemStack output = slot.getItem().copy();
            if (!moveItemStackTo(slot.getItem(), INPUT_SLOTS + 1, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
            slot.onTake(playerIn, output);
        } else if (index < INPUT_SLOTS) {
            if (!moveItemStackTo(slot.getItem(), INPUT_SLOTS + 1, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (!moveItemStackTo(slot.getItem(), 0, INPUT_SLOTS, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (slot.getItem().isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        if (slot.getItem().getCount() == original.getCount()) return ItemStack.EMPTY;
        slot.onTake(playerIn, original);
        refreshOutput();
        return original;
    }

    @Override
    public boolean stillValid(PlayerEntity playerIn) {
        World world = playerIn.world;
        if (!world.isBlockPresent(position)) return false;
        if (world.getBlockState(position).getBlock() != FabricatorRegistry.blockForTier(tier)) return false;
        return playerIn.distanceToSqr(position.getX() + 0.5D,
                position.getY() + 0.5D, position.getZ() + 0.5D) <= 64.0D;
    }

    @Override
    public void removed(PlayerEntity playerIn) {
        super.removed(playerIn);
        if (!playerIn.world.isRemote) {
            clearContainer(playerIn, playerIn.world, input);
        }
    }
}
