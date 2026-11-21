package com.lyl.learnmod.datagen;

import com.lyl.learnmod.LearnMod;
import com.lyl.learnmod.block.ModBlocks;
import com.lyl.learnmod.item.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.LanguageProvider;

/**
 * 生成语言文件（assets/learn_mod/lang/&lt;locale&gt;.json）。
 *
 * <p>同一个类传入不同 locale 就能出不同语言，所以中英文各 new 一次。</p>
 */
public class ModLangProvider extends LanguageProvider {

    private final String locale;

    public ModLangProvider(PackOutput output, String locale) {
        super(output, LearnMod.MOD_ID, locale);
        this.locale = locale;
    }

    @Override
    protected void addTranslations() {
        if ("zh_cn".equals(locale)) {
            // ---------- 物品 ----------
            addItem(ModItems.LEAD, "铅");
            addItem(ModItems.GRAPHITE, "石墨");
            addItem(ModItems.META_GLASS, "钢化玻璃");
            addItem(ModItems.PHASE_FABRIC, "相织布");
            addItem(ModItems.PLASTANIUM, "塑钢");
            addItem(ModItems.CHEESE, "奶酪");
            addItem(ModItems.CORN, "玉米");
            addItem(ModItems.STRAWBERRY, "草莓");
            addItem(ModItems.ANTHRACITE, "无烟煤");
            addItem(ModItems.PROSPECTOR, "矿物探测器");

            // ---------- 矿物探测器的聊天提示 / 物品说明 ----------
            add("message.learn_mod.prospector.found", "发现 %1$s @ %2$s, %3$s, %4$s");
            add("message.learn_mod.prospector.none_area", "下方 9x9 范围内没有发现矿物。");
            add("message.learn_mod.prospector.none_precise", "正下方没有发现矿物。");
            add("tooltip.learn_mod.prospector.area", "右键方块：扫描下方 9x9 范围");
            add("tooltip.learn_mod.prospector.precise", "潜行右键：只扫描正下方一列");

            // ---------- 方块 ----------
            addBlock(ModBlocks.LEAD_ORE, "铅矿石");
            addBlock(ModBlocks.GRAPHITE_ORE, "石墨矿石");
            addBlock(ModBlocks.LEAD_CRYSTAL, "铅晶簇");
            addBlock(ModBlocks.PHASE_FABRIC_WALL, "相织布墙");
            addBlock(ModBlocks.PLASTANIUM_WALL, "塑钢墙");
            addBlock(ModBlocks.COPPER_WALL, "铜墙");

            // ---------- 创造模式标签页 ----------
            add("itemGroup.mindustry_tab", "像素工厂");
            add("itemGroup.learnmod_tab", "Learn Mod");

        } else {
            // ---------- items ----------
            addItem(ModItems.LEAD, "Lead");
            addItem(ModItems.GRAPHITE, "Graphite");
            addItem(ModItems.META_GLASS, "Meta Glass");
            addItem(ModItems.PHASE_FABRIC, "Phase Fabric");
            addItem(ModItems.PLASTANIUM, "Plastanium");
            addItem(ModItems.CHEESE, "Cheese");
            addItem(ModItems.CORN, "Corn");
            addItem(ModItems.STRAWBERRY, "Strawberry");
            addItem(ModItems.ANTHRACITE, "Anthracite");
            addItem(ModItems.PROSPECTOR, "Prospector");

            // ---------- prospector messages / tooltip ----------
            add("message.learn_mod.prospector.found", "Found %1$s @ %2$s, %3$s, %4$s");
            add("message.learn_mod.prospector.none_area", "No ore found in the 9x9 area below.");
            add("message.learn_mod.prospector.none_precise", "No ore found straight down.");
            add("tooltip.learn_mod.prospector.area", "Right-click a block: scan the 9x9 area below");
            add("tooltip.learn_mod.prospector.precise", "Sneak + right-click: scan only the column below");

            // ---------- blocks ----------
            addBlock(ModBlocks.LEAD_ORE, "Lead Ore");
            addBlock(ModBlocks.GRAPHITE_ORE, "Graphite Ore");
            addBlock(ModBlocks.LEAD_CRYSTAL, "Lead Crystal Cluster");
            addBlock(ModBlocks.PHASE_FABRIC_WALL, "Phase Fabric Wall");
            addBlock(ModBlocks.PLASTANIUM_WALL, "Plastanium Wall");
            addBlock(ModBlocks.COPPER_WALL, "Copper Wall");

            // ---------- creative tab ----------
            add("itemGroup.mindustry_tab", "Mindustry Tab");
            add("itemGroup.learnmod_tab", "Learn Mod");
        }
    }
}
