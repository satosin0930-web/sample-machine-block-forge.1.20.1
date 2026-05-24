package com.Sacch.Sample_Block.blockentity;

import com.Sacch.Sample_Block.SampleBlock;
import com.Sacch.Sample_Block.block.SampleBlocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class SampleBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, SampleBlock.MOD_ID);

    public static final RegistryObject<BlockEntityType<SampleBlockEntity>> SAMPLE_BLOCK =
            BLOCK_ENTITIES.register("sample_block",
                    () -> BlockEntityType.Builder.of(
                            SampleBlockEntity::new,
                            SampleBlocks.SAMPLE_BLOCK.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<SampleMachineBlockEntity>>
            SAMPLE_MACHINE =
            BLOCK_ENTITIES.register("sample_machine",
                    () -> BlockEntityType.Builder.of(
                            SampleMachineBlockEntity::new,
                            SampleBlocks.SAMPLE_MACHINE_BLOCK.get()
                    ).build(null));
    //ブロックエンティティの登録。名前以外は前回のコピペでもよい
}