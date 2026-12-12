package com.oreforge;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;

public class OreForgeBlockEntity extends BlockEntity implements MenuProvider {
    public static final int FORGE_TIME = 40;
    private static final int AUTO_DELAY = 60;

    public final ItemStackHandler items = new ItemStackHandler(5) {
        @Override
        public int getSlotLimit(int slot) {
            return slot == 0 || slot == 4 ? 1 : 10;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (slot == 0) {
                return stack.is(ModItems.PICKAXE_BASE.get());
            }
            return slot != 4 && ForgeMaterial.get(stack) != null;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private int progress;
    private int autoDelay;
    private boolean automated;

    public final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return progress;
        }

        @Override
        public void set(int index, int value) {
            progress = value;
        }

        @Override
        public int getCount() {
            return 1;
        }
    };

    public OreForgeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.OREFORGE.get(), pos, state);
    }

    public IItemHandler getHandler(Direction side) {
        if (side == null) {
            return items;
        }
        Direction facing = getBlockState().getValue(OreForgeBlock.FACING);
        if (side == Direction.UP) {
            return slotHandler(0);
        }
        if (side == Direction.DOWN) {
            return slotHandler(4);
        }
        if (side == facing.getClockWise()) {
            return slotHandler(1);
        }
        if (side == facing.getOpposite()) {
            return slotHandler(2);
        }
        if (side == facing.getCounterClockWise()) {
            return slotHandler(3);
        }
        return null;
    }

    private IItemHandler slotHandler(int target) {
        return new RangedWrapper(items, target, target + 1) {
            @Override
            public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                ItemStack remainder = super.insertItem(slot, stack, simulate);
                if (!simulate && remainder.getCount() < stack.getCount()) {
                    automated = true;
                    autoDelay = AUTO_DELAY;
                }
                return remainder;
            }

            @Override
            public ItemStack extractItem(int slot, int amount, boolean simulate) {
                return target == 4 ? super.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
            }
        };
    }

    public boolean canForge() {
        if (!items.getStackInSlot(0).is(ModItems.PICKAXE_BASE.get()) || !items.getStackInSlot(4).isEmpty()) {
            return false;
        }
        for (int slot = 1; slot <= 3; slot++) {
            if (ForgeMaterial.get(items.getStackInSlot(slot)) == null) {
                return false;
            }
        }
        return true;
    }

    public void startForging() {
        if (progress == 0 && canForge()) {
            automated = false;
            progress = 1;
        }
    }

    public void tick() {
        if (progress == 0) {
            if (autoDelay > 0) {
                autoDelay--;
            } else if (automated) {
                startForging();
            }
            return;
        }
        if (!canForge()) {
            progress = 0;
        } else if (++progress >= FORGE_TIME) {
            finishForging();
        }
    }

    private boolean isGodRecipe() {
        for (int slot = 1; slot <= 3; slot++) {
            ItemStack stack = items.getStackInSlot(slot);
            if (!stack.is(ModItems.PLATINUM_INGOT.get()) || stack.getCount() != 10) {
                return false;
            }
        }
        return true;
    }

    private ItemStack createForgedPickaxe() {
        List<PickaxeStats.Part> parts = new ArrayList<>();
        for (int slot = 1; slot <= 3; slot++) {
            ItemStack stack = items.getStackInSlot(slot);
            parts.add(new PickaxeStats.Part(stack.getItem(), stack.getCount()));
        }
        ItemStack result = new ItemStack(ModItems.FORGED_PICKAXE.get());
        result.set(ModComponents.STATS.get(), new PickaxeStats(
                ForgeMaterial.total(items.getStackInSlot(1), ForgeMaterial::strength),
                ForgeMaterial.total(items.getStackInSlot(2), ForgeMaterial::speed),
                ForgeMaterial.total(items.getStackInSlot(3), ForgeMaterial::durability),
                parts));
        return result;
    }

    private void finishForging() {
        boolean god = isGodRecipe();
        ItemStack result = god ? new ItemStack(ModItems.GOD_PICKAXE.get()) : createForgedPickaxe();

        items.extractItem(0, 1, false);
        for (int slot = 1; slot <= 3; slot++) {
            items.setStackInSlot(slot, ItemStack.EMPTY);
        }
        items.setStackInSlot(4, result);
        progress = 0;

        if (god && level instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null, worldPosition, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.BLOCKS, 1.0F, 1.0F);
            serverLevel.sendParticles(ParticleTypes.END_ROD, worldPosition.getX() + 0.5, worldPosition.getY() + 1.2,
                    worldPosition.getZ() + 0.5, 120, 0.3, 0.6, 0.3, 0.15);
        } else {
            level.playSound(null, worldPosition, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.oreforge.oreforge");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new OreForgeMenu(id, inventory, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("items", items.serializeNBT(registries));
        tag.putBoolean("automated", automated);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items.deserializeNBT(registries, tag.getCompound("items"));
        automated = tag.getBoolean("automated");
    }
}