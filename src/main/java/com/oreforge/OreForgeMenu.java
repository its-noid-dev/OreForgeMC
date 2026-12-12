package com.oreforge;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.SlotItemHandler;

public class OreForgeMenu extends AbstractContainerMenu {
    private final OreForgeBlockEntity forge;

    public OreForgeMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buffer) {
        this(id, inventory, (OreForgeBlockEntity) inventory.player.level().getBlockEntity(buffer.readBlockPos()));
    }

    public OreForgeMenu(int id, Inventory inventory, OreForgeBlockEntity forge) {
        super(ModMenus.OREFORGE.get(), id);
        this.forge = forge;

        addSlot(new SlotItemHandler(forge.items, 0, 14, 35));
        addSlot(new SlotItemHandler(forge.items, 1, 44, 17));
        addSlot(new SlotItemHandler(forge.items, 2, 44, 35));
        addSlot(new SlotItemHandler(forge.items, 3, 44, 53));
        addSlot(new SlotItemHandler(forge.items, 4, 148, 35));

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, 8 + column * 18, 142));
        }

        addDataSlots(forge.data);
    }

    public boolean canForge() {
        return getProgress() == 0 && forge.canForge();
    }

    public int getProgress() {
        return forge.data.get(0);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id != 0) {
            return false;
        }
        forge.startForging();
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        boolean moved = index < 5 ? moveItemStackTo(stack, 5, 41, true) : moveItemStackTo(stack, 0, 4, false);
        if (!moved) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(forge.getLevel(), forge.getBlockPos()), player, ModBlocks.OREFORGE.get());
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        forge.setChanged();
    }
}