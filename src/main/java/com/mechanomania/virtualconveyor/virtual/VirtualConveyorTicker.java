package com.mechanomania.virtualconveyor.virtual;

import blusunrize.immersiveengineering.common.blocks.IEBaseBlockEntity;
import blusunrize.immersiveengineering.common.blocks.metal.ConveyorBeltBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

@EventBusSubscriber(modid = "virtualconveyor", bus = EventBusSubscriber.Bus.GAME)
public final class VirtualConveyorTicker {
    private static final float SPEED = 0.1F;
    private static final Map<ResourceKey<Level>, Set<BlockPos>> ACTIVE = new HashMap<>();

    public static void mark(Level level, BlockPos pos) {
        if (level == null || level.isClientSide) {
            return;
        }
        ACTIVE.computeIfAbsent(level.dimension(), key -> new HashSet<>()).add(pos.immutable());
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        for (ServerLevel level : event.getServer().getAllLevels()) {
            Set<BlockPos> positions = ACTIVE.get(level.dimension());
            if (positions == null || positions.isEmpty()) {
                continue;
            }

            Iterator<BlockPos> iterator = positions.iterator();
            while (iterator.hasNext()) {
                BlockPos pos = iterator.next();
                BlockEntity blockEntity = level.getBlockEntity(pos);
                if (!(blockEntity instanceof VirtualConveyorAccess access)
                        || !(blockEntity instanceof ConveyorBeltBlockEntity<?> conveyor)) {
                    iterator.remove();
                    continue;
                }

                tick(level, pos, conveyor, access);
                if (access.virtualItems().isEmpty()) {
                    iterator.remove();
                }
            }
        }
    }

    private static void tick(Level level, BlockPos pos, ConveyorBeltBlockEntity<?> conveyor, VirtualConveyorAccess access) {
        Direction facing = conveyor.getFacing();
        boolean changed = false;

        for (int i = access.virtualItems().size() - 1; i >= 0; i--) {
            VirtualItem item = access.virtualItems().get(i);
            item.progress += SPEED;
            changed = true;

            if (item.progress >= 1.0F) {
                ItemStack remaining = insertIntoOutput(level, pos, facing, item.stack);
                if (remaining.isEmpty()) {
                    access.virtualItems().remove(i);
                } else {
                    item.stack = remaining;
                    item.progress = 1.0F;
                }
            }
        }

        if (changed) {
            conveyor.setChanged();
            ((IEBaseBlockEntity) conveyor).markContainingBlockForUpdate(null);
        }
    }

    private static ItemStack insertIntoOutput(Level level, BlockPos pos, Direction facing, ItemStack stack) {
        IItemHandler target = level.getCapability(
                Capabilities.ItemHandler.BLOCK,
                pos.relative(facing),
                facing.getOpposite()
        );
        if (target == null) {
            dropAtEnd(level, pos, facing, stack);
            return ItemStack.EMPTY;
        }

        ItemStack remaining = stack.copy();
        for (int slot = 0; slot < target.getSlots() && !remaining.isEmpty(); slot++) {
            remaining = target.insertItem(slot, remaining, false);
        }
        if (!remaining.isEmpty()) {
            dropAtEnd(level, pos, facing, remaining);
        }
        return ItemStack.EMPTY;
    }

    private static void dropAtEnd(Level level, BlockPos pos, Direction facing, ItemStack stack) {
        double x = pos.getX() + 0.5 + facing.getStepX() * 0.62;
        double z = pos.getZ() + 0.5 + facing.getStepZ() * 0.62;
        ItemEntity entity = new ItemEntity(level, x, pos.getY() + 0.4, z, stack.copy());
        entity.setDeltaMovement(facing.getStepX() * 0.08, 0.08, facing.getStepZ() * 0.08);
        level.addFreshEntity(entity);
    }

    private VirtualConveyorTicker() {
    }
}
