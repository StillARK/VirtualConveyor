package com.mechanomania.virtualconveyor.virtual;

import net.minecraft.world.item.ItemStack;

public final class VirtualItem {
    public ItemStack stack;
    public float progress;

    public VirtualItem(ItemStack stack, float progress) {
        this.stack = stack;
        this.progress = progress;
    }
}
