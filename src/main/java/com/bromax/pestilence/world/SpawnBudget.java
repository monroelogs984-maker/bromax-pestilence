package com.bromax.pestilence.world;

import com.bromax.pestilence.DangerConfig;
import com.bromax.pestilence.PestConfig;
import com.bromax.pestilence.Pestilence;
import com.bromax.pestilence.entity.PhaseGated;
import com.bromax.pestilence.phase.PestilenceData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.phys.AABB;

import java.util.HashMap;
import java.util.Map;

/**
 * Keeps the plague's natural spawns to a fair share of the night: at each phase the plague may
 * have at most `ratio` creatures for every other hostile mob around a spot (half to two thirds of
 * them late on, by default). Over budget, a plague spawn is refused; under budget, an ordinary
 * zombie, skeleton, spider or creeper sometimes comes as one of the biome's plague creatures
 * instead, so the share is really met rather than left to spawn weights.
 */
public final class SpawnBudget {
    /** With hardly anything else about, the plague still gets this many "others" worth of room. */
    private static final int FLOOR = 4;
    private static final Map<Long, long[]> CACHE = new HashMap<>();

    private SpawnBudget() {}

    public static boolean isPlagueMob(Entity entity) {
        EntityType<?> type = entity.getType();
        return type.getCategory() == MobCategory.MONSTER && BuiltInRegistries.ENTITY_TYPE.getKey(type).getNamespace().equals(Pestilence.MODID);
    }

    /** The share allowed at this spot right now. */
    public static double ratio(ServerLevel level, BlockPos pos) {
        double r = DangerConfig.spawnRatio(PestilenceData.phase(level)) * PestConfig.NATURAL_SPAWN_RATE.get();
        if (Tracker.inZone(level, pos)) r *= DangerConfig.ZONE_SPAWN_MULTIPLIER.get();
        return Math.min(1, r);
    }

    /** {plague, others} near the spot, counted at most every two seconds per chunk. */
    private static long[] counts(ServerLevel level, BlockPos pos) {
        long key = (long) level.dimension().location().hashCode() << 40 ^ (pos.getX() >> 4) * 0x1F1F1FL ^ (pos.getZ() >> 4);
        long now = level.getGameTime();
        long[] c = CACHE.get(key);
        if (c != null && now - c[2] < 40) return c;
        int r = DangerConfig.BUDGET_RADIUS.get();
        long plague = 0, others = 0;
        for (Entity e : level.getEntities((Entity) null, new AABB(pos).inflate(r, 48, r), e -> e instanceof Mob m && m.getType().getCategory() == MobCategory.MONSTER && m.isAlive())) {
            if (isPlagueMob(e)) plague++; else others++;
        }
        c = new long[]{plague, others, now};
        if (CACHE.size() > 4096) CACHE.clear();
        CACHE.put(key, c);
        return c;
    }

    /** Whether one more plague creature fits here. Counts it in if so. */
    public static boolean allow(ServerLevel level, BlockPos pos) {
        long[] c = counts(level, pos);
        if (c[0] >= ratio(level, pos) * Math.max(FLOOR, c[1])) return false;
        c[0]++;
        return true;
    }

    /** Under budget: an ordinary monster spawning here should sometimes come as a plague creature. */
    public static boolean underBudget(ServerLevel level, BlockPos pos) {
        long[] c = counts(level, pos);
        return c[0] < ratio(level, pos) * Math.max(FLOOR, c[1]);
    }

    /** The ordinary night monsters that may be swapped (never endermen, witches, slimes or anything modded). */
    public static boolean replaceable(Mob mob) {
        if (!BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getNamespace().equals("minecraft")) return false;
        return mob instanceof Zombie && !(mob instanceof net.minecraft.world.entity.monster.Drowned) && !(mob instanceof net.minecraft.world.entity.monster.ZombifiedPiglin)
                || mob instanceof AbstractSkeleton && !(mob instanceof net.minecraft.world.entity.monster.WitherSkeleton)
                || mob instanceof Spider || mob instanceof Creeper;
    }

    /**
     * A plague creature of this biome that is unlocked and fits the spot, ready to add, or null.
     * Its spawn type is NATURAL, so it is still checked against the budget when it finalizes.
     */
    public static Mob replacement(ServerLevel level, BlockPos pos) {
        WeightedRandomList<MobSpawnSettings.SpawnerData> list = level.getBiome(pos).value().getMobSettings().getMobs(MobCategory.MONSTER);
        var ours = list.unwrap().stream().filter(d -> BuiltInRegistries.ENTITY_TYPE.getKey(d.type).getNamespace().equals(Pestilence.MODID)).toList();
        if (ours.isEmpty()) return null;
        int phase = PestilenceData.phase(level);
        WeightedRandomList<MobSpawnSettings.SpawnerData> pool = WeightedRandomList.create(ours);
        for (int attempt = 0; attempt < 4; attempt++) {
            var pick = pool.getRandom(level.random);
            if (pick.isEmpty()) return null;
            EntityType<?> type = pick.get().type;
            if (!SpawnPlacements.checkSpawnRules(type, level, MobSpawnType.NATURAL, pos, level.random)) continue;
            Entity e = type.create(level);
            if (!(e instanceof Mob mob)) continue;
            if (mob instanceof PhaseGated gated && phase < gated.minPhase()) {
                mob.discard();
                continue;
            }
            return mob;
        }
        return null;
    }

    public static void clear() {
        CACHE.clear();
    }
}
