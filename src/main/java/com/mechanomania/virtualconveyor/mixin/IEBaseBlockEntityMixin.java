package com.mechanomania.virtualconveyor.mixin;

import blusunrize.immersiveengineering.common.blocks.IEBaseBlockEntity;
import com.mechanomania.virtualconveyor.virtual.VirtualConveyorAccess;
import com.mechanomania.virtualconveyor.virtual.VirtualItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(IEBaseBlockEntity.class)
public abstract class IEBaseBlockEntityMixin {
    @Inject(method = "setRemoved", at = @At("HEAD"))
    private void vcDropVirtualItems(CallbackInfo ci) {
        Object selfObject = this;
        if (!(selfObject instanceof VirtualConveyorAccess access)) {
            return;
        }
        BlockEntity self = (BlockEntity) selfObject;
        Level level = self.getLevel();
        if (level == null || level.isClientSide) {
            return;
        }
        for (VirtualItem item : access.virtualItems()) {
            Block.popResource(level, self.getBlockPos(), item.stack);
        }
        access.virtualItems().clear();
    }
}
