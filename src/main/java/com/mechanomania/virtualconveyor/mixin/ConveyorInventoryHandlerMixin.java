package com.mechanomania.virtualconveyor.mixin;

import blusunrize.immersiveengineering.common.blocks.metal.ConveyorBeltBlockEntity;
import com.mechanomania.virtualconveyor.virtual.VirtualConveyorAccess;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "blusunrize.immersiveengineering.common.blocks.metal.ConveyorBeltBlockEntity$ConveyorInventoryHandler")
public abstract class ConveyorInventoryHandlerMixin {
    @Shadow
    ConveyorBeltBlockEntity conveyor;

    @Inject(method = "insertItem", at = @At("HEAD"), cancellable = true)
    private void vcInsertItem(int slot, ItemStack stack, boolean simulate, CallbackInfoReturnable<ItemStack> cir) {
        if (!simulate && !stack.isEmpty()) {
            ((VirtualConveyorAccess) conveyor).addVirtualItem(stack.copy());
        }
        cir.setReturnValue(ItemStack.EMPTY);
    }
}
