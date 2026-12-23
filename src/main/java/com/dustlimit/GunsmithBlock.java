package com.dustlimit;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class GunsmithBlock extends Block {
    private static final int[] PRICE = {10, 20, 35};

    public GunsmithBlock(Properties p) { super(p); }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        ItemStack held = player.getMainHandItem();

        if (held.getItem() instanceof GunItem) {
            int lvl = held.getOrCreateTag().getInt("upgrade");
            if (lvl >= PRICE.length) say(player, "Оружие улучшено до предела.");
            else if (pay(player, PRICE[lvl])) {
                held.getOrCreateTag().putInt("upgrade", lvl + 1);
                say(player, "Улучшение " + (lvl + 1) + " из 3: урон выше.");
            }
        } else if (held.isEmpty()) {
            if (pay(player, 6)) {
                player.getInventory().placeItemBackInInventory(new ItemStack(DustLimit.DYNAMITE.get(), 3));
                say(player, "Куплено 3 шашки динамита.");
            }
        } else say(player, "Возьми оружие для улучшения или освободи руку, чтобы купить динамит.");
        return InteractionResult.CONSUME;
    }

    private static boolean pay(Player player, int price) {
        Inventory inv = player.getInventory();
        if (inv.countItem(DustLimit.COIN.get()) < price) {
            say(player, "Нужно монет: " + price);
            return false;
        }
        inv.clearOrCountMatchingItems(s -> s.is(DustLimit.COIN.get()), price, player.inventoryMenu.getCraftSlots());
        return true;
    }

    private static void say(Player p, String t) { p.displayClientMessage(Component.literal(t), false); }
}
