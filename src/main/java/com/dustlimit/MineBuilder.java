package com.dustlimit;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class MineBuilder {
    // floor: центр на уровне пола
    public static void build(ServerLevel level, BlockPos floor) {
        for (int x = -14; x <= 14; x++)
            for (int z = -14; z <= 14; z++) {
                if (x * x + z * z > 196) continue;
                set(level, floor.offset(x, -1, z), Blocks.STONE.defaultBlockState());
                set(level, floor.offset(x, 0, z), (level.random.nextInt(5) == 0
                        ? Blocks.CALCITE : Blocks.GRAVEL).defaultBlockState());
                for (int y = 1; y <= 9; y++) set(level, floor.offset(x, y, z), Blocks.AIR.defaultBlockState());
            }
        // деревянные крепи
        for (int z = -8; z <= 8; z += 8) {
            for (int y = 1; y <= 5; y++) {
                set(level, floor.offset(-7, y, z), Blocks.SPRUCE_LOG.defaultBlockState());
                set(level, floor.offset(7, y, z), Blocks.SPRUCE_LOG.defaultBlockState());
            }
            for (int x = -7; x <= 7; x++) set(level, floor.offset(x, 6, z), Blocks.SPRUCE_PLANKS.defaultBlockState());
            set(level, floor.offset(-6, 1, z), Blocks.LANTERN.defaultBlockState());
            set(level, floor.offset(6, 1, z), Blocks.LANTERN.defaultBlockState());
        }
        for (int z = -12; z <= 12; z++) set(level, floor.offset(3, 1, z), Blocks.RAIL.defaultBlockState());
        // соляные кучи как укрытия
        int[][] piles = {{-4, -4}, {-4, 5}, {5, -3}, {-10, 0}, {10, 4}};
        for (int[] p : piles) {
            set(level, floor.offset(p[0], 1, p[1]), Blocks.CALCITE.defaultBlockState());
            set(level, floor.offset(p[0] + 1, 1, p[1]), Blocks.CALCITE.defaultBlockState());
            set(level, floor.offset(p[0], 2, p[1]), Blocks.CALCITE.defaultBlockState());
        }
    }

    private static void set(ServerLevel level, BlockPos p, BlockState s) {
        level.setBlock(p, s, 3);
    }
}
