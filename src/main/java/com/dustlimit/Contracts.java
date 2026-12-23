package com.dustlimit;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

// Один общий заказ на мир, чтобы команда выполняла его вместе
public class Contracts extends SavedData {
    public static final String[] NAMES = {"Бродяги у тракта", "Банда Белого Колодца", "Большая облава", "Соляной Барон"};
    public static final int[] COUNT = {3, 5, 8, 1};
    public static final int[] REWARD = {8, 15, 30, 50};

    public int selected = 0;
    public int active = -1;
    public int left = 0;
    public int run = 0; // номер вылазки: враги из отменённых заказов не засчитываются

    public static Contracts get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage()
                .computeIfAbsent(Contracts::load, Contracts::new, "dustlimit_contracts");
    }

    private static Contracts load(CompoundTag t) {
        Contracts c = new Contracts();
        c.selected = t.getInt("selected");
        c.active = t.getInt("active");
        c.left = t.getInt("left");
        c.run = t.getInt("run");
        return c;
    }

    @Override
    public CompoundTag save(CompoundTag t) {
        t.putInt("selected", selected);
        t.putInt("active", active);
        t.putInt("left", left);
        t.putInt("run", run);
        return t;
    }
}
