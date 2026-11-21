package com.lyl.learnmod.datagen;

import com.lyl.learnmod.LearnMod;
import com.lyl.learnmod.item.ModItems;
import com.lyl.learnmod.tag.ModItemTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

/**
 * 生成物品标签（data/learn_mod/tags/items/*.json）。
 *
 * <p>和方块标签一样，这里只负责「往标签里塞成员」，标签本身在 {@link ModItemTags} 里注册。</p>
 *
 * <p>注意构造器比物品标签的默认版本多一个 {@code CompletableFuture<TagLookup<Block>>}，
 * 那是方块标签的查询结果 —— 有了它才能用 {@code copy(方块标签, 物品标签)} 把方块标签整份复制成物品标签。</p>
 */
public class ModItemTagsProvider extends ItemTagsProvider {

    public ModItemTagsProvider(PackOutput output,
                               CompletableFuture<HolderLookup.Provider> lookupProvider,
                               CompletableFuture<TagsProvider.TagLookup<Block>> blockTags,
                               ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, blockTags, LearnMod.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(ModItemTags.SUGAR_TADS)
                .add(Items.BEETROOT)
                .add(ModItems.STRAWBERRY.get());
    }
}
