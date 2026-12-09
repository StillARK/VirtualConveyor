package com.mechanomania.virtualconveyor.mixin;

import blusunrize.immersiveengineering.common.blocks.IEBaseBlockEntity;
import blusunrize.immersiveengineering.common.blocks.metal.ConveyorBeltBlockEntity;
import com.mechanomania.virtualconveyor.virtual.VirtualConveyorAccess;
import com.mechanomania.virtualconveyor.virtual.VirtualItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Mixin(ConveyorBeltBlockEntity.class)
public abstract class ConveyorBeltBlockEntityMixin implements VirtualConveyorAccess {
    @Unique
    private static final int VC_MAX_ITEMS = 64;
    @Unique
    private static final float VC_SPEED = 0.1F;
    @Unique
    private final List<VirtualItem> vcItems = new ArrayList<>();

    @Override
    public List<VirtualItem> virtualItems() {
        return Collections.unmodifiableList(vcItems);
    }

    @Override
    public void addVirtualItem(ItemStack stack) {
        if (stack.isEmpty() || vcItems.size() >= VC_MAX_ITEMS) {
            return;
        }
        vcItems.add(new VirtualItem(stack.copy(), 0.0F));
        vcMarkUpdated();
    }

    @Override
    public ItemStack extractVirtualItem() {
        if (vcItems.isEmpty()) {
            return ItemStack.EMPTY;
        }
        VirtualItem item = vcItems.get(0);
        ItemStack result = item.stack.copyWithCount(1);
        item.stack.shrink(1);
        if (item.stack.isEmpty()) {
            vcItems.remove(0);
        }
        vcMarkUpdated();
        return result;
    }

    @Inject(method = "tickServer", at = @At("TAIL"))
    private void vcTickServer(CallbackInfo ci) {
        BlockEntity self = (BlockEntity) (Object) this;
        Level level = self.getLevel();
        if (level == null || level.isClientSide || vcItems.isEmpty()) {
            return;
        }

        Direction facing = ((ConveyorBeltBlockEntity<?>) (Object) this).getFacing();
        BlockPos pos = self.getBlockPos();
        boolean changed = false;

        for (int i = vcItems.size() - 1; i >= 0; i--) {
            VirtualItem item = vcItems.get(i);
            item.progress += VC_SPEED;
            changed = true;

            if (item.progress >= 1.0F) {
                ItemStack remaining = vcInsertIntoOutput(level, pos, facing, item.stack);
                if (remaining.isEmpty()) {
                    vcItems.remove(i);
                } else {
                    item.stack = remaining;
                    item.progress = 1.0F;
                }
            }
        }

        if (changed) {
            self.setChanged();
            ((IEBaseBlockEntity) self).markContainingBlockForUpdate(null);
        }
    }

    @Inject(method = "onEntityCollision", at = @At("HEAD"), cancellable = true)
    private void vcOnEntityCollision(Level world, Entity entity, CallbackInfo ci) {
        if (entity instanceof ItemEntity itemEntity && !world.isClientSide) {
            ItemStack stack = itemEntity.getItem();
            if (!stack.isEmpty() && vcItems.size() < VC_MAX_ITEMS) {
                vcItems.add(new VirtualItem(stack.copy(), 0.0F));
                itemEntity.discard();
                vcMarkUpdated();
                ci.cancel();
            }
        }
    }

    @Unique
    private static ItemStack vcInsertIntoOutput(Level level, BlockPos pos, Direction facing, ItemStack stack) {
        IItemHandler target = level.getCapability(
                Capabilities.ItemHandler.BLOCK,
                pos.relative(facing),
                facing.getOpposite()
        );
        if (target == null) {
            vcDropAtEnd(level, pos, facing, stack);
            return ItemStack.EMPTY;
        }

        ItemStack remaining = stack.copy();
        for (int slot = 0; slot < target.getSlots() && !remaining.isEmpty(); slot++) {
            remaining = target.insertItem(slot, remaining, false);
        }
        if (!remaining.isEmpty()) {
            vcDropAtEnd(level, pos, facing, remaining);
        }
        return ItemStack.EMPTY;
    }

    @Unique
    private static void vcDropAtEnd(Level level, BlockPos pos, Direction facing, ItemStack stack) {
        double x = pos.getX() + 0.5 + facing.getStepX() * 0.62;
        double z = pos.getZ() + 0.5 + facing.getStepZ() * 0.62;
        ItemEntity entity = new ItemEntity(level, x, pos.getY() + 0.4, z, stack.copy());
        entity.setDeltaMovement(facing.getStepX() * 0.08, 0.08, facing.getStepZ() * 0.08);
        level.addFreshEntity(entity);
    }

    @Inject(method = "writeCustomNBT", at = @At("TAIL"))
    private void vcWriteCustomNBT(CompoundTag nbt, boolean descPacket, HolderLookup.Provider provider, CallbackInfo ci) {
        ListTag list = new ListTag();
        for (VirtualItem item : vcItems) {
            CompoundTag entry = new CompoundTag();
            entry.put("stack", item.stack.save(provider));
            entry.putFloat("progress", item.progress);
            list.add(entry);
        }
        nbt.put("VirtualConveyorItems", list);
    }

    @Inject(method = "readCustomNBT", at = @At("TAIL"))
    private void vcReadCustomNBT(CompoundTag nbt, boolean descPacket, HolderLookup.Provider provider, CallbackInfo ci) {
        vcItems.clear();
        ListTag list = nbt.getList("VirtualConveyorItems", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            ItemStack stack = ItemStack.parseOptional(provider, entry.getCompound("stack"));
            if (!stack.isEmpty()) {
                vcItems.add(new VirtualItem(stack, entry.getFloat("progress")));
            }
        }
    }

    @Unique
    private void vcMarkUpdated() {
        BlockEntity self = (BlockEntity) (Object) this;
        self.setChanged();
        Level level = self.getLevel();
        if (level != null && !level.isClientSide) {
            ((IEBaseBlockEntity) self).markContainingBlockForUpdate(null);
        }
    }
}
