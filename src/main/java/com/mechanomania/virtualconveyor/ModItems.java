package com.mechanomania.virtualconveyor;

import net.minecraft.world.item.BlockItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(VirtualConveyor.MODID);

    public static final DeferredItem<BlockItem> VIRTUAL_CONVEYOR = ITEMS.registerSimpleBlockItem(
            "virtual_conveyor",
            ModBlocks.VIRTUAL_CONVEYOR
    );

    private ModItems() {
    }
}
