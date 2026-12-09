package com.mechanomania.virtualconveyor;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;

@Mod(VirtualConveyor.MODID)
public class VirtualConveyor {
    public static final String MODID = "virtualconveyor";

    public VirtualConveyor(IEventBus modBus, ModContainer container) {
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        modBus.addListener(ModCapabilities::register);
    }
}
