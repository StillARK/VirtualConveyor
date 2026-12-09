package com.mechanomania.virtualconveyor.client;

import com.mechanomania.virtualconveyor.VirtualConveyor;
import com.mechanomania.virtualconveyor.block.VirtualConveyorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = VirtualConveyor.MODID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class VirtualConveyorClientGameEvents {
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide || player.isShiftKeyDown() || !player.onGround()) {
            return;
        }

        BlockPos beltPos = BlockPos.containing(
                player.getX(),
                player.getY() - 0.05,
                player.getZ()
        );
        BlockState state = player.level().getBlockState(beltPos);
        if (!(state.getBlock() instanceof VirtualConveyorBlock)) {
            return;
        }

        Direction facing = state.getValue(VirtualConveyorBlock.FACING);
        Vec3 motion = player.getDeltaMovement();
        double speed = 0.1 * 1.15;
        player.setDeltaMovement(
                facing.getStepX() * speed,
                motion.y,
                facing.getStepZ() * speed
        );
    }

    private VirtualConveyorClientGameEvents() {
    }
}
