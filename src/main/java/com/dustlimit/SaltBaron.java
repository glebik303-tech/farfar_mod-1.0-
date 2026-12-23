package com.dustlimit;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class SaltBaron extends SaltRaider {
    public static final int EMERGE = 80;
    private static final EntityDataAccessor<Integer> RISING =
            SynchedEntityData.defineId(SaltBaron.class, EntityDataSerializers.INT);
    private final ServerBossEvent bar = new ServerBossEvent(Component.literal("Соляной Барон"),
            BossEvent.BossBarColor.WHITE, BossEvent.BossBarOverlay.NOTCHED_10);
    private boolean calledHelp;

    public SaltBaron(EntityType<? extends SaltBaron> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder baronAttributes() {
        return SaltRaider.createAttributes()
                .add(Attributes.MAX_HEALTH, 150).add(Attributes.MOVEMENT_SPEED, 0.23)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(RISING, 0);
    }

    public void startRising() { entityData.set(RISING, EMERGE); }
    public int rising() { return entityData.get(RISING); }

    @Override
    protected boolean isImmobile() { return rising() > 0 || super.isImmobile(); }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return rising() == 0 && super.hurt(source, amount);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) return;
        bar.setProgress(getHealth() / getMaxHealth());

        if (rising() > 0) {
            entityData.set(RISING, rising() - 1);
            level.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 0.2, getZ(), 8, 0.8, 0.1, 0.8, 0.02);
            if (rising() % 20 == 0) playSound(SoundEvents.GRAVEL_BREAK, 2.0F, 0.5F);
            return;
        }

        boolean angry = getHealth() < getMaxHealth() / 2;
        if (angry && !calledHelp) {
            calledHelp = true;
            for (int i = 0; i < 3; i++)
                DustLimit.RAIDER.get().spawn(level, blockPosition().offset(i - 1, 0, 2), MobSpawnType.EVENT);
        }
        // удар о землю: подпрыгни или отойди
        if (angry && tickCount % 100 == 0) {
            level.sendParticles(ParticleTypes.EXPLOSION, getX(), getY() + 0.2, getZ(), 12, 2.5, 0.1, 2.5, 0);
            playSound(SoundEvents.GENERIC_EXPLODE, 1.0F, 0.6F);
            for (Player p : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(5, 1, 5))) {
                if (!p.onGround()) continue;
                if (p.hurt(damageSources().mobAttack(this), 6.0F)) {
                    p.push(0, 0.6, 0);
                    p.hurtMarked = true;
                }
            }
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer p) { super.startSeenByPlayer(p); bar.addPlayer(p); }

    @Override
    public void stopSeenByPlayer(ServerPlayer p) { super.stopSeenByPlayer(p); bar.removePlayer(p); }

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        t.putBoolean("calledHelp", calledHelp);
        t.putInt("rising", rising());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        calledHelp = t.getBoolean("calledHelp");
        entityData.set(RISING, t.getInt("rising"));
    }
}
