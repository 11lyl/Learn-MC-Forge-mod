package com.lyl.learnmod.tag;

import com.lyl.learnmod.LearnMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public class ModBlockTags {
    public static final TagKey<Block> ORE_TADS = create("ore_tags");
    private static TagKey<Block> create(String pName){
        return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(LearnMod.MOD_ID,pName));
    }

    private static TagKey<Block> createForgeTag(String pName){
        return TagKey.create(Registries.BLOCK,ResourceLocation.fromNamespaceAndPath("forge",pName));
    }
}
