package com.Sacch.Sample_Block.blockentity;

import com.Sacch.Sample_Block.block.custom.SampleMachineBlock;
import com.Sacch.Sample_Block.util.SampleTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;

import net.minecraftforge.energy.IEnergyStorage;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SampleMachineBlockEntity extends BlockEntity {

    private static final int ENERGY_PER_TICK = 80;    //1tickに消費されるFE量の指定
    private static final int MAX_PROGRESS = 200;      //ブロックの一処理にかかる時間の指定,200(tick) = 10秒
    private int energy = 0;
    private int progress = 0;
    //変数初期値の設定
    private final int maxEnergy = 32000;              //ブロックが保有できるFE最大量の指定

    public SampleMachineBlockEntity(BlockPos pos, BlockState state) {
        super(SampleBlockEntities.SAMPLE_MACHINE.get(), pos, state);
    }

    public int getBreakerId() {
        return worldPosition.hashCode();
    }

    //FE関連の設定
    private final IEnergyStorage energyStorage = new IEnergyStorage() {

        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {

            int accepted =
                    Math.min(maxEnergy - energy, maxReceive);

            if (!simulate) {
                energy += accepted;
                setChanged();
            }

            return accepted;
        }
        //FEを受け取る処理

        @Override
        public int extractEnergy(int maxExtract, boolean simulate) {
            return 0;
        }
        //FE搬出は0となっている

        @Override
        public int getEnergyStored() {
            return energy;
        }
        //ブロック保有FEの表示値指定

        @Override
        public int getMaxEnergyStored() {
            return maxEnergy;
        }
        //ブロックFE容量の表示値指定

        @Override
        public boolean canExtract() {
            return false;
        }
        //FE搬出は不可能と指定

        @Override
        public boolean canReceive() {
            return true;
        }
        //FEを受け取れるように指定
    };

    private final LazyOptional<IEnergyStorage> energyOptional =
            LazyOptional.of(() -> energyStorage);

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(
            @NotNull Capability<T> capability,
            @Nullable net.minecraft.core.Direction side
    ) {

        if (capability == ForgeCapabilities.ENERGY) {
            return energyOptional.cast();
        }

        return super.getCapability(capability, side);
    }
    //BlockCapability(機能)を設定

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        energyOptional.invalidate();
    }

    //以下でブロックが行う処理を設定
    public static void tick(
            Level level,
            BlockPos pos,
            BlockState state,
            SampleMachineBlockEntity blockEntity
    ) {
        if (level.isClientSide()) {
            return;
        }

        Direction facing = state.getValue(SampleMachineBlock.FACING);
        BlockPos targetPos = pos.relative(facing);
        BlockState targetState = level.getBlockState(targetPos);


        if (targetState.isAir() || targetState.is(SampleTags.MACHINE_MINE_BLACKLIST)) {
            //もし正面が空気、あるいはブラックリストに登録されているブロックなら
            if (blockEntity.progress != 0) {
                //もし採掘できないブロックで処理が進んでいたら
                blockEntity.progress = 0;
                blockEntity.setChanged();
                //処理をリセットする
            }

            level.destroyBlockProgress(blockEntity.getBreakerId(), targetPos, -1);
            //ブロック破壊アニメーション
            return;
        }

        /*全てのブロックを破壊対象にする場合
        if (targetState.isAir() || targetState.getBlock() == Blocks.BEDROCK) {
            if (blockEntity.progress != 0) {
                blockEntity.progress = 0;
                blockEntity.setChanged();
            }
            return;
        }
       */

        if (blockEntity.energy < ENERGY_PER_TICK) {
            return;
        }
        //処理用FEより保有FEが下回ったら、処理は行われない

        blockEntity.energy -= ENERGY_PER_TICK;
        blockEntity.progress++;
        //FE消費 & 進捗度加算処理

        int stage = (int) ((blockEntity.progress / (float) MAX_PROGRESS) * 10);

        if (stage > 9) {
            stage = 9;
        }

        level.destroyBlockProgress(
                blockEntity.getBreakerId(),
                targetPos,
                stage
        );
        //ブロック破壊アニメーションを追加、0 ~ 9 の 10 段階で計算

        //進捗が最大値以上の時、ブロックを破壊する
        if (blockEntity.progress >= MAX_PROGRESS) {
            level.destroyBlockProgress(blockEntity.getBreakerId(), targetPos, -1);
            level.destroyBlock(targetPos, true);
            blockEntity.progress = 0;
        }
        /*全てのブロックを破壊対象にする場合
        if (blockEntity.progress >= MAX_PROGRESS) {
            level.destroyBlock(targetPos, true);
            blockEntity.progress = 0;
        }
        */
        blockEntity.setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        tag.putInt("Energy", energy);
        tag.putInt("Progress", progress);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        energy = tag.getInt("Energy");
        progress = tag.getInt("Progress");
    }

    //この二つのOverrideでブロックデータの保有を指定
}