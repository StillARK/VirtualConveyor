package com.mechanomania.virtualconveyor.virtual;

import net.minecraft.world.item.ItemStack;

import java.util.List;

public interface VirtualConveyorAccess {
    List<VirtualItem> virtualItems();

    void addVirtualItem(ItemStack stack);

    ItemStack extractVirtualItem();
}
