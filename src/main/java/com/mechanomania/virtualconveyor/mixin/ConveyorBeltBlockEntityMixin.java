package com.mechanomania.virtualconveyor.mixin;

import blusunrize.immersiveengineering.common.blocks.IEBaseBlockEntity;
import blusunrize.immersiveengineering.common.blocks.metal.ConveyorBeltBlockEntity;
import com.mechanomania.virtualconveyor.virtual.VirtualConveyorAccess;
import com.mechanomania.virtualconveyor.virtual.VirtualConveyorTicker;
import com.mechanomania.virtualconveyor.virtual.VirtualItem;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(ConveyorBeltBlockEntity.class)
public abstract class ConveyorBeltBlockEntityMixin implements VirtualConveyorAccess {
    @Unique
    private static final int VC_MAX_ITEMS = 64;
    @Unique
    private final List<VirtualItem> vcItems = new ArrayList<>();

    @Override
    public List<VirtualItem> virtualItems() {
        return vcItems;
    }

    @Override
    public void addVirtualItem(ItemStack stack) {
        if (stack.isEmpty() || vcItems.size() >= VC_MAX_ITEMS) {
            return;
        }
        vcItems.add(new VirtualItem(stack.copy(), 0.0F));
        BlockEntity self = (BlockEntity) (Object) this;
        VirtualConveyorTicker.mark(self.getLevel(), self.getBlockPos());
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

    @Inject(method = "onEntityCollision", at = @At("HEAD"), cancellable = true)
    private void vcOnEntityCollision(Level world, Entity entity, CallbackInfo ci) {
        if (entity instanceof ItemEntity itemEntity && !world.isClientSide) {
            ItemStack stack = itemEntity.getItem();
            if (!stack.isEmpty() && vcItems.size() < VC_MAX_ITEMS) {
                vcItems.add(new VirtualItem(stack.copy(), 0.0F));
                itemEntity.discard();
                BlockEntity self = (BlockEntity) (Object) this;
                VirtualConveyorTicker.mark(world, self.getBlockPos());
                vcMarkUpdated();
                ci.cancel();
            }
        }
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
        if (!vcItems.isEmpty()) {
            BlockEntity self = (BlockEntity) (Object) this;
            VirtualConveyorTicker.mark(self.getLevel(), self.getBlockPos());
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
