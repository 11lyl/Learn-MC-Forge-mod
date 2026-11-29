package com.lyl.learnmod.tag;

import com.lyl.learnmod.LearnMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class ModItemTags {
    public static final TagKey<Item> SUGAR_TADS = bind("sugar_tags");
    private static TagKey<Item> bind(String pName){
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(LearnMod.MOD_ID,pName));
    }
}
