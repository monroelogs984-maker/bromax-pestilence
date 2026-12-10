package com.bromax.pestilence;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/**
 * The 0.11 "dangers" (ideas taken from Scape and Run: Parasites, made readable): the spawn budget,
 * phase pacing, the world-denial ladder, contagion among animals, tougher elites, Death-Knells,
 * the plague's memory, Hunts, Omens, Maturity, Plague Zones, growing fallen villages, votives and
 * attrition. Its own file (bromaxpestilence-dangers.toml) so the original config stays readable.
 * Per-phase lists are indexed by phase: the first value is phase 0.
 */
public final class DangerConfig {
    public static final ModConfigSpec SPEC;

    // spawn budget
    public static final ModConfigSpec.ConfigValue<List<? extends Double>> SPAWN_RATIOS;
    public static final ModConfigSpec.IntValue BUDGET_RADIUS;
    public static final ModConfigSpec.BooleanValue REPLACE_VANILLA;
    public static final ModConfigSpec.DoubleValue ZONE_SPAWN_MULTIPLIER;

    // pacing
    public static final ModConfigSpec.IntValue PHASE_MIN_TICKS;
    public static final ModConfigSpec.ConfigValue<List<? extends Double>> PASSIVE_PER_MINUTE;

    // denial
    public static final ModConfigSpec.BooleanValue DENIAL;
    public static final ModConfigSpec.ConfigValue<List<? extends Double>> FISHING_ROT;
    public static final ModConfigSpec.ConfigValue<List<? extends Double>> CROP_STUNT;
    public static final ModConfigSpec.IntValue NO_LOOT_PHASE;
    public static final ModConfigSpec.IntValue HEAL_PENALTY_PHASE;
    public static final ModConfigSpec.DoubleValue HEAL_PENALTY;
    public static final ModConfigSpec.IntValue ANIMAL_STOP_PHASE;
    public static final ModConfigSpec.IntValue ANIMAL_STOP_RADIUS;

    // contagion among animals
    public static final ModConfigSpec.BooleanValue MOB_CONTAGION;
    public static final ModConfigSpec.ConfigValue<List<? extends Double>> SICK_SPAWNS;
    public static final ModConfigSpec.DoubleValue CONVERT_ON_KILL;

    // elites
    public static final ModConfigSpec.DoubleValue REGEN_GREATER;
    public static final ModConfigSpec.DoubleValue REGEN_PESTILENT;
    public static final ModConfigSpec.DoubleValue REGEN_BOSS;
    public static final ModConfigSpec.IntValue MIN_HITS;

    // death-knells
    public static final ModConfigSpec.BooleanValue KNELLS;
    public static final ModConfigSpec.ConfigValue<List<? extends Double>> KNELL_CHANCE;
    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> KNELL_STAGE_TICKS;
    public static final ModConfigSpec.IntValue KNELL_CALL_INTERVAL;
    public static final ModConfigSpec.DoubleValue POINTS_KNELL_STAGE;
    public static final ModConfigSpec.DoubleValue POINTS_KNELL_KILLED;

    // memory
    public static final ModConfigSpec.BooleanValue MEMORY;
    public static final ModConfigSpec.IntValue MEMORY_THRESHOLD;
    public static final ModConfigSpec.DoubleValue MEMORY_DECAY;
    public static final ModConfigSpec.IntValue MEMORY_STACKS;

    // hunts
    public static final ModConfigSpec.BooleanValue HUNTS;
    public static final ModConfigSpec.IntValue HUNT_THRESHOLD;
    public static final ModConfigSpec.IntValue HUNT_MIN_PHASE;
    public static final ModConfigSpec.DoubleValue HUNT_DECAY;

    // omens
    public static final ModConfigSpec.BooleanValue OMENS;
    public static final ModConfigSpec.DoubleValue OMEN_CHANCE;
    public static final ModConfigSpec.IntValue OMEN_TICKS;
    public static final ModConfigSpec.IntValue OMEN_COOLDOWN;

    // maturity
    public static final ModConfigSpec.BooleanValue MATURITY;
    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> MATURITY_TICKS;

    // zones
    public static final ModConfigSpec.BooleanValue ZONES;
    public static final ModConfigSpec.IntValue ZONE_BASE;
    public static final ModConfigSpec.IntValue ZONE_PER_DAY;
    public static final ModConfigSpec.IntValue ZONE_MAX;
    public static final ModConfigSpec.IntValue ZONE_PENALTY_PHASE;

    // fallen villages
    public static final ModConfigSpec.BooleanValue FALLEN_GROWTH;
    public static final ModConfigSpec.DoubleValue FALLEN_BUFF_PER_POINT;
    public static final ModConfigSpec.IntValue RAID_MIN_POINTS;

    // votives
    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> VOTIVE_MINUTES;
    public static final ModConfigSpec.IntValue VOTIVE_MAX_MINUTES;
    public static final ModConfigSpec.IntValue VOTIVE_HUNT_MARK;
    public static final ModConfigSpec.DoubleValue POINTS_REMAINS_BURNED;

    // attrition
    public static final ModConfigSpec.IntValue CORROSION;
    public static final ModConfigSpec.DoubleValue TAINT_CHANCE;
    public static final ModConfigSpec.DoubleValue HERALD_EXHAUSTION;

    // scourges
    public static final ModConfigSpec.BooleanValue SCOURGES;
    public static final ModConfigSpec.IntValue SCOURGE_PHASE;
    public static final ModConfigSpec.IntValue SCOURGE_ASCEND_KILLS;
    public static final ModConfigSpec.DoubleValue SCOURGE_ZONE_CHANCE;
    public static final ModConfigSpec.IntValue SCOURGE_CHECK_TICKS;
    public static final ModConfigSpec.IntValue SCOURGE_MAX_LOADED;
    public static final ModConfigSpec.IntValue SCOURGE_SPACING;
    public static final ModConfigSpec.BooleanValue SCOURGE_BREAK_BLOCKS;
    public static final ModConfigSpec.DoubleValue SCOURGE_MAX_HARDNESS;
    public static final ModConfigSpec.IntValue SCOURGE_MIN_HITS;
    public static final ModConfigSpec.DoubleValue SCOURGE_REGEN;
    public static final ModConfigSpec.DoubleValue SCOURGE_DAMAGE;
    public static final ModConfigSpec.DoubleValue SCOURGE_HEALTH;
    public static final ModConfigSpec.DoubleValue POINTS_SCOURGE_KILLED;

    // infestation
    public static final ModConfigSpec.BooleanValue INFESTATION;
    public static final ModConfigSpec.DoubleValue INFEST_SPREAD;
    public static final ModConfigSpec.IntValue INFEST_SOURCE_RANGE;
    public static final ModConfigSpec.DoubleValue INFEST_VERMIN;
    public static final ModConfigSpec.DoubleValue INFEST_FUNGUS;

    // allies
    public static final ModConfigSpec.BooleanValue ALLIES;
    public static final ModConfigSpec.DoubleValue ALLY_HEALTH;
    public static final ModConfigSpec.DoubleValue ALLY_DAMAGE;
    public static final ModConfigSpec.IntValue WATCHMAN_PHASE;
    public static final ModConfigSpec.DoubleValue HERBWIFE_CHANCE;
    public static final ModConfigSpec.IntValue FRIAR_PHASE;
    public static final ModConfigSpec.DoubleValue FRIAR_CHANCE;

    // dead-carts
    public static final ModConfigSpec.BooleanValue CARTS;
    public static final ModConfigSpec.IntValue CART_PHASE;
    public static final ModConfigSpec.IntValue CART_CHECK_TICKS;
    public static final ModConfigSpec.DoubleValue CART_CHANCE;
    public static final ModConfigSpec.IntValue CART_MAX_LOADED;
    public static final ModConfigSpec.DoubleValue POINTS_CART_ARRIVED;
    public static final ModConfigSpec.DoubleValue POINTS_CART_BROKEN;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();

        b.push("spawns");
        SPAWN_RATIOS = b.comment("How many plague creatures may be about, as a share of the other hostile mobs near the same spot, per phase (0 to 9).",
                        "0.5 means one plague creature for every two others. Scaled by the difficulty preset; never above 1.")
                .defineList("ratios", List.of(0.10, 0.18, 0.25, 0.35, 0.45, 0.50, 0.55, 0.62, 0.67, 0.67), o -> o instanceof Double d && d >= 0 && d <= 1);
        BUDGET_RADIUS = b.comment("Blocks around a spawn that are counted for the budget.")
                .defineInRange("budgetRadius", 64, 16, 128);
        REPLACE_VANILLA = b.comment("When the plague is under its share, some ordinary night monsters (zombies, skeletons, spiders, creepers) spawn as a plague creature",
                        "of the biome instead, so the share is actually reached. Turn off to rely on the biome spawn weights alone.")
                .define("replaceVanilla", true);
        ZONE_SPAWN_MULTIPLIER = b.comment("The share is multiplied by this inside a Plague Zone (still never above 1).")
                .defineInRange("zoneMultiplier", 1.5, 1.0, 4.0);
        b.pop();

        b.push("pacing");
        PHASE_MIN_TICKS = b.comment("After each rise the Pestilence holds that phase at least this long before it can climb again (default 45 minutes). Falling is never held.")
                .defineInRange("phaseMinTicks", 54000, 0, 10_000_000);
        PASSIVE_PER_MINUTE = b.comment("Plague Points gained each minute a player is in the Overworld, per phase (0 to 8). Scaled by the preset's growth.")
                .defineList("passivePerMinute", List.of(0.0, 0.0, 0.0, 0.3, 0.4, 0.5, 0.6, 0.7, 0.8), o -> o instanceof Double d && d >= 0);
        b.pop();

        b.push("denial");
        DENIAL = b.comment("The world-denial ladder: from late phases fishing, farming, loot, healing and animals suffer. A lit Herb Brazier's circle is always spared.")
                .define("enabled", true);
        FISHING_ROT = b.comment("Chance per phase (0 to 8) that a catch comes up as Tainted Fish.")
                .defineList("fishingRot", List.of(0.0, 0.0, 0.0, 0.0, 0.0, 0.35, 0.55, 0.75, 0.9), o -> o instanceof Double d && d >= 0 && d <= 1);
        CROP_STUNT = b.comment("Chance per phase (0 to 8) that a crop's growth step fails.")
                .defineList("cropStunt", List.of(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.1, 0.3, 0.6), o -> o instanceof Double d && d >= 0 && d <= 1);
        NO_LOOT_PHASE = b.comment("From this phase, sick animals and Afflicted drop no food when they die.")
                .defineInRange("noLootPhase", 7, 0, 10);
        HEAL_PENALTY_PHASE = b.comment("From this phase, players heal less outside a brazier's circle.")
                .defineInRange("healPenaltyPhase", 8, 0, 10);
        HEAL_PENALTY = b.comment("Share of healing lost (also used at the core of a Plague Zone).")
                .defineInRange("healPenalty", 0.25, 0.0, 0.9);
        ANIMAL_STOP_PHASE = b.comment("From this phase, animals stop spawning near nests.")
                .defineInRange("animalStopPhase", 8, 0, 10);
        ANIMAL_STOP_RADIUS = b.defineInRange("animalStopRadius", 48, 8, 256);
        b.pop();

        b.push("contagion");
        MOB_CONTAGION = b.comment("Afflicted go after healthy livestock when no one else is near, and their bites spread the plague through herds.")
                .define("mobContagion", true);
        SICK_SPAWNS = b.comment("Chance per phase (0 to 8) that a naturally spawning host animal is already sick.")
                .defineList("sickSpawns", List.of(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.2, 0.5, 0.8), o -> o instanceof Double d && d >= 0 && d <= 1);
        CONVERT_ON_KILL = b.comment("Chance that a sick animal killed by a plague creature rises at once instead of leaving a corpse.")
                .defineInRange("convertOnKill", 0.3, 0.0, 1.0);
        b.pop();

        b.push("elites");
        REGEN_GREATER = b.comment("Health per second a Greater Form regains. Never while burning or in smoke.").defineInRange("regenGreater", 1.0, 0.0, 20.0);
        REGEN_PESTILENT = b.defineInRange("regenPestilent", 2.0, 0.0, 20.0);
        REGEN_BOSS = b.comment("Health per second bosses regain, under the same rules.").defineInRange("regenBoss", 2.0, 0.0, 20.0);
        MIN_HITS = b.comment("Pestilent Forms and bosses take at most 1/N of their max health from one hit, so they always need N hits. 0 turns it off.")
                .defineInRange("minHits", 6, 0, 50);
        b.pop();

        b.push("knells");
        KNELLS = b.comment("A plague creature's death may raise a Death-Knell: a bell-post that grows, calls its kin and blights the ground until destroyed.")
                .define("enabled", true);
        KNELL_CHANCE = b.comment("Chance per plague death, per phase (0 to 9).")
                .defineList("chance", List.of(0.0, 0.0, 0.0, 0.04, 0.06, 0.08, 0.10, 0.14, 0.16, 0.20), o -> o instanceof Double d && d >= 0 && d <= 1);
        KNELL_STAGE_TICKS = b.comment("Ticks to grow from stage I to II, II to III and III to IV.")
                .defineList("stageTicks", List.of(4800, 6000, 12000), o -> o instanceof Integer i && i > 0);
        KNELL_CALL_INTERVAL = b.comment("Ticks between calls for kin.").defineInRange("callInterval", 600, 40, 72000);
        POINTS_KNELL_STAGE = b.comment("Plague Points when a Knell grows, times its new stage.").defineInRange("pointsStage", 4.0, -1000.0, 1000.0);
        POINTS_KNELL_KILLED = b.comment("Plague Points when a player destroys a Knell, times its stage.").defineInRange("pointsKilled", -5.0, -1000.0, 1000.0);
        b.pop();

        b.push("memory");
        MEMORY = b.comment("The plague remembers the kind of harm players use most against it, and new Forms and Heralds arrive hardened against it.")
                .define("enabled", true);
        MEMORY_THRESHOLD = b.comment("Hits of one kind before it is learned (it must also be at least half of all hits).")
                .defineInRange("threshold", 150, 1, 100_000);
        MEMORY_DECAY = b.comment("Share of the memory kept each Minecraft day.").defineInRange("decay", 0.5, 0.0, 1.0);
        MEMORY_STACKS = b.comment("Hardening stacks new Forms start with against the learned kind.").defineInRange("stacks", 2, 0, 8);
        b.pop();

        b.push("hunts");
        HUNTS = b.comment("Killing many plague creatures marks you; past the threshold the plague hunts you at the next dusk.").define("enabled", true);
        HUNT_THRESHOLD = b.defineInRange("threshold", 40, 1, 10_000);
        HUNT_MIN_PHASE = b.defineInRange("minPhase", 3, 0, 9);
        HUNT_DECAY = b.comment("Share of the mark kept each Minecraft day.").defineInRange("decay", 0.85, 0.0, 1.0);
        b.pop();

        b.push("omens");
        OMENS = b.comment("Badly hurting the plague (a nest, a Form, a boss, a full-grown Knell) may bring an Omen: a short, announced curse on the world.")
                .define("enabled", true);
        OMEN_CHANCE = b.defineInRange("chance", 0.35, 0.0, 1.0);
        OMEN_TICKS = b.comment("How long an Omen lasts.").defineInRange("ticks", 1200, 100, 72000);
        OMEN_COOLDOWN = b.comment("Ticks after an Omen ends before another can come.").defineInRange("cooldown", 12000, 0, 1_000_000);
        b.pop();

        b.push("maturity");
        MATURITY = b.comment("Over play time the plague's creatures learn new tricks: running, breaking doors, leaping, smelling you through walls, closing wounds.")
                .define("enabled", true);
        MATURITY_TICKS = b.comment("Ticks of Overworld play (from phase 1) for each of the five steps.")
                .defineList("ticks", List.of(48000, 120000, 240000, 400000, 600000), o -> o instanceof Integer i && i >= 0);
        b.pop();

        b.push("zones");
        ZONES = b.comment("Nests at stage III and up hold a Plague Zone around them that grows each day: more plague spawns inside, and its core weakens healing.")
                .define("enabled", true);
        ZONE_BASE = b.defineInRange("baseRadius", 48, 8, 512);
        ZONE_PER_DAY = b.defineInRange("perDay", 8, 0, 128);
        ZONE_MAX = b.defineInRange("maxRadius", 160, 8, 1024);
        ZONE_PENALTY_PHASE = b.comment("From this phase the zone core weakens healing.").defineInRange("penaltyPhase", 5, 0, 10);
        b.pop();

        b.push("fallen_villages");
        FALLEN_GROWTH = b.comment("Fallen villages gather dread each day: the Afflicted near them grow stronger and they send the dead against other villages.")
                .define("enabled", true);
        FALLEN_BUFF_PER_POINT = b.defineInRange("buffPerPoint", 0.05, 0.0, 1.0);
        RAID_MIN_POINTS = b.defineInRange("raidMinPoints", 4, 1, 10);
        b.pop();

        b.push("votives");
        VOTIVE_MINUTES = b.comment("Minutes a Tallow, Herbal and Hallowed Votive stills the Pestilence's growth (shorter at higher phases).")
                .defineList("minutes", List.of(4, 10, 25), o -> o instanceof Integer i && i >= 0);
        VOTIVE_MAX_MINUTES = b.defineInRange("maxMinutes", 30, 1, 1000);
        VOTIVE_HUNT_MARK = b.comment("A lit votive draws the plague's eye: this much Hunt mark for whoever lights it.").defineInRange("huntMark", 5, 0, 1000);
        POINTS_REMAINS_BURNED = b.comment("Plague Points per Form Remains burned on a lit pyre.").defineInRange("pointsRemainsBurned", -8.0, -1000.0, 1000.0);
        b.pop();

        b.push("attrition");
        CORROSION = b.comment("Durability each armour piece loses to a Blackened or Mouldhusk blow (times the Form's tier).").defineInRange("corrosion", 3, 0, 100);
        TAINT_CHANCE = b.comment("Chance an Afflicted blow spoils 1 to 3 food items you carry.").defineInRange("taintChance", 0.15, 0.0, 1.0);
        HERALD_EXHAUSTION = b.comment("Exhaustion a Herald's blow adds (4 = one food point).").defineInRange("heraldExhaustion", 4.0, 0.0, 40.0);
        b.pop();

        b.push("scourges");
        SCOURGES = b.comment("Scourges: eight huge, fast, block-breaking elites that Pestilent Forms ascend into, or that rise at night in the core of a Plague Zone.")
                .define("enabled", true);
        SCOURGE_PHASE = b.comment("Phase from which Scourges can appear.").defineInRange("minPhase", 6, 0, 9);
        SCOURGE_ASCEND_KILLS = b.comment("Kills a Pestilent Form needs (after growing Pestilent) to ascend. 0 turns ascension off.")
                .defineInRange("ascendKills", 20, 0, 1000);
        SCOURGE_ZONE_CHANCE = b.comment("Chance per check that a Scourge rises near a player standing in a Plague Zone core at night. 0 turns zone spawns off.")
                .defineInRange("zoneChance", 0.03, 0.0, 1.0);
        SCOURGE_CHECK_TICKS = b.comment("Ticks between those checks.").defineInRange("checkTicks", 600, 20, 72000);
        SCOURGE_MAX_LOADED = b.comment("Most Scourges loaded in a world at once.").defineInRange("maxLoaded", 2, 0, 50);
        SCOURGE_SPACING = b.comment("No new Scourge within this many blocks of another.").defineInRange("spacing", 128, 0, 1024);
        SCOURGE_BREAK_BLOCKS = b.comment("Scourges break blocks in their way (also needs the mobGriefing game rule). Never containers or anything with a block entity,",
                        "never inside a lit Herb Brazier's circle, never blocks tagged bromaxpestilence:scourge_proof.")
                .define("breakBlocks", true);
        SCOURGE_MAX_HARDNESS = b.comment("Hardest block a Scourge can break. 2.0 = stone, cobblestone, bricks and wood; not deepslate, ores, iron or obsidian.")
                .defineInRange("maxHardness", 2.0, 0.0, 50.0);
        SCOURGE_MIN_HITS = b.comment("A Scourge takes at most 1/N of its max health from one hit. 0 turns it off.").defineInRange("minHits", 6, 0, 100);
        SCOURGE_REGEN = b.comment("Health per second a Scourge regains. Never while burning or in smoke.").defineInRange("regen", 1.0, 0.0, 50.0);
        SCOURGE_DAMAGE = b.comment("Multiplies every Scourge's damage. Defaults are Vanilla+ (a Ravager-class threat); raise this and healthMultiplier for a harsher pack.").defineInRange("damageMultiplier", 1.0, 0.1, 10.0);
        SCOURGE_HEALTH = b.comment("Multiplies every Scourge's health.").defineInRange("healthMultiplier", 1.0, 0.1, 10.0);
        POINTS_SCOURGE_KILLED = b.comment("Plague Points when a player kills a Scourge.").defineInRange("pointsKilled", -40.0, -1000.0, 1000.0);
        b.pop();

        b.push("infestation");
        INFESTATION = b.comment("Infested blocks: blight turns dirt, stone, cobblestone, sand, gravel, mud and logs into infested versions that creep",
                        "into neighbouring blocks while a nest or Plague Zone is near, and stay until cleansed or dug out. Never inside a brazier's circle.")
                .define("enabled", true);
        INFEST_SPREAD = b.comment("Chance per random tick that an infested block (with a source in reach) tries to infest a neighbour.")
                .defineInRange("spreadChance", 0.35, 0.0, 1.0);
        INFEST_SOURCE_RANGE = b.comment("A nest within this many blocks (or standing in a Plague Zone) keeps infestation spreading.")
                .defineInRange("sourceRange", 48, 4, 256);
        INFEST_VERMIN = b.comment("Chance that digging out an infested block lets out a plague rat (or flies, from logs).")
                .defineInRange("verminChance", 0.08, 0.0, 1.0);
        INFEST_FUNGUS = b.comment("Chance per random tick that Plague Fungus sprouts on top of an infested block.")
                .defineInRange("fungusChance", 0.04, 0.0, 1.0);
        b.pop();

        b.push("allies");
        ALLIES = b.comment("Allies: Watchmen, Ratters, Searchers, the Herbwife, the Mendicant Friar, the Lazaretto Nurse and the Hallowed Knight.")
                .define("enabled", true);
        ALLY_HEALTH = b.comment("Multiplies allies' health. The defaults are Vanilla+; raise for a harsher pack where they need to keep up.")
                .defineInRange("healthMultiplier", 1.0, 0.1, 10.0);
        ALLY_DAMAGE = b.comment("Multiplies allies' damage (Watchman, Ratter, Hallowed Knight).").defineInRange("damageMultiplier", 1.0, 0.1, 10.0);
        WATCHMAN_PHASE = b.comment("Phase from which Watchmen post themselves in villages.").defineInRange("watchmanPhase", 4, 0, 9);
        HERBWIFE_CHANCE = b.comment("Chance per player per minute that the Herbwife wanders in.").defineInRange("herbwifeChance", 0.02, 0.0, 1.0);
        FRIAR_PHASE = b.comment("Phase from which the Mendicant Friar walks the roads.").defineInRange("friarPhase", 5, 0, 9);
        FRIAR_CHANCE = b.comment("Chance per player per minute that the Mendicant Friar wanders in.").defineInRange("friarChance", 0.01, 0.0, 1.0);
        b.pop();

        b.push("carts");
        CARTS = b.comment("Dead-carts: a ringing cart of the dead sets out toward a player and, if it gets there, a young nest opens where it stops.",
                        "It never ends within 32 blocks of a bed or respawn point. Break it on the road and nothing comes of it.")
                .define("enabled", true);
        CART_PHASE = b.comment("Phase from which carts set out.").defineInRange("minPhase", 4, 0, 9);
        CART_CHECK_TICKS = b.comment("Ticks between checks, per player.").defineInRange("checkTicks", 2400, 200, 720000);
        CART_CHANCE = b.comment("Chance per check that a cart sets out.").defineInRange("chance", 0.05, 0.0, 1.0);
        CART_MAX_LOADED = b.defineInRange("maxLoaded", 1, 0, 20);
        POINTS_CART_ARRIVED = b.comment("Plague Points when a cart arrives.").defineInRange("pointsArrived", 15.0, -1000.0, 1000.0);
        POINTS_CART_BROKEN = b.comment("Plague Points when a player breaks a cart.").defineInRange("pointsBroken", -8.0, -1000.0, 1000.0);
        b.pop();

        SPEC = b.build();
    }

    private DangerConfig() {}

    public static double perPhase(List<? extends Number> list, int phase) {
        if (list.isEmpty()) return 0;
        return list.get(Math.max(0, Math.min(phase, list.size() - 1))).doubleValue();
    }

    public static int perPhaseInt(List<? extends Number> list, int index) {
        if (list.isEmpty()) return 0;
        return list.get(Math.max(0, Math.min(index, list.size() - 1))).intValue();
    }

    /** The plague's share of the hostile mobs at this phase, after the preset. */
    public static double spawnRatio(int phase) {
        double s = perPhase(SPAWN_RATIOS.get(), phase) * PestConfig.preset().spawns;
        return Math.min(1, s);
    }

    public static boolean denial() {
        return DENIAL.get();
    }
}
