package com.dustlimit;

import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

public class ThrownDynamite extends ThrowableItemProjectile {
    public ThrownDynamite(EntityType<? extends ThrownDynamite> type, Level level) { super(type, level); }

    public ThrownDynamite(EntityType<? extends ThrownDynamite> type, LivingEntity owner, Level level) {
        super(type, owner, level);
    }

    @Override
    protected Item getDefaultItem() { return DustLimit.DYNAMITE.get(); }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (!level().isClientSide) {
            // ранит существ, но не ломает блоки
            level().explode(this, getX(), getY(), getZ(), 3.0F, Level.ExplosionInteraction.NONE);
            discard();
        }
    }
}
