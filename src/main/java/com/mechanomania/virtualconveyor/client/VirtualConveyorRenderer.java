package com.mechanomania.virtualconveyor.client;

import com.mechanomania.virtualconveyor.block.VirtualConveyorBlock;
import com.mechanomania.virtualconveyor.blockentity.VirtualConveyorBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.state.BlockState;

public class VirtualConveyorRenderer implements BlockEntityRenderer<VirtualConveyorBlockEntity> {
    public VirtualConveyorRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(
            VirtualConveyorBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        BlockState state = blockEntity.getBlockState();
        Direction facing = state.getValue(VirtualConveyorBlock.FACING);

        for (VirtualConveyorBlockEntity.BeltItem item : blockEntity.getItems()) {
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
