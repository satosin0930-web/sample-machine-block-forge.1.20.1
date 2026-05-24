package com.Sacch.Sample_Block.item;

import com.Sacch.Sample_Block.SampleBlock;
import com.Sacch.Sample_Block.block.SampleBlocks;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class SampleItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, SampleBlock.MOD_ID);

    public static final RegistryObject<Item> SAMPLE_BLOCK = ITEMS.register("sample_block",

            () -> new BlockItem(SampleBlocks.SAMPLE_BLOCK.get(), new Item.Properties()));

    public static final RegistryObject<Item> SAMPLE_MACHINE_BLOCK = ITEMS.register("sample_machine_block",

            () -> new BlockItem(SampleBlocks.SAMPLE_MACHINE_BLOCK.get(), new Item.Properties()));
}