package com.Sacch.Sample_Block;

import com.Sacch.Sample_Block.block.SampleBlocks;
import com.Sacch.Sample_Block.blockentity.SampleBlockEntities;
import com.Sacch.Sample_Block.item.SampleCreativeTabs;
import com.Sacch.Sample_Block.item.SampleItems;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(SampleBlock.MOD_ID)
public class SampleBlock {
    public static final String MOD_ID = "sample_block";

    public SampleBlock() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        SampleBlocks.BLOCKS.register(modEventBus);
        SampleItems.ITEMS.register(modEventBus);
        SampleCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);
        SampleBlockEntities.BLOCK_ENTITIES.register(modEventBus);
    }
}