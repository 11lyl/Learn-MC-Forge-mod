package com.lyl.learnmod.item.custom;

import com.lyl.learnmod.tag.ModBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 矿物探测器（Prospector）。
 *
 * <p>用法：手持右键点击方块。</p>
 * <ul>
 *   <li>不潜行：以点击位置为中心横向扫 9x9，逐层向下，报出第一个矿；</li>
 *   <li>潜行：只扫点击位置正下方那一列。</li>
 * </ul>
 *
 * <p>这里每一处都对应旧版踩过的坑：</p>
 * <ul>
 *   <li>旧版用 {@code Screen.hasShiftDown()} 判断潜行 —— 那是客户端 GUI 类，服务端恒为
 *       false，所以分支永远走「不潜行」。现在用 {@link Player#isShiftKeyDown()}，
 *       这个值由客户端同步给服务端，两端一致。</li>
 *   <li>旧版循环上界 {@code i <= y + 64}：站在 Y=70 循环 134 次，站在 Y=-60 只循环 5 次，
 *       越深越扫不到。现在一律扫到 {@link Level#getMinBuildHeight()}（世界底部）。</li>
 *   <li>旧版 {@code break} 只跳出最内层 k 循环，i / j 继续转，同一个矿刷好几条消息。
 *       现在找到就直接 return。</li>
 *   <li>旧版拼字符串漏空格：{@code "Found" + name + " !"}。现在用 {@link Component#literal}
 *       串联，名字直接取方块的可翻译名称 {@code getBlock().getName()}。</li>
 *   <li>旧版扣耐久没判空、也不管创造模式。见 {@link #damageForUse}。</li>
 * </ul>
 */
public class ProspectorItem extends Item {

    /** 聊天栏提示用的翻译键，正文在 datagen 的 ModLangProvider 里出中英两份。 */
    private static final String MSG_FOUND = "message.learn_mod.prospector.found";
    private static final String MSG_NONE_AREA = "message.learn_mod.prospector.none_area";
    private static final String MSG_NONE_PRECISE = "message.learn_mod.prospector.none_precise";
    private static final String TOOLTIP_AREA = "tooltip.learn_mod.prospector.area";
    private static final String TOOLTIP_PRECISE = "tooltip.learn_mod.prospector.precise";

    /** 非潜行模式横扫半径：2 -> 5x5，4 -> 9x9。 */
    private static final int AREA_RADIUS = 4;

    public ProspectorItem(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public @NotNull InteractionResult useOn(@NotNull UseOnContext pContext) {
        Level level = pContext.getLevel();
        Player player = pContext.getPlayer();
        BlockPos clicked = pContext.getClickedPos();

        // 客户端只负责返回 SUCCESS 做挥手动画；扫描与提示全部在服务端做，避免两端各跑一遍。
        if (level.isClientSide || player == null) {
            return InteractionResult.SUCCESS;
        }

        boolean precise = player.isShiftKeyDown();
        BlockPos found = precise
                ? scanColumn(level, clicked)
                : scanArea(level, clicked);

        if (found != null) {
            BlockState state = level.getBlockState(found);
            player.sendSystemMessage(Component.translatable(MSG_FOUND,
                    state.getBlock().getName(),
                    found.getX(), found.getY(), found.getZ()));
        } else {
            player.sendSystemMessage(Component.translatable(precise ? MSG_NONE_PRECISE : MSG_NONE_AREA));
        }

        damageForUse(pContext, player);
        return InteractionResult.SUCCESS;
    }

    /**
     * 只扫点击位置正下方那一列。
     *
     * @return 命中的方块坐标，没找到返回 null
     */
    @Nullable
    private BlockPos scanColumn(Level level, BlockPos origin) {
        int bottom = level.getMinBuildHeight();
        for (int y = origin.getY(); y >= bottom; y--) {
            BlockPos pos = new BlockPos(origin.getX(), y, origin.getZ());
            BlockState state = level.getBlockState(pos);
            // isAir 短路：地下绝大多数格子是空气或石头，先花一次判断省掉标签查找
            if (!state.isAir() && state.is(ModBlockTags.ORE_TADS)) {
                return pos;
            }
        }
        return null;
    }

    /**
     * 横扫 origin 周围 (2*{@link #AREA_RADIUS}+1)² 的范围，逐层向下。
     *
     * <p>遍历顺序刻意做成「一层一层往下」：这样报出来的一定是离玩家最近的那层矿，
     * 而不是某个角落最深处的那块。</p>
     *
     * @return 命中的方块坐标，没找到返回 null
     */
    @Nullable
    private BlockPos scanArea(Level level, BlockPos origin) {
        int bottom = level.getMinBuildHeight();
        for (int y = origin.getY(); y >= bottom; y--) {
            for (int dx = -AREA_RADIUS; dx <= AREA_RADIUS; dx++) {
                for (int dz = -AREA_RADIUS; dz <= AREA_RADIUS; dz++) {
                    BlockPos pos = new BlockPos(origin.getX() + dx, y, origin.getZ() + dz);
                    BlockState state = level.getBlockState(pos);
                    if (!state.isAir() && state.is(ModBlockTags.ORE_TADS)) {
                        return pos;
                    }
                }
            }
        }
        return null;
    }

    /**
     * 扣一点耐久。
     *
     * <p>两道保护：{@code getPlayer()} 在命令方块 / 发射器触发时可能为 null，旧版直接
     * 拿去调用 {@code hurtAndBreak} 会 NPE；创造模式不该消耗耐久。</p>
     */
    private void damageForUse(UseOnContext pContext, @Nullable Player player) {
        if (!(player instanceof ServerPlayer serverPlayer) || serverPlayer.isCreative()) {
            return;
        }
        ItemStack stack = pContext.getItemInHand();
        stack.hurtAndBreak(1, serverPlayer, p -> p.broadcastBreakEvent(pContext.getHand()));
    }

    @Override
    public void appendHoverText(@NotNull ItemStack pStack, @Nullable Level pLevel,
                                @NotNull List<Component> pTooltip, @NotNull TooltipFlag pFlag) {
        pTooltip.add(Component.translatable(TOOLTIP_AREA));
        pTooltip.add(Component.translatable(TOOLTIP_PRECISE));
    }
}
