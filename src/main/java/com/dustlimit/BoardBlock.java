package com.dustlimit;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;

public class BoardBlock extends Block {
    public BoardBlock(Properties p) { super(p); }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        ServerLevel server = (ServerLevel) level;
        Contracts c = Contracts.get(server);

        if (c.active >= 0) {
            if (c.left <= 0) {
                player.getInventory().placeItemBackInInventory(
                        new ItemStack(DustLimit.COIN.get(), Contracts.REWARD[c.active]));
                say(player, "Заказ сдан! Награда: " + Contracts.REWARD[c.active]);
                c.active = -1;
            } else if (player.isShiftKeyDown()) {
                c.active = -1;
                say(player, "Заказ отменён.");
            } else {
                say(player, "Осталось налётчиков: " + c.left + ". Shift+ПКМ пустой рукой: отменить.");
            }
        } else if (player.isShiftKeyDown()) {
            c.selected = (c.selected + 1) % Contracts.NAMES.length;
            say(player, describe(c.selected));
        } else if (level.getDifficulty() == Difficulty.PEACEFUL) {
            say(player, "Выключи мирную сложность, иначе враги не появятся.");
        } else {
            start(server, pos, player, c);
        }
        c.setDirty();
        return InteractionResult.CONSUME;
    }

    private void start(ServerLevel level, BlockPos board, Player player, Contracts c) {
        double angle = level.random.nextDouble() * Math.PI * 2;
        int x = board.getX() + (int) (Math.cos(angle) * 45);
        int z = board.getZ() + (int) (Math.sin(angle) * 45);
        c.run++;
        if (c.selected == 3) { startBoss(level, x + (x - board.getX()), z + (z - board.getZ()), player, c); return; }
        int spawned = 0;
        for (int i = 0; i < Contracts.COUNT[c.selected]; i++) {
            BlockPos p = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    new BlockPos(x + level.random.nextInt(7) - 3, 0, z + level.random.nextInt(7) - 3));
            SaltRaider r = DustLimit.RAIDER.get().spawn(level, p, MobSpawnType.EVENT);
            if (r == null) continue;
            r.setPersistenceRequired();
            r.getPersistentData().putInt("dl_run", c.run);
            r.addEffect(new MobEffectInstance(MobEffects.GLOWING, 20 * 60 * 10));
            spawned++;
        }
        if (spawned == 0) { say(player, "Не удалось найти следы, попробуй ещё раз."); return; }
        c.active = c.selected;
        c.left = spawned;
        say(player, "Заказ принят. Следы ведут к X=" + x + ", Z=" + z);
    }

    private void startBoss(ServerLevel level, int x, int z, Player player, Contracts c) {
        level.getChunk(x >> 4, z >> 4); // загрузить местность, чтобы узнать высоту
        BlockPos floor = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                new BlockPos(x, 0, z)).below();
        MineBuilder.build(level, floor);
        SaltBaron baron = DustLimit.BARON.get().spawn(level, floor.above(), MobSpawnType.EVENT);
        if (baron == null) { say(player, "Барон не явился, попробуй ещё раз."); return; }
        baron.setPersistenceRequired();
        baron.getPersistentData().putInt("dl_run", c.run);
        baron.startRising();
        c.active = c.selected;
        c.left = 1;
        say(player, "Заброшенная шахта ждёт: X=" + x + ", Y=" + (floor.getY() + 1) + ", Z=" + z);
    }

    private static String describe(int i) {
        return Contracts.NAMES[i] + ": врагов " + Contracts.COUNT[i] + ", награда " + Contracts.REWARD[i];
    }

    private static void say(Player p, String text) {
        p.sendSystemMessage(Component.literal(text));
    }
}
