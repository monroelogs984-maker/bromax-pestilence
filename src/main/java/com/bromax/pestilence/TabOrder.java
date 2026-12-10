package com.bromax.pestilence;

import java.util.List;

/**
 * The creative tab's order, by what things are for: the doctor's kit, remedies and herbs, fighting the
 * plague, Hallowed then Blightborn gear, trinkets, votives, working blocks, the plague's own blocks,
 * spoils, then spawn eggs by class (Ally, Vermin, Afflicted, Herald, Plague, Form, Scourge, Boss).
 * A GameTest fails if an item is missing here: add new items where they belong.
 */
public final class TabOrder {
    private TabOrder() {}

    public static final List<String> ORDER = List.of(
            "plague_mask", "doctors_coat", "doctors_trousers", "doctors_boots", "physicians_kit", "mortar_and_pestle",
            "lancet", "leech_jar", "censer", "pomander", "physicians_monocle", "rat_tail_bracelet", "plaguebane_amulet",
            "four_thieves_vinegar", "plague_poultice", "wormwood_tincture", "herbal_broth", "theriac", "vinegar_bandage",
            "garlic", "dried_garlic", "rue", "dried_rue", "sage", "dried_sage", "wormwood", "dried_wormwood", "rosemary",
            "dried_rosemary", "quicklime", "quicklime_bomb", "fumigation_bomb", "hallowed_water", "pyre_torch", "consecrated_cleaver",
            "bone_saw", "censer_flail", "gravediggers_spade", "hallowed_steel", "hallowed_sallet", "hallowed_brigandine",
            "hallowed_cuisses", "hallowed_sabatons", "hallowed_falchion", "hallowed_morning_star", "hallowed_bill",
            "hallowed_quarrel", "blightmass", "blightborn_cowl", "blightborn_husk", "blightborn_greaves", "blightborn_treads",
            "blightborn_gnawblade", "blightborn_thresher", "blightborn_reaper", "toadstone_ring", "bezoar_stone", "abracadabra_amulet",
            "vinegar_sponge", "pilgrims_lantern", "mourning_brooch", "ratcatchers_bell", "physicians_satchel", "reliquary",
            "blight_seed", "gnawing_ring", "mould_garland", "tallow_votive", "herbal_votive", "hallowed_votive", "apothecary_table",
            "drying_rack", "herb_brazier", "pyre", "plague_cross", "crypt_seal", "watch_ledger", "votive_shrine", "blighted_soil",
            "withered_leaves", "infested_dirt", "infested_stone", "infested_cobblestone", "infested_sand", "infested_gravel", "infested_mud", "infested_log", "plague_fungus", "plague_mould", "plague_ash", "plague_scum", "rotten_planks", "rotten_hay", "rat_burrow",
            "rat_warren", "plague_pit", "miasma_well", "rat_tail", "pestilent_ichor", "form_remains", "surgeons_steel",
            "shrouded_corpse", "tainted_rations", "tainted_fish", "rat_crown", "heart_of_pestilence", "plague_doctor_spawn_egg", "watchman_spawn_egg", "ratter_spawn_egg", "searcher_spawn_egg", "herbwife_spawn_egg",
            "mendicant_friar_spawn_egg", "lazaretto_nurse_spawn_egg", "hallowed_knight_spawn_egg",
            "plague_rat_spawn_egg", "sewer_rat_spawn_egg", "bloated_rat_spawn_egg", "burrower_rat_spawn_egg", "rat_swarm_spawn_egg",
            "flea_cloud_spawn_egg", "fly_swarm_spawn_egg", "carrion_crow_spawn_egg", "carrion_kite_spawn_egg", "bloated_carp_spawn_egg",
            "afflicted_villager_spawn_egg", "afflicted_cow_spawn_egg", "afflicted_pig_spawn_egg", "afflicted_sheep_spawn_egg",
            "afflicted_chicken_spawn_egg", "afflicted_horse_spawn_egg", "afflicted_wolf_spawn_egg", "afflicted_fox_spawn_egg",
            "afflicted_goat_spawn_egg", "afflicted_llama_spawn_egg", "plague_bearer_spawn_egg", "gravedigger_spawn_egg",
            "flagellant_spawn_egg", "censer_monk_spawn_egg", "ratcatcher_spawn_egg", "mourner_spawn_egg", "bone_collector_spawn_egg",
            "miasma_wraith_spawn_egg", "pustule_spawn_egg", "body_snatcher_spawn_egg", "herald_captain_spawn_egg",
            "penitent_spawn_egg", "plague_alchemist_spawn_egg", "death_knell_spawn_egg", "plague_cart_spawn_egg", "miasma_clot_spawn_egg",
            "gnawing_mass_spawn_egg", "choking_shade_spawn_egg", "blackened_spawn_egg", "mouldhusk_spawn_egg", "stiltshade_spawn_egg",
            "carrion_shroud_spawn_egg", "cinderhound_spawn_egg", "ash_sower_spawn_egg", "mould_colossus_spawn_egg",
            "rotbell_spawn_egg", "warren_titan_spawn_egg", "gnawing_ram_spawn_egg", "sunken_hulk_spawn_egg", "rat_king_spawn_egg",
            "gravewarden_spawn_egg", "pale_rider_spawn_egg", "black_bloom_spawn_egg");
}
