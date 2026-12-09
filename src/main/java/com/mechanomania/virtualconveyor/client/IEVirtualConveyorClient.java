package com.mechanomania.virtualconveyor.client;

import blusunrize.immersiveengineering.common.blocks.metal.ConveyorBeltBlockEntity;
import blusunrize.immersiveengineering.common.blocks.metal.conveyors.BasicConveyor;
import com.mechanomania.virtualconveyor.VirtualConveyor;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Supplier;

@EventBusSubscriber(modid = VirtualConveyor.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class IEVirtualConveyorClient {
    @SuppressWarnings({"unchecked", "rawtypes"})
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        Set<BlockEntityType<?>> registered = new LinkedHashSet<>();

        for (Supplier<BlockEntityType<?>> supplier : ConveyorBeltBlockEntity.BE_TYPES.values()) {
            BlockEntityType<?> type = supplier.get();
            if (type != null && registered.add(type)) {
                event.registerBlockEntityRenderer((BlockEntityType) type, ctx -> new IEVirtualConveyorRenderer());
            }
        }

        BlockEntityType<?> basic = ConveyorBeltBlockEntity.BE_TYPES.get(BasicConveyor.TYPE) == null
                ? null
                : ConveyorBeltBlockEntity.BE_TYPES.get(BasicConveyor.TYPE).get();
        if (basic != null && registered.add(basic)) {
            event.registerBlockEntityRenderer((BlockEntityType) basic, ctx -> new IEVirtualConveyorRenderer());
        }
    }

    private IEVirtualConveyorClient() {
    }
}
