package com.mechanomania.virtualconveyor.client;

import blusunrize.immersiveengineering.common.blocks.metal.ConveyorBeltBlockEntity;
import com.mechanomania.virtualconveyor.virtual.VirtualConveyorAccess;
import com.mechanomania.virtualconveyor.virtual.VirtualItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;

public class IEVirtualConveyorRenderer implements BlockEntityRenderer<ConveyorBeltBlockEntity<?>> {
    public IEVirtualConveyorRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(
            ConveyorBeltBlockEntity<?> blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        Direction facing = blockEntity.getFacing();
        for (VirtualItem item : ((VirtualConveyorAccess) blockEntity).virtualItems()) {
            float progress = Math.min(1.0F, item.progress);

            poseStack.pushPose();
            poseStack.translate(
                    0.5 + facing.getStepX() * (progress - 0.5),
                    0.25,
                    0.5 + facing.getStepZ() * (progress - 0.5)
            );
            poseStack.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
            poseStack.scale(0.35F, 0.35F, 0.35F);

            Minecraft.getInstance().getItemRenderer().renderStatic(
                    item.stack,
                    ItemDisplayContext.GROUND,
                    packedLight,
                    packedOverlay,
                    poseStack,
                    bufferSource,
                    blockEntity.getLevel(),
                    0
            );

            poseStack.popPose();
        }
    }
}
