package com.mechanomania.virtualconveyor.client;

import com.mechanomania.virtualconveyor.ModBlockEntities;
import com.mechanomania.virtualconveyor.VirtualConveyor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = VirtualConveyor.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class VirtualConveyorClient {
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(
                ModBlockEntities.VIRTUAL_CONVEYOR.get(),
                VirtualConveyorRenderer::new
        );
    }

    private VirtualConveyorClient() {
    }
}
