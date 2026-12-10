package com.bromax.pestilence;

import com.bromax.pestilence.entity.scourge.AshSower;
import com.bromax.pestilence.entity.scourge.CarrionShroud;
import com.bromax.pestilence.entity.scourge.Cinderhound;
import com.bromax.pestilence.entity.scourge.GnawingRam;
import com.bromax.pestilence.entity.scourge.HurledEarth;
import com.bromax.pestilence.entity.scourge.MouldColossus;
import com.bromax.pestilence.entity.scourge.Rotbell;
import com.bromax.pestilence.entity.scourge.ScourgeMob;
import com.bromax.pestilence.entity.scourge.SootBomb;
import com.bromax.pestilence.entity.scourge.Stiltshade;
import com.bromax.pestilence.entity.scourge.SunkenHulk;
import com.bromax.pestilence.entity.scourge.WarrenTitan;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.function.Supplier;

import static com.bromax.pestilence.ModRegistry.ENTITIES;
import static com.bromax.pestilence.ModRegistry.ITEMS;

/** The Scourges (nine huge elites that Pestilent Forms ascend into, see world/Scourges) and the dead-cart (world/Carts). */
public final class ScourgeRegistry {
    private ScourgeRegistry() {}

    static void init() {}

    public static final DeferredHolder<EntityType<?>, EntityType<Stiltshade>> STILTSHADE = mob("stiltshade", Stiltshade::new, 1.4f, 5.0f);
    public static final DeferredHolder<EntityType<?>, EntityType<CarrionShroud>> CARRION_SHROUD = mob("carrion_shroud", CarrionShroud::new, 2.6f, 1.4f);
    public static final DeferredHolder<EntityType<?>, EntityType<Cinderhound>> CINDERHOUND = mob("cinderhound", Cinderhound::new, 1.6f, 1.8f);
    public static final DeferredHolder<EntityType<?>, EntityType<AshSower>> ASH_SOWER = mob("ash_sower", AshSower::new, 1.2f, 3.4f);
    public static final DeferredHolder<EntityType<?>, EntityType<MouldColossus>> MOULD_COLOSSUS = mob("mould_colossus", MouldColossus::new, 2.0f, 4.4f);
    public static final DeferredHolder<EntityType<?>, EntityType<Rotbell>> ROTBELL = mob("rotbell", Rotbell::new, 1.6f, 3.6f);
    public static final DeferredHolder<EntityType<?>, EntityType<WarrenTitan>> WARREN_TITAN = mob("warren_titan", WarrenTitan::new, 2.2f, 2.6f);
    public static final DeferredHolder<EntityType<?>, EntityType<GnawingRam>> GNAWING_RAM = mob("gnawing_ram", GnawingRam::new, 2.0f, 2.2f);

    public static final DeferredHolder<EntityType<?>, EntityType<SootBomb>> SOOT_BOMB = ENTITIES.register("soot_bomb",
            () -> EntityType.Builder.<SootBomb>of(SootBomb::new, MobCategory.MISC).sized(0.5f, 0.5f).clientTrackingRange(8).updateInterval(5)
                    .build(Pestilence.MODID + ":soot_bomb"));
    public static final DeferredHolder<EntityType<?>, EntityType<HurledEarth>> HURLED_EARTH = ENTITIES.register("hurled_earth",
            () -> EntityType.Builder.<HurledEarth>of(HurledEarth::new, MobCategory.MISC).sized(0.9f, 0.9f).clientTrackingRange(8).updateInterval(5)
                    .build(Pestilence.MODID + ":hurled_earth"));

    public static final DeferredHolder<EntityType<?>, EntityType<SunkenHulk>> SUNKEN_HULK = mob("sunken_hulk", SunkenHulk::new, 2.6f, 1.6f);
    public static final DeferredHolder<EntityType<?>, EntityType<com.bromax.pestilence.entity.PlagueCart>> PLAGUE_CART = ENTITIES.register("plague_cart",
            () -> EntityType.Builder.of(com.bromax.pestilence.entity.PlagueCart::new, MobCategory.MONSTER).sized(1.8f, 1.9f).clientTrackingRange(12)
                    .build(Pestilence.MODID + ":plague_cart"));

    public static final DeferredItem<Item> SUNKEN_HULK_SPAWN_EGG = egg("sunken_hulk", SUNKEN_HULK, 0x3a3226, 0x4a6a5a);
    public static final DeferredItem<Item> PLAGUE_CART_SPAWN_EGG = egg("plague_cart", PLAGUE_CART, 0x5a4632, 0xc8b898);
    public static final DeferredItem<Item> STILTSHADE_SPAWN_EGG = egg("stiltshade", STILTSHADE, 0x2c3024, 0x8a9258);
    public static final DeferredItem<Item> CARRION_SHROUD_SPAWN_EGG = egg("carrion_shroud", CARRION_SHROUD, 0x2a2420, 0x6b7340);
    public static final DeferredItem<Item> CINDERHOUND_SPAWN_EGG = egg("cinderhound", CINDERHOUND, 0x1d181a, 0xd86a28);
    public static final DeferredItem<Item> ASH_SOWER_SPAWN_EGG = egg("ash_sower", ASH_SOWER, 0x2a2326, 0x9a8a7a);
    public static final DeferredItem<Item> MOULD_COLOSSUS_SPAWN_EGG = egg("mould_colossus", MOULD_COLOSSUS, 0x463627, 0x9ad040);
    public static final DeferredItem<Item> ROTBELL_SPAWN_EGG = egg("rotbell", ROTBELL, 0x5a4632, 0x8a7a4a);
    public static final DeferredItem<Item> WARREN_TITAN_SPAWN_EGG = egg("warren_titan", WARREN_TITAN, 0x33281f, 0xb8908a);
    public static final DeferredItem<Item> GNAWING_RAM_SPAWN_EGG = egg("gnawing_ram", GNAWING_RAM, 0x4a3c32, 0x6a5a48);

    static void attributes(EntityAttributeCreationEvent event) {
        event.put(STILTSHADE.get(), Stiltshade.createAttributes().build());
        event.put(CARRION_SHROUD.get(), CarrionShroud.createAttributes().build());
        event.put(CINDERHOUND.get(), Cinderhound.createAttributes().build());
        event.put(ASH_SOWER.get(), AshSower.createAttributes().build());
        event.put(MOULD_COLOSSUS.get(), MouldColossus.createAttributes().build());
        event.put(ROTBELL.get(), Rotbell.createAttributes().build());
        event.put(WARREN_TITAN.get(), WarrenTitan.createAttributes().build());
        event.put(GNAWING_RAM.get(), GnawingRam.createAttributes().build());
        event.put(SUNKEN_HULK.get(), SunkenHulk.createAttributes().build());
        event.put(PLAGUE_CART.get(), com.bromax.pestilence.entity.PlagueCart.createAttributes().build());
    }

    private static <T extends ScourgeMob> DeferredHolder<EntityType<?>, EntityType<T>> mob(String name, EntityType.EntityFactory<T> factory, float w, float h) {
        return ENTITIES.register(name, () -> EntityType.Builder.of(factory, MobCategory.MONSTER).sized(w, h).clientTrackingRange(12)
                .build(Pestilence.MODID + ":" + name));
    }

    private static DeferredItem<Item> egg(String name, Supplier<? extends EntityType<? extends Mob>> type, int bg, int fg) {
        return ITEMS.register(name + "_spawn_egg", () -> new DeferredSpawnEggItem(type, bg, fg, new Item.Properties()));
    }
}
