package com.Sacch.Sample_Block.item;

import com.Sacch.Sample_Block.SampleBlock;
import com.Sacch.Sample_Block.block.SampleBlocks;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class SampleCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SampleBlock.MOD_ID);

    public static final RegistryObject<CreativeModeTab> SAMPLE_TAB =
            CREATIVE_MODE_TABS.register("sample_tab", () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(SampleBlocks.SAMPLE_BLOCK.get()))
                    .title(Component.literal("Sample Block"))
                    .displayItems((parameters, output) -> {
                        output.accept(SampleItems.SAMPLE_BLOCK.get());
                        output.accept(SampleItems.SAMPLE_MACHINE_BLOCK.get());
                    })
                    .build());
}