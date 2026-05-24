package com.Sacch.Sample_Block.blockentity;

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

public class SampleBlockEntity extends BlockEntity {

    private int energy = Integer.MAX_VALUE;
    private boolean powered = false;

    private int lastOutput = 0;

    public int getLastOutput() {
        return lastOutput;
    }

    private final IEnergyStorage energyStorage = new IEnergyStorage() {
        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            return 0;
        }

        @Override
        public int extractEnergy(int maxExtract, boolean simulate) {
            if (!isPowered()) {
                return 0;
            }

            return maxExtract;
        }

        @Override
        public int getEnergyStored() {
            return powered ? energy : 0;
        }

        @Override
        public int getMaxEnergyStored() {
            return Integer.MAX_VALUE;
        }

        @Override
        public boolean canExtract() {
            return isPowered();
        }

        @Override
        public boolean canReceive() {
            return false;
        }
    };

    private final LazyOptional<IEnergyStorage> energyOptional =
            LazyOptional.of(() -> energyStorage);

    public SampleBlockEntity(BlockPos pos, BlockState state) {
        super(SampleBlockEntities.SAMPLE_BLOCK.get(), pos, state);
    }

    //↓tick毎の検知処理
    public static void tick(Level level, BlockPos pos, BlockState state, SampleBlockEntity blockEntity) {

        boolean currentPowered = level.hasNeighborSignal(pos);

        if (blockEntity.powered != currentPowered) {
            blockEntity.powered = currentPowered;
            blockEntity.setChanged();
        }
        
        blockEntity.lastOutput = 0;

        if (!blockEntity.isPowered()) {
            return;
        }

        blockEntity.energy = Integer.MAX_VALUE;

        for (Direction direction : Direction.values()) {
            BlockPos targetPos = pos.relative(direction);

            BlockEntity targetEntity = level.getBlockEntity(targetPos);
            if (targetEntity == null) {
                continue;
            }

            Direction opposite = direction.getOpposite();

            targetEntity.getCapability(ForgeCapabilities.ENERGY, opposite).ifPresent(targetEnergy -> {
                if (targetEnergy.canReceive()) {

                    int sent = targetEnergy.receiveEnergy(Integer.MAX_VALUE, false);

                    blockEntity.lastOutput += sent;
                }
            });
        }
    }

    private boolean isPowered() {
        return powered;
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(
            @NotNull Capability<T> capability,
            @Nullable Direction side
    ) {
        if (capability == ForgeCapabilities.ENERGY) {
            return energyOptional.cast();
        }

        return super.getCapability(capability, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        energyOptional.invalidate();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        tag.putInt("Energy", energy);
        tag.putBoolean("Powered", powered);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        energy = tag.getInt("Energy");
        powered = tag.getBoolean("Powered");
    }
}