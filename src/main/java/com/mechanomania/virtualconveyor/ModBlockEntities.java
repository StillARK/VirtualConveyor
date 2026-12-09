package com.mechanomania.virtualconveyor;

import com.mechanomania.virtualconveyor.blockentity.VirtualConveyorBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, VirtualConveyor.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VirtualConveyorBlockEntity>> VIRTUAL_CONVEYOR =
            BLOCK_ENTITIES.register(
                    "virtual_conveyor",
                    () -> BlockEntityType.Builder.of(
                            VirtualConveyorBlockEntity::new,
                            ModBlocks.VIRTUAL_CONVEYOR.get()
                    ).build(null)
            );

    private ModBlockEntities() {
    }
}
