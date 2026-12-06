package com.bromax.pestilence;

import com.bromax.pestilence.gear.BlightbornArmorItem;
import com.bromax.pestilence.gear.BlightbornWeaponItem;
import com.bromax.pestilence.gear.HallowedArmorItem;
import com.bromax.pestilence.gear.HallowedQuarrelItem;
import com.bromax.pestilence.gear.HallowedWeaponItem;
import com.bromax.pestilence.gear.TrinketItem;
import com.bromax.pestilence.gear.VinegarBandageItem;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.EnumMap;
import java.util.List;

import static com.bromax.pestilence.ModRegistry.ARMOR_MATERIALS;
import static com.bromax.pestilence.ModRegistry.ITEMS;

/**
 * The 0.11 gear. Two tiers: Hallowed (forged to fight the plague) and Blightborn (grown with it,
 * and alive); the trinkets of plague doctors and their age; and a few goodies.
 */
public final class GearRegistry {
    private GearRegistry() {}

    static void init() {
        RosterRegistry.init();
    }

    static void attributes(EntityAttributeCreationEvent event) {
        RosterRegistry.attributes(event);
    }

    // ---- materials ---------------------------------------------------------------------------

    /** Steel quenched in quicklime and herb oil at the Apothecary Table. */
    public static final DeferredItem<Item> HALLOWED_STEEL = ITEMS.register("hallowed_steel", () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    /** Form remains and ichor knit together: the living stuff Blightborn gear grows from. */
    public static final DeferredItem<Item> BLIGHTMASS = ITEMS.register("blightmass", () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> HALLOWED_MATERIAL = ARMOR_MATERIALS.register("hallowed", () -> {
        EnumMap<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
        defense.put(ArmorItem.Type.HELMET, 3);
        defense.put(ArmorItem.Type.CHESTPLATE, 7);
        defense.put(ArmorItem.Type.LEGGINGS, 5);
        defense.put(ArmorItem.Type.BOOTS, 2);
        defense.put(ArmorItem.Type.BODY, 7);
        return new ArmorMaterial(defense, 14, SoundEvents.ARMOR_EQUIP_IRON, () -> Ingredient.of(HALLOWED_STEEL.get()),
                List.of(new ArmorMaterial.Layer(Pestilence.id("hallowed"))), 1.5f, 0f);
    });

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> BLIGHTBORN_MATERIAL = ARMOR_MATERIALS.register("blightborn", () -> {
        EnumMap<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
        defense.put(ArmorItem.Type.HELMET, 2);
        defense.put(ArmorItem.Type.CHESTPLATE, 6);
        defense.put(ArmorItem.Type.LEGGINGS, 5);
        defense.put(ArmorItem.Type.BOOTS, 2);
        defense.put(ArmorItem.Type.BODY, 6);
        return new ArmorMaterial(defense, 12, SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.of(BLIGHTMASS.get()),
                List.of(new ArmorMaterial.Layer(Pestilence.id("blightborn"))), 0f, 0f);
    });

    // ---- Hallowed ------------------------------------------------------------------------------

    public static final DeferredItem<Item> HALLOWED_SALLET = hallowed("hallowed_sallet", ArmorItem.Type.HELMET);
    public static final DeferredItem<Item> HALLOWED_BRIGANDINE = hallowed("hallowed_brigandine", ArmorItem.Type.CHESTPLATE);
    public static final DeferredItem<Item> HALLOWED_CUISSES = hallowed("hallowed_cuisses", ArmorItem.Type.LEGGINGS);
    public static final DeferredItem<Item> HALLOWED_SABATONS = hallowed("hallowed_sabatons", ArmorItem.Type.BOOTS);
    public static final DeferredItem<Item> HALLOWED_FALCHION = ITEMS.register("hallowed_falchion",
            () -> new HallowedWeaponItem(HallowedWeaponItem.Kind.FALCHION, new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> HALLOWED_MORNING_STAR = ITEMS.register("hallowed_morning_star",
            () -> new HallowedWeaponItem(HallowedWeaponItem.Kind.MORNING_STAR, new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> HALLOWED_BILL = ITEMS.register("hallowed_bill",
            () -> new HallowedWeaponItem(HallowedWeaponItem.Kind.BILL, new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> HALLOWED_QUARREL = ITEMS.register("hallowed_quarrel", () -> new HallowedQuarrelItem(new Item.Properties()));
    /** Thrown flask of quicklimed holy water: see ThrownBomb. */
    public static final DeferredItem<Item> HALLOWED_WATER = ITEMS.register("hallowed_water", () -> new com.bromax.pestilence.item.BombItem(new Item.Properties().stacksTo(16)));

    // ---- Blightborn ----------------------------------------------------------------------------

    public static final DeferredItem<Item> BLIGHTBORN_COWL = blightborn("blightborn_cowl", ArmorItem.Type.HELMET);
    public static final DeferredItem<Item> BLIGHTBORN_HUSK = blightborn("blightborn_husk", ArmorItem.Type.CHESTPLATE);
    public static final DeferredItem<Item> BLIGHTBORN_GREAVES = blightborn("blightborn_greaves", ArmorItem.Type.LEGGINGS);
    public static final DeferredItem<Item> BLIGHTBORN_TREADS = blightborn("blightborn_treads", ArmorItem.Type.BOOTS);
    public static final DeferredItem<Item> BLIGHTBORN_GNAWBLADE = ITEMS.register("blightborn_gnawblade",
            () -> new BlightbornWeaponItem(BlightbornWeaponItem.Kind.GNAWBLADE, new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> BLIGHTBORN_THRESHER = ITEMS.register("blightborn_thresher",
            () -> new BlightbornWeaponItem(BlightbornWeaponItem.Kind.THRESHER, new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> BLIGHTBORN_REAPER = ITEMS.register("blightborn_reaper",
            () -> new BlightbornWeaponItem(BlightbornWeaponItem.Kind.REAPER, new Item.Properties().rarity(Rarity.UNCOMMON)));

    // ---- trinkets ------------------------------------------------------------------------------

    public static final DeferredItem<Item> TOADSTONE_RING = trinket("toadstone_ring", Rarity.UNCOMMON);
    public static final DeferredItem<Item> BEZOAR_STONE = trinket("bezoar_stone", Rarity.RARE);
    public static final DeferredItem<Item> ABRACADABRA_AMULET = trinket("abracadabra_amulet", Rarity.UNCOMMON);
    public static final DeferredItem<Item> VINEGAR_SPONGE = trinket("vinegar_sponge", Rarity.COMMON);
    public static final DeferredItem<Item> PILGRIMS_LANTERN = trinket("pilgrims_lantern", Rarity.UNCOMMON);
    public static final DeferredItem<Item> MOURNING_BROOCH = trinket("mourning_brooch", Rarity.UNCOMMON);
    public static final DeferredItem<Item> RATCATCHERS_BELL = trinket("ratcatchers_bell", Rarity.COMMON);
    public static final DeferredItem<Item> PHYSICIANS_SATCHEL = trinket("physicians_satchel", Rarity.UNCOMMON);
    public static final DeferredItem<Item> RELIQUARY = trinket("reliquary", Rarity.RARE);
    public static final DeferredItem<Item> BLIGHT_SEED = ITEMS.register("blight_seed", () -> new TrinketItem.Alive(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> GNAWING_RING = trinket("gnawing_ring", Rarity.UNCOMMON);
    public static final DeferredItem<Item> MOULD_GARLAND = trinket("mould_garland", Rarity.UNCOMMON);

    // ---- goodies -------------------------------------------------------------------------------

    public static final DeferredItem<Item> VINEGAR_BANDAGE = ITEMS.register("vinegar_bandage", () -> new VinegarBandageItem(new Item.Properties().stacksTo(16)));

    private static DeferredItem<Item> hallowed(String name, ArmorItem.Type type) {
        return ITEMS.register(name, () -> new HallowedArmorItem(HALLOWED_MATERIAL, type,
                new Item.Properties().durability(type.getDurability(28)).rarity(Rarity.UNCOMMON)));
    }

    private static DeferredItem<Item> blightborn(String name, ArmorItem.Type type) {
        return ITEMS.register(name, () -> new BlightbornArmorItem(BLIGHTBORN_MATERIAL, type,
                new Item.Properties().durability(type.getDurability(24)).rarity(Rarity.UNCOMMON)));
    }

    private static DeferredItem<Item> trinket(String name, Rarity rarity) {
        return ITEMS.register(name, () -> new TrinketItem(new Item.Properties().stacksTo(1).rarity(rarity), false));
    }
}
