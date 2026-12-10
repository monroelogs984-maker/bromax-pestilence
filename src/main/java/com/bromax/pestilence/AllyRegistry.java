package com.bromax.pestilence;

import com.bromax.pestilence.entity.ally.HallowedKnight;
import com.bromax.pestilence.entity.ally.Herbwife;
import com.bromax.pestilence.entity.ally.LazarettoNurse;
import com.bromax.pestilence.entity.ally.MendicantFriar;
import com.bromax.pestilence.entity.ally.Ratter;
import com.bromax.pestilence.entity.ally.Searcher;
import com.bromax.pestilence.entity.ally.Watchman;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.function.Supplier;

import static com.bromax.pestilence.ModRegistry.ENTITIES;
import static com.bromax.pestilence.ModRegistry.ITEMS;

/** The allies (see world/Allies): seven alongside the Plague Doctor. */
public final class AllyRegistry {
    private AllyRegistry() {}

    static void init() {}

    public static final DeferredHolder<EntityType<?>, EntityType<Watchman>> WATCHMAN = mob("watchman", Watchman::new, 0.6f, 1.95f);
    public static final DeferredHolder<EntityType<?>, EntityType<Ratter>> RATTER = mob("ratter", Ratter::new, 0.6f, 0.7f);
    public static final DeferredHolder<EntityType<?>, EntityType<Searcher>> SEARCHER = mob("searcher", Searcher::new, 0.6f, 1.95f);
    public static final DeferredHolder<EntityType<?>, EntityType<Herbwife>> HERBWIFE = mob("herbwife", Herbwife::new, 0.6f, 1.95f);
    public static final DeferredHolder<EntityType<?>, EntityType<MendicantFriar>> MENDICANT_FRIAR = mob("mendicant_friar", MendicantFriar::new, 0.6f, 1.95f);
    public static final DeferredHolder<EntityType<?>, EntityType<LazarettoNurse>> LAZARETTO_NURSE = mob("lazaretto_nurse", LazarettoNurse::new, 0.6f, 1.95f);
    public static final DeferredHolder<EntityType<?>, EntityType<HallowedKnight>> HALLOWED_KNIGHT = mob("hallowed_knight", HallowedKnight::new, 0.7f, 2.0f);

    public static final DeferredItem<Item> WATCHMAN_SPAWN_EGG = egg("watchman", WATCHMAN, 0x4a4036, 0xe8c86a);
    public static final DeferredItem<Item> RATTER_SPAWN_EGG = egg("ratter", RATTER, 0xc8b490, 0x6a4a30);
    public static final DeferredItem<Item> SEARCHER_SPAWN_EGG = egg("searcher", SEARCHER, 0x3a3a3a, 0xd8d0c0);
    public static final DeferredItem<Item> HERBWIFE_SPAWN_EGG = egg("herbwife", HERBWIFE, 0x4a5a3a, 0xa888c8);
    public static final DeferredItem<Item> MENDICANT_FRIAR_SPAWN_EGG = egg("mendicant_friar", MENDICANT_FRIAR, 0x5a4632, 0xd8c070);
    public static final DeferredItem<Item> LAZARETTO_NURSE_SPAWN_EGG = egg("lazaretto_nurse", LAZARETTO_NURSE, 0xd8d0c0, 0x8a2a24);
    public static final DeferredItem<Item> HALLOWED_KNIGHT_SPAWN_EGG = egg("hallowed_knight", HALLOWED_KNIGHT, 0xb8bcc4, 0xe8c86a);

    static void attributes(EntityAttributeCreationEvent event) {
        event.put(WATCHMAN.get(), Watchman.createAttributes().build());
        event.put(RATTER.get(), Ratter.createAttributes().build());
        event.put(SEARCHER.get(), Searcher.createAttributes().build());
        event.put(HERBWIFE.get(), WanderingTrader.createMobAttributes().build());
        event.put(MENDICANT_FRIAR.get(), WanderingTrader.createMobAttributes().build());
        event.put(LAZARETTO_NURSE.get(), LazarettoNurse.createAttributes().build());
        event.put(HALLOWED_KNIGHT.get(), HallowedKnight.createAttributes().build());
    }

    private static <T extends Mob> DeferredHolder<EntityType<?>, EntityType<T>> mob(String name, EntityType.EntityFactory<T> factory, float w, float h) {
        return ENTITIES.register(name, () -> EntityType.Builder.of(factory, MobCategory.CREATURE).sized(w, h).clientTrackingRange(10)
                .build(Pestilence.MODID + ":" + name));
    }

    private static DeferredItem<Item> egg(String name, Supplier<? extends EntityType<? extends Mob>> type, int bg, int fg) {
        return ITEMS.register(name + "_spawn_egg", () -> new DeferredSpawnEggItem(type, bg, fg, new Item.Properties()));
    }
}
