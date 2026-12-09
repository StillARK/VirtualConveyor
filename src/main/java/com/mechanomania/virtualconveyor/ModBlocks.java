package com.mechanomania.virtualconveyor;

import com.mechanomania.virtualconveyor.block.VirtualConveyorBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(VirtualConveyor.MODID);

    public static final DeferredBlock<VirtualConveyorBlock> VIRTUAL_CONVEYOR = BLOCKS.register(
            "virtual_conveyor",
            () -> new VirtualConveyorBlock(
                    BlockBehaviour.Properties.of()
                            .strength(2.0F)
                            .noOcclusion()
            )
    );

    private ModBlocks() {
    }
}
