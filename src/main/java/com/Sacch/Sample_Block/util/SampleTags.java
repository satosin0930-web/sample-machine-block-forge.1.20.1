package com.Sacch.Sample_Block.util;

import com.Sacch.Sample_Block.SampleBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public class SampleTags {
    public static final TagKey<Block> MACHINE_MINE_BLACKLIST =
            TagKey.create(
                    Registries.BLOCK,
                    new ResourceLocation(SampleBlock.MOD_ID, "machine_mine_blacklist")
            );
}