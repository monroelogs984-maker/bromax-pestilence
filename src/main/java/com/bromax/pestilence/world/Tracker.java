package com.bromax.pestilence.world;

import com.bromax.pestilence.PestConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Server-side index of loaded nests and lit braziers per dimension, so blight healing, brazier
 * protection and nest spacing never have to scan blocks.
 */
public final class Tracker {
    private static final Map<ResourceKey<Level>, Set<BlockPos>> NESTS = new HashMap<>();
    private static final Map<ResourceKey<Level>, Set<BlockPos>> BRAZIERS = new HashMap<>();
    /** Plague Zone radius held by each loaded nest (stage III and up). */
    private static final Map<ResourceKey<Level>, Map<BlockPos, Integer>> ZONES = new HashMap<>();

    public record Zone(BlockPos centre, int radius) {
        public double distance(BlockPos pos) {
            return Math.sqrt(centre.distSqr(pos));
        }
    }

    private Tracker() {}

    public static void addNest(Level level, BlockPos pos) {
        NESTS.computeIfAbsent(level.dimension(), k -> new HashSet<>()).add(pos.immutable());
    }

    public static void removeNest(Level level, BlockPos pos) {
        Set<BlockPos> set = NESTS.get(level.dimension());
        if (set != null) set.remove(pos);
        setZone(level, pos, 0);
    }

    public static void setZone(Level level, BlockPos pos, int radius) {
        Map<BlockPos, Integer> zones = ZONES.computeIfAbsent(level.dimension(), k -> new HashMap<>());
        if (radius > 0 && com.bromax.pestilence.DangerConfig.ZONES.get()) zones.put(pos.immutable(), radius); else zones.remove(pos);
    }

    /** The Plague Zone this spot lies in (the one whose centre is nearest), if any. */
    public static java.util.Optional<Zone> zoneAt(Level level, BlockPos pos) {
        Map<BlockPos, Integer> zones = ZONES.get(level.dimension());
        if (zones == null || zones.isEmpty()) return java.util.Optional.empty();
        Zone best = null;
        double bestD = Double.MAX_VALUE;
        for (var e : zones.entrySet()) {
            double d = e.getKey().distSqr(pos);
            if (d <= (double) e.getValue() * e.getValue() && d < bestD) {
                best = new Zone(e.getKey(), e.getValue());
                bestD = d;
            }
        }
        return java.util.Optional.ofNullable(best);
    }

    public static boolean inZone(Level level, BlockPos pos) {
        return zoneAt(level, pos).isPresent() && !inBrazier(level, pos);
    }

    /** The inner half of a zone, where healing suffers. */
    public static boolean inZoneCore(Level level, BlockPos pos) {
        return zoneAt(level, pos).map(z -> z.distance(pos) <= z.radius() / 2.0).orElse(false) && !inBrazier(level, pos);
    }

    /** Every zone within range of a spot (for the Watch Ledger and the edge haze). */
    public static java.util.List<Zone> zonesNear(Level level, BlockPos pos, double range) {
        Map<BlockPos, Integer> zones = ZONES.get(level.dimension());
        if (zones == null) return java.util.List.of();
        java.util.List<Zone> out = new java.util.ArrayList<>();
        for (var e : zones.entrySet()) if (Math.sqrt(e.getKey().distSqr(pos)) - e.getValue() <= range) out.add(new Zone(e.getKey(), e.getValue()));
        return out;
    }

    /** Every loaded nest within range. */
    public static java.util.List<BlockPos> nestsNear(Level level, BlockPos pos, double range) {
        Set<BlockPos> set = NESTS.get(level.dimension());
        if (set == null) return java.util.List.of();
        return set.stream().filter(p -> p.distSqr(pos) <= range * range).toList();
    }

    public static void setBrazier(Level level, BlockPos pos, boolean lit) {
        Set<BlockPos> set = BRAZIERS.computeIfAbsent(level.dimension(), k -> new HashSet<>());
        if (lit) set.add(pos.immutable()); else set.remove(pos);
    }

    public static boolean nestWithin(Level level, BlockPos pos, double range) {
        return countNests(level, pos, range) > 0;
    }

    public static int countNests(Level level, BlockPos pos, double range) {
        Set<BlockPos> set = NESTS.get(level.dimension());
        if (set == null) return 0;
        double r2 = range * range;
        int n = 0;
        for (BlockPos p : set) if (p.distSqr(pos) <= r2) n++;
        return n;
    }

    public static java.util.Optional<BlockPos> nearestNest(Level level, BlockPos pos, double range) {
        Set<BlockPos> set = NESTS.get(level.dimension());
        if (set == null) return java.util.Optional.empty();
        return set.stream().filter(p -> p.distSqr(pos) <= range * range).min(java.util.Comparator.comparingDouble(p -> p.distSqr(pos)));
    }

    /** Inside the protected circle of any lit Herb Brazier. */
    public static boolean inBrazier(Level level, BlockPos pos) {
        Set<BlockPos> set = BRAZIERS.get(level.dimension());
        if (set == null || set.isEmpty()) return false;
        double r2 = Math.pow(PestConfig.BRAZIER_RADIUS.get(), 2);
        for (BlockPos p : set) if (p.distSqr(pos) <= r2) return true;
        return false;
    }

    public static void clear() {
        NESTS.clear();
        BRAZIERS.clear();
        ZONES.clear();
    }
}
