package com.dustlimit;

import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

public class DynamiteItem extends Item {
    public DynamiteItem() { super(new Item.Properties().stacksTo(16)); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            ThrownDynamite d = new ThrownDynamite(DustLimit.THROWN_DYNAMITE.get(), player, level);
            d.setItem(stack);
            d.shootFromRotation(player, player.getXRot(), player.getYRot(), 0, 1.1F, 1.0F);
            level.addFreshEntity(d);
            player.getCooldowns().addCooldown(this, 30);
            if (!player.getAbilities().instabuild) stack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
