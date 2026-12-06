package com.bromax.pestilence;

import com.bromax.pestilence.entity.afflicted.AfflictedFox;
import com.bromax.pestilence.entity.afflicted.AfflictedGoat;
import com.bromax.pestilence.entity.afflicted.AfflictedLlama;
import com.bromax.pestilence.entity.herald.BodySnatcher;
import com.bromax.pestilence.entity.herald.HeraldCaptain;
import com.bromax.pestilence.entity.herald.Penitent;
import com.bromax.pestilence.entity.herald.PlagueAlchemist;
import com.bromax.pestilence.entity.vermin.BloatedCarp;
import com.bromax.pestilence.entity.vermin.CarrionKite;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.List;
import java.util.function.Supplier;

import static com.bromax.pestilence.ModRegistry.ENTITIES;
import static com.bromax.pestilence.ModRegistry.ITEMS;

/** The 0.11 roster: new Afflicted hosts, water and air vermin, and four more Heralds. */
public final class RosterRegistry {
    private RosterRegistry() {}

    static void init() {}

    public static final DeferredHolder<EntityType<?>, EntityType<AfflictedFox>> AFFLICTED_FOX = mob("afflicted_fox", AfflictedFox::new, 0.6f, 0.7f);
    public static final DeferredHolder<EntityType<?>, EntityType<AfflictedGoat>> AFFLICTED_GOAT = mob("afflicted_goat", AfflictedGoat::new, 0.9f, 1.3f);
    public static final DeferredHolder<EntityType<?>, EntityType<AfflictedLlama>> AFFLICTED_LLAMA = mob("afflicted_llama", AfflictedLlama::new, 0.9f, 1.87f);
    public static final DeferredHolder<EntityType<?>, EntityType<HeraldCaptain>> HERALD_CAPTAIN = mob("herald_captain", HeraldCaptain::new, 0.6f, 1.95f);
    public static final DeferredHolder<EntityType<?>, EntityType<Penitent>> PENITENT = mob("penitent", Penitent::new, 0.7f, 1.95f);
    public static final DeferredHolder<EntityType<?>, EntityType<PlagueAlchemist>> PLAGUE_ALCHEMIST = mob("plague_alchemist", PlagueAlchemist::new, 0.6f, 1.95f);
    public static final DeferredHolder<EntityType<?>, EntityType<BodySnatcher>> BODY_SNATCHER = mob("body_snatcher", BodySnatcher::new, 0.6f, 1.95f);
    public static final DeferredHolder<EntityType<?>, EntityType<BloatedCarp>> BLOATED_CARP = mob("bloated_carp", BloatedCarp::new, 0.7f, 0.5f);
    public static final DeferredHolder<EntityType<?>, EntityType<CarrionKite>> CARRION_KITE = mob("carrion_kite", CarrionKite::new, 0.9f, 0.8f);

    public static final DeferredItem<Item> AFFLICTED_FOX_SPAWN_EGG = egg("afflicted_fox", AFFLICTED_FOX, 0x8a5a3a, 0x8c8a3a);
    public static final DeferredItem<Item> AFFLICTED_GOAT_SPAWN_EGG = egg("afflicted_goat", AFFLICTED_GOAT, 0x9a9282, 0x8c8a3a);
    public static final DeferredItem<Item> AFFLICTED_LLAMA_SPAWN_EGG = egg("afflicted_llama", AFFLICTED_LLAMA, 0x9a8a6a, 0x8c8a3a);
    public static final DeferredItem<Item> HERALD_CAPTAIN_SPAWN_EGG = egg("herald_captain", HERALD_CAPTAIN, 0x4a1e1a, 0x8f9ba3);
    public static final DeferredItem<Item> PENITENT_SPAWN_EGG = egg("penitent", PENITENT, 0x5a4a3a, 0x7a5432);
    public static final DeferredItem<Item> PLAGUE_ALCHEMIST_SPAWN_EGG = egg("plague_alchemist", PLAGUE_ALCHEMIST, 0x3a3a2a, 0x8aa050);
    public static final DeferredItem<Item> BODY_SNATCHER_SPAWN_EGG = egg("body_snatcher", BODY_SNATCHER, 0x1e1c1e, 0x6a5a48);
    public static final DeferredItem<Item> BLOATED_CARP_SPAWN_EGG = egg("bloated_carp", BLOATED_CARP, 0x6a6a4a, 0x9a9a6a);
    public static final DeferredItem<Item> CARRION_KITE_SPAWN_EGG = egg("carrion_kite", CARRION_KITE, 0x3a2e28, 0xb8a888);

    static void attributes(EntityAttributeCreationEvent event) {
        event.put(AFFLICTED_FOX.get(), AfflictedFox.createAttributes().build());
        event.put(AFFLICTED_GOAT.get(), AfflictedGoat.createAttributes().build());
        event.put(AFFLICTED_LLAMA.get(), AfflictedLlama.createAttributes().build());
        event.put(HERALD_CAPTAIN.get(), HeraldCaptain.createAttributes().build());
        event.put(PENITENT.get(), Penitent.createAttributes().build());
        event.put(PLAGUE_ALCHEMIST.get(), PlagueAlchemist.createAttributes().build());
        event.put(BODY_SNATCHER.get(), BodySnatcher.createAttributes().build());
        event.put(BLOATED_CARP.get(), BloatedCarp.createAttributes().build());
        event.put(CARRION_KITE.get(), CarrionKite.createAttributes().build());
    }

    static void spawnPlacements(RegisterSpawnPlacementsEvent event) {
        for (var type : List.<Supplier<? extends EntityType<? extends Monster>>>of(AFFLICTED_FOX, AFFLICTED_GOAT, AFFLICTED_LLAMA,
                HERALD_CAPTAIN, PENITENT, PLAGUE_ALCHEMIST, BODY_SNATCHER, CARRION_KITE)) {
            register(event, type.get());
        }
        event.register(BLOATED_CARP.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                BloatedCarp::checkSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private static <T extends Monster> void register(RegisterSpawnPlacementsEvent event, EntityType<T> type) {
        event.register(type, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private static <T extends Mob> DeferredHolder<EntityType<?>, EntityType<T>> mob(String name, EntityType.EntityFactory<T> factory, float w, float h) {
        return ENTITIES.register(name, () -> EntityType.Builder.of(factory, MobCategory.MONSTER).sized(w, h).clientTrackingRange(10)
                .build(Pestilence.MODID + ":" + name));
    }

    private static DeferredItem<Item> egg(String name, Supplier<? extends EntityType<? extends Mob>> type, int bg, int fg) {
        return ITEMS.register(name + "_spawn_egg", () -> new DeferredSpawnEggItem(type, bg, fg, new Item.Properties()));
    }
}
