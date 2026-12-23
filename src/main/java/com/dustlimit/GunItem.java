package com.dustlimit;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.*;
import java.util.function.Consumer;

public class GunItem extends Item {
    private final int max, pellets, cooldown, reloadTicks;
    private final float damage;
    private final double spread, range;
    private final boolean pulls;

    public GunItem(int max, float damage, int pellets, double spread, double range,
                   int cooldown, int reloadTicks, boolean pulls) {
        super(new Item.Properties().stacksTo(1));
        this.max = max; this.damage = damage; this.pellets = pellets; this.spread = spread;
        this.range = range; this.cooldown = cooldown; this.reloadTicks = reloadTicks; this.pulls = pulls;
    }

    private int ammo(ItemStack s) {
        CompoundTag t = s.getOrCreateTag();
        return t.contains("ammo") ? t.getInt("ammo") : max;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.consume(stack);
        CompoundTag tag = stack.getOrCreateTag();
        int ammo = ammo(stack);
        if (player.isShiftKeyDown() || ammo == 0) {
            if (ammo < max) tag.putBoolean("reloading", true);
            return InteractionResultHolder.consume(stack);
        }
        tag.putBoolean("reloading", false);
        tag.putInt("ammo", ammo - 1);
        player.getCooldowns().addCooldown(this, cooldown);
        shoot((ServerLevel) level, player, damage + 1.5F / pellets * tag.getInt("upgrade"));
        player.displayClientMessage(Component.literal((ammo - 1) + " / " + max), true);
        return InteractionResultHolder.consume(stack);
    }

    private void shoot(ServerLevel level, Player player, float perPellet) {
        Vec3 start = player.getEyePosition();
        // урон всех дробин по одной цели складывается
        Map<LivingEntity, Float> hits = new HashMap<>();
        for (int i = 0; i < pellets; i++) {
            Vec3 dir = player.getLookAngle().add(level.random.nextGaussian() * spread,
                    level.random.nextGaussian() * spread, level.random.nextGaussian() * spread).normalize();
            Vec3 end = start.add(dir.scale(range));
            HitResult block = level.clip(new ClipContext(start, end,
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            if (block.getType() != HitResult.Type.MISS) end = block.getLocation();
            EntityHitResult hit = ProjectileUtil.getEntityHitResult(level, player, start, end,
                    new AABB(start, end).inflate(1),
                    e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator());
            if (hit != null) {
                end = hit.getLocation();
                hits.merge((LivingEntity) hit.getEntity(), perPellet, Float::sum);
            }
            level.sendParticles(ParticleTypes.CRIT, end.x, end.y, end.z, 3, 0.05, 0.05, 0.05, 0.05);
        }
        hits.forEach((target, total) -> {
            if (target.hurt(level.damageSources().playerAttack(player), total)
                    && pulls && !(target instanceof SaltBaron)) {
                Vec3 pull = player.position().subtract(target.position()).normalize().scale(1.2);
                target.setDeltaMovement(pull.x, 0.4, pull.z);
                target.hurtMarked = true;
            }
        });
        Vec3 muzzle = start.add(player.getLookAngle().scale(1.2));
        level.sendParticles(ParticleTypes.SMOKE, muzzle.x, muzzle.y - 0.2, muzzle.z, 8, 0.05, 0.05, 0.05, 0.01);
        level.playSound(null, player.blockPosition(),
                pulls ? SoundEvents.CROSSBOW_SHOOT : SoundEvents.GENERIC_EXPLODE,
                SoundSource.PLAYERS, 0.6F, pellets > 1 ? 1.2F : 1.8F);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide || !(entity instanceof Player player)) return;
        CompoundTag tag = stack.getOrCreateTag();
        if (!tag.getBoolean("reloading")) return;
        if (!selected) { tag.putBoolean("reloading", false); return; }
        if (player.tickCount % reloadTicks != 0) return;
        int ammo = Math.min(max, ammo(stack) + 1);
        tag.putInt("ammo", ammo);
        if (ammo == max) tag.putBoolean("reloading", false);
        level.playSound(null, player.blockPosition(), SoundEvents.LEVER_CLICK, SoundSource.PLAYERS, 0.7F, 1.4F);
        player.displayClientMessage(Component.literal(ammo + " / " + max), true);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack a, ItemStack b, boolean slotChanged) {
        return slotChanged;
    }

    // анимации отдачи и перезарядки от первого лица
    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer player, HumanoidArm arm,
                    ItemStack stack, float partial, float equip, float swing) {
                int side = arm == HumanoidArm.RIGHT ? 1 : -1;
                pose.translate(side * 0.56F, -0.52F - equip * 0.6F, -0.72F);
                float kick = player.getCooldowns().getCooldownPercent(stack.getItem(), partial);
                kick *= kick;
                pose.translate(0, kick * 0.08F, kick * 0.2F);
                pose.mulPose(Axis.XP.rotationDegrees(kick * 25));
                if (stack.hasTag() && stack.getTag().getBoolean("reloading")) {
                    float wave = (float) Math.sin((player.tickCount + partial) / reloadTicks * Math.PI * 2);
                    pose.mulPose(Axis.ZP.rotationDegrees(side * (35 + wave * 8)));
                    pose.mulPose(Axis.XP.rotationDegrees(-15));
                }
                return true;
            }
        });
    }
}
