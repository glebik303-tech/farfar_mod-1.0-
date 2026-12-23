package com.dustlimit;

import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;

@Mod(DustLimit.ID)
public class DustLimit {
    public static final String ID = "dustlimit";
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);

    public static final RegistryObject<EntityType<SaltRaider>> RAIDER = ENTITIES.register("salt_raider",
            () -> EntityType.Builder.of(SaltRaider::new, MobCategory.MONSTER).sized(0.6F, 1.95F).build("salt_raider"));
    public static final RegistryObject<EntityType<SaltBaron>> BARON = ENTITIES.register("salt_baron",
            () -> EntityType.Builder.<SaltBaron>of(SaltBaron::new, MobCategory.MONSTER)
                    .sized(0.9F, 2.9F).build("salt_baron"));
    public static final RegistryObject<Item> REVOLVER = ITEMS.register("revolver",
            () -> new GunItem(6, 7F, 1, 0, 40, 8, 10, false));
    public static final RegistryObject<Item> SHOTGUN = ITEMS.register("shotgun",
            () -> new GunItem(2, 2.5F, 8, 0.07, 16, 16, 18, false));
    public static final RegistryObject<Item> HARPOON = ITEMS.register("harpoon_gun",
            () -> new GunItem(1, 5F, 1, 0, 24, 30, 30, true));
    public static final RegistryObject<Item> DYNAMITE = ITEMS.register("dynamite", DynamiteItem::new);
    public static final RegistryObject<EntityType<ThrownDynamite>> THROWN_DYNAMITE = ENTITIES.register("thrown_dynamite",
            () -> EntityType.Builder.<ThrownDynamite>of(ThrownDynamite::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10).build("thrown_dynamite"));
    public static final RegistryObject<Item> COIN = ITEMS.register("coin",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> RAIDER_EGG = ITEMS.register("salt_raider_spawn_egg",
            () -> new ForgeSpawnEggItem(RAIDER, 0xD8D2C4, 0x6B3F2A, new Item.Properties()));

    public static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    public static final RegistryObject<net.minecraft.world.level.block.Block> BOARD = BLOCKS.register("contract_board",
            () -> new BoardBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().strength(2.0F)));
    public static final RegistryObject<Item> BOARD_ITEM = ITEMS.register("contract_board",
            () -> new BlockItem(BOARD.get(), new Item.Properties()));
    public static final RegistryObject<Item> CAMP_KIT = ITEMS.register("camp_kit",
            () -> new CampKitItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<net.minecraft.world.level.block.Block> GUNSMITH = BLOCKS.register("gunsmith_bench",
            () -> new GunsmithBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().strength(2.0F)));
    public static final RegistryObject<Item> GUNSMITH_ITEM = ITEMS.register("gunsmith_bench",
            () -> new BlockItem(GUNSMITH.get(), new Item.Properties()));

    public DustLimit() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(this::onDeath);
        ENTITIES.register(bus);
        bus.addListener(this::attributes);
        bus.addListener(this::tabs);
    }

    private void attributes(EntityAttributeCreationEvent e) {
        e.put(RAIDER.get(), SaltRaider.createAttributes().build());
        e.put(BARON.get(), SaltBaron.baronAttributes().build());
    }

    private void tabs(BuildCreativeModeTabContentsEvent e) {
        if (e.getTabKey() == CreativeModeTabs.COMBAT) {
            e.accept(CAMP_KIT);
            e.accept(BOARD_ITEM);
            e.accept(REVOLVER);
            e.accept(SHOTGUN);
            e.accept(HARPOON);
            e.accept(DYNAMITE);
            e.accept(GUNSMITH_ITEM);
            e.accept(COIN);
            e.accept(RAIDER_EGG);
        }
    }

    private void onDeath(net.minecraftforge.event.entity.living.LivingDeathEvent e) {
        if (!(e.getEntity() instanceof SaltRaider r)
                || !(r.level() instanceof net.minecraft.server.level.ServerLevel level)) return;
        Contracts c = Contracts.get(level);
        if (c.active < 0 || c.left <= 0 || r.getPersistentData().getInt("dl_run") != c.run) return;
        c.left--;
        c.setDirty();
        String text = c.left > 0 ? "Осталось налётчиков: " + c.left : "Все повержены! Вернись к доске за наградой.";
        level.getServer().getPlayerList().broadcastSystemMessage(
                net.minecraft.network.chat.Component.literal(text), false);
    }
}
