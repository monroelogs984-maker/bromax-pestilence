package com.bromax.pestilence.world;

import com.bromax.pestilence.DangerRegistry;
import com.bromax.pestilence.Plague;
import com.bromax.pestilence.disease.Disease;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;

/**
 * What living inside a Plague Zone does to a place. Plagues emptied whole towns, so a zone eats at
 * everything near it: the ground blights and grows mould, ash drifts at its core, still water scums
 * over, rats dig in, the wood and hay of villages rot, and the herds and villagers within it sicken.
 * A herb brazier's smoke keeps all of it off; once the zone is gone, mould, ash and scum fade.
 */
public final class ZoneDecay {
    private ZoneDecay() {}

    /** Called every 100 ticks for each zone with a player within 96 blocks of it. */
    public static void tick(ServerLevel level, Tracker.Zone zone, long tick) {
        RandomSource random = level.getRandom();
        int r = zone.radius();
        int attempts = 6 + r / 8;
        int burrows = 0;
        for (int i = 0; i < attempts; i++) {
            float angle = random.nextFloat() * Mth.TWO_PI;
            double dist = Math.sqrt(random.nextDouble()) * r;
            boolean core = dist < r * 0.5;
            int x = zone.centre().getX() + Mth.floor(Mth.cos(angle) * dist);
            int z = zone.centre().getZ() + Mth.floor(Mth.sin(angle) * dist);
            BlockPos top = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) - 1, z);
            if (!level.isLoaded(top) || Tracker.inBrazier(level, top)) continue;
            decayAt(level, top, core, random);
        }
        if (tick % 600 == 0) sicken(level, zone, random);
    }

    private static void decayAt(ServerLevel level, BlockPos top, boolean core, RandomSource random) {
        BlockState state = level.getBlockState(top);
        BlockPos above = top.above();
        // Still water scums over.
        if (state.getFluidState().is(Fluids.WATER) && state.is(Blocks.WATER) && level.getBlockState(above).isAir()) {
            if (random.nextInt(core ? 2 : 4) == 0) level.setBlock(above, DangerRegistry.PLAGUE_SCUM.get().defaultBlockState(), Block.UPDATE_ALL);
            return;
        }
        // Village wood and hay rot (only in villages the plague has reached, never a player's own build).
        if (state.is(BlockTags.PLANKS) || state.is(Blocks.HAY_BLOCK)) {
            if (inVillage(level, top) && random.nextInt(3) == 0) {
                level.setBlock(top, (state.is(Blocks.HAY_BLOCK) ? DangerRegistry.ROTTEN_HAY : DangerRegistry.ROTTEN_PLANKS).get().defaultBlockState(), Block.UPDATE_ALL);
            }
            return;
        }
        // The ground: blight first, then mould, ash at the core, and now and then a rat burrow.
        Blight.spread(level, top, 0, 1);
        BlockState ground = level.getBlockState(top);
        if (!ground.isFaceSturdy(level, top, net.minecraft.core.Direction.UP) || !level.getBlockState(above).isAir()) return;
        boolean blighted = Blight.isBlighted(ground) || ground.is(Blocks.DIRT) || ground.is(Blocks.COARSE_DIRT) || ground.is(BlockTags.BASE_STONE_OVERWORLD)
                || ground.is(Blocks.GRAVEL) || ground.is(Blocks.SAND) || ground.is(BlockTags.LOGS);
        if (!blighted) return;
        int roll = random.nextInt(100);
        if (core && roll < 2 && (Blight.isBlighted(ground) || ground.is(Blocks.DIRT)) && burrowsNear(level, top) < 3) {
            level.setBlock(top, DangerRegistry.RAT_BURROW.get().defaultBlockState(), Block.UPDATE_ALL);
        } else if (core && roll < 30) {
            level.setBlock(above, DangerRegistry.PLAGUE_ASH.get().defaultBlockState(), Block.UPDATE_ALL);
        } else if (roll < (core ? 70 : 40)) {
            level.setBlock(above, DangerRegistry.PLAGUE_MOULD.get().defaultBlockState(), Block.UPDATE_ALL);
        }
    }

    private static boolean inVillage(ServerLevel level, BlockPos pos) {
        var centre = VillageOutbreaks.centre(level, pos, VillageOutbreaks.RADIUS);
        if (centre.isEmpty()) return false;
        var status = VillageOutbreaks.get(level.getServer()).status(centre.get());
        return status == VillageOutbreaks.Status.OUTBREAK || status == VillageOutbreaks.Status.FALLEN;
    }

    private static int burrowsNear(ServerLevel level, BlockPos pos) {
        int n = 0;
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-12, -4, -12), pos.offset(12, 4, 12))) {
            if (level.getBlockState(p).is(DangerRegistry.RAT_BURROW.get()) && ++n >= 3) break;
        }
        return n;
    }

    /** Every half minute: herds and villagers living inside the zone may catch it, more often at the core. */
    private static void sicken(ServerLevel level, Tracker.Zone zone, RandomSource random) {
        AABB box = new AABB(zone.centre()).inflate(zone.radius(), 32, zone.radius());
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, e -> (Plague.isHostAnimal(e) || e instanceof AbstractVillager) && Plague.canCatch(e))) {
            double d = zone.distance(e.blockPosition());
            if (d > zone.radius() || Tracker.inBrazier(level, e.blockPosition())) continue;
            if (random.nextDouble() < (d < zone.radius() * 0.5 ? 0.3 : 0.12)) Plague.infect(e, Disease.BUBONIC);
        }
    }
}
