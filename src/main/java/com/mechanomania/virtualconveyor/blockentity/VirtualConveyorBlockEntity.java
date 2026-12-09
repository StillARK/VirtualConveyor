package com.mechanomania.virtualconveyor.blockentity;

import com.mechanomania.virtualconveyor.block.VirtualConveyorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class VirtualConveyorBlockEntity extends BlockEntity {
    public static final int MAX_ITEMS = 32;
    private static final float SPEED = 0.1F;

    public static final class BeltItem {
        public ItemStack stack;
        public float progress;

        public BeltItem(ItemStack stack, float progress) {
            this.stack = stack;
            this.progress = progress;
        }
    }

    private final List<BeltItem> items = new ArrayList<>();

    private final IItemHandler itemHandler = new IItemHandler() {
        @Override
        public int getSlots() {
            return MAX_ITEMS;
        }

        @Override
        public @NotNull ItemStack getStackInSlot(int slot) {
            if (slot < 0 || slot >= items.size()) {
                return ItemStack.EMPTY;
            }
            return items.get(slot).stack;
        }

        @Override
        public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
            if (stack.isEmpty() || slot < items.size() || items.size() >= MAX_ITEMS) {
                return stack;
            }
            if (simulate) {
                return ItemStack.EMPTY;
            }
            items.add(new BeltItem(stack.copy(), 0.0F));
            setChangedAndSync();
            return ItemStack.EMPTY;
        }

        @Override
        public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 64;
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return !stack.isEmpty() && items.size() < MAX_ITEMS;
        }
    };

    public VirtualConveyorBlockEntity(BlockPos pos, BlockState state) {
        super(com.mechanomania.virtualconveyor.ModBlockEntities.VIRTUAL_CONVEYOR.get(), pos, state);
    }

    public IItemHandler getItemHandler() {
        return itemHandler;
    }

    public List<BeltItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, VirtualConveyorBlockEntity conveyor) {
        if (level.isClientSide) {
            return;
        }
        conveyor.pickUpDroppedItems(level, pos);

        if (conveyor.items.isEmpty()) {
            return;
        }

        Direction facing = state.getValue(VirtualConveyorBlock.FACING);
        boolean changed = false;

        for (int i = conveyor.items.size() - 1; i >= 0; i--) {
            BeltItem item = conveyor.items.get(i);
            item.progress += SPEED;
            changed = true;

            if (item.progress >= 1.0F) {
                item.stack = insertIntoOutput(level, pos, facing, item.stack);
                if (item.stack.isEmpty()) {
                    conveyor.items.remove(i);
                } else {
                    item.progress = 1.0F;
                }
            }
        }

        if (changed) {
            conveyor.setChanged();
            level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
        }
    }

    private void pickUpDroppedItems(Level level, BlockPos pos) {
        if (items.size() >= MAX_ITEMS) {
            return;
        }

        AABB pickupArea = new AABB(
                pos.getX(),
                pos.getY() + 0.2,
                pos.getZ(),
                pos.getX() + 1,
                pos.getY() + 1.3,
                pos.getZ() + 1
        );
        boolean changed = false;
        for (ItemEntity itemEntity : level.getEntitiesOfClass(ItemEntity.class, pickupArea)) {
            if (items.size() >= MAX_ITEMS) {
                break;
            }
            ItemStack stack = itemEntity.getItem();
            if (stack.isEmpty()) {
                continue;
            }
            items.add(new BeltItem(stack.copy(), 0.0F));
            itemEntity.discard();
            changed = true;
        }
        if (changed) {
            setChangedAndSync();
        }
    }

    public void onEntityCollision(Level level, BlockState state, BlockPos pos, Entity entity) {
        if (!entity.isAlive() || entity instanceof ItemEntity || entity.isPassenger()) {
            return;
        }
        if (entity instanceof net.minecraft.world.entity.player.Player player
                && (player.isShiftKeyDown() || player.getAbilities().flying)) {
            return;
        }

        double relativeHeight = entity.getY() - pos.getY();
        if (relativeHeight < 0 || relativeHeight >= 0.25) {
            return;
        }

        Direction facing = state.getValue(VirtualConveyorBlock.FACING);
        double vBase = 1.15;
        double vX = 0.1 * vBase * facing.getStepX();
        double vZ = 0.1 * vBase * facing.getStepZ();

        if (facing.getAxis() == Direction.Axis.X) {
            if (entity.getZ() > pos.getZ() + 0.55D) {
                vZ = -0.1 * vBase;
            } else if (entity.getZ() < pos.getZ() + 0.45D) {
                vZ = 0.1 * vBase;
            }
        } else {
            if (entity.getX() > pos.getX() + 0.55D) {
                vX = -0.1 * vBase;
            } else if (entity.getX() < pos.getX() + 0.45D) {
                vX = 0.1 * vBase;
            }
        }

        entity.setDeltaMovement(vX, entity.getDeltaMovement().y, vZ);
    }

    public ItemStack extractOne() {
        if (items.isEmpty()) {
            return ItemStack.EMPTY;
        }
        BeltItem item = items.get(0);
        ItemStack result = item.stack.copyWithCount(1);
        item.stack.shrink(1);
        if (item.stack.isEmpty()) {
            items.remove(0);
        }
        setChangedAndSync();
        return result;
    }

    private static ItemStack insertIntoOutput(Level level, BlockPos pos, Direction facing, ItemStack stack) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }

        IItemHandler target = level.getCapability(
                Capabilities.ItemHandler.BLOCK,
                pos.relative(facing),
                facing.getOpposite()
        );
        if (target == null) {
            dropAtEnd(level, pos, facing, stack);
            return ItemStack.EMPTY;
        }

        ItemStack remaining = stack.copy();
        for (int slot = 0; slot < target.getSlots() && !remaining.isEmpty(); slot++) {
            remaining = target.insertItem(slot, remaining, false);
        }
        if (!remaining.isEmpty()) {
            dropAtEnd(level, pos, facing, remaining);
        }
        return ItemStack.EMPTY;
    }

    private static void dropAtEnd(Level level, BlockPos pos, Direction facing, ItemStack stack) {
        double x = pos.getX() + 0.5 + facing.getStepX() * 0.62;
        double z = pos.getZ() + 0.5 + facing.getStepZ() * 0.62;
        ItemEntity entity = new ItemEntity(level, x, pos.getY() + 0.4, z, stack.copy());
        entity.setDeltaMovement(facing.getStepX() * 0.08, 0.08, facing.getStepZ() * 0.08);
        level.addFreshEntity(entity);
    }

    public void dropContents() {
        if (level == null || level.isClientSide) {
            return;
        }
        for (BeltItem item : items) {
            Block.popResource(level, worldPosition, item.stack);
        }
        items.clear();
        setChanged();
    }

    private void setChangedAndSync() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);

        ListTag list = new ListTag();
        for (BeltItem item : items) {
            CompoundTag entry = new CompoundTag();
            entry.put("stack", item.stack.save(registries));
            entry.putFloat("progress", item.progress);
            list.add(entry);
        }
        tag.put("items", list);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);

        items.clear();
        ListTag list = tag.getList("items", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            ItemStack stack = ItemStack.parseOptional(registries, entry.getCompound("stack"));
            if (!stack.isEmpty()) {
                items.add(new BeltItem(stack, entry.getFloat("progress")));
            }
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
