package com.dustlimit;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;

public class CampKitItem extends Item {
    public CampKitItem(Properties p) { super(p); }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        if (level.isClientSide) return InteractionResult.SUCCESS;
        BlockPos c = ctx.getClickedPos();

        for (int x = -5; x <= 5; x++)
            for (int z = -5; z <= 5; z++)
                if (x * x + z * z <= 30)
                    level.setBlockAndUpdate(c.offset(x, 0, z), Blocks.COARSE_DIRT.defaultBlockState());

        place(level, c.offset(0, 1, 0), Blocks.CAMPFIRE.defaultBlockState());
        for (int i = -1; i <= 1; i++) {
            place(level, c.offset(i, 1, 2), Blocks.SPRUCE_SLAB.defaultBlockState());
            place(level, c.offset(-2, 1, i), Blocks.SPRUCE_SLAB.defaultBlockState());
        }
        // повозка
        for (int i = -1; i <= 1; i++) {
            place(level, c.offset(4, 2, i), Blocks.SPRUCE_PLANKS.defaultBlockState());
            place(level, c.offset(4, 3, i), Blocks.WHITE_WOOL.defaultBlockState());
        }
        place(level, c.offset(4, 1, -1), Blocks.SPRUCE_FENCE.defaultBlockState());
        place(level, c.offset(4, 1, 1), Blocks.SPRUCE_FENCE.defaultBlockState());
        place(level, c.offset(3, 1, 3), Blocks.BARREL.defaultBlockState());
        place(level, c.offset(0, 1, -4), DustLimit.BOARD.get().defaultBlockState());

        place(level, c.offset(-3, 1, -3), DustLimit.GUNSMITH.get().defaultBlockState());
        ctx.getItemInHand().shrink(1);
        return InteractionResult.CONSUME;
    }

    // ставим только в пустое место, чтобы не ломать постройки
    private static void place(Level level, BlockPos p, BlockState s) {
        if (level.getBlockState(p).canBeReplaced()) level.setBlockAndUpdate(p, s);
    }
}
