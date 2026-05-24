package com.Sacch.Sample_Block.block.custom;

import com.Sacch.Sample_Block.blockentity.SampleBlockEntities;
import com.Sacch.Sample_Block.blockentity.SampleMachineBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;

import net.minecraft.world.level.block.state.BlockState;

import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import org.jetbrains.annotations.Nullable;

public class SampleMachineBlock extends Block implements EntityBlock {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    public SampleMachineBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(FACING, Direction.NORTH));
    }
    //ブロックの最初の向きを設定

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite());
    }
    //設置時の向き設定。getOppositeでプレイヤーと向き合う形にしている

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SampleMachineBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level,
            BlockState state,
            BlockEntityType<T> type
    ) {

        if (level.isClientSide()) {
            return null;
        }

        return type == SampleBlockEntities.SAMPLE_MACHINE.get()
                ? (lvl, pos, blockState, blockEntity) ->
                SampleMachineBlockEntity.tick(
                        lvl,
                        pos,
                        blockState,
                        (SampleMachineBlockEntity) blockEntity
                )
                : null;
    }
    //tick処理の呼び出し

    @Override
    public void onRemove(
            BlockState state,
            Level level,
            BlockPos pos,
            BlockState newState,
            boolean isMoving
    ) {

        if (state.getBlock() != newState.getBlock()) {

            BlockEntity blockEntity = level.getBlockEntity(pos);

            if (blockEntity instanceof SampleMachineBlockEntity machineBlockEntity) {

                Direction facing = state.getValue(FACING);

                BlockPos targetPos = pos.relative(facing);

                level.destroyBlockProgress(
                        machineBlockEntity.getBreakerId(),
                        targetPos,
                        -1
                );
                //ブロック破壊時に、現在このブロックが採掘中のブロックの破壊アニメーションを終わらせる
            }
        }

        super.onRemove(state, level, pos, newState, isMoving);
    }
}