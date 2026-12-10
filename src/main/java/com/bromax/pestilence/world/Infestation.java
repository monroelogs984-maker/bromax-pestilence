package com.bromax.pestilence.world;

import com.bromax.pestilence.DangerConfig;
import com.bromax.pestilence.DangerRegistry;
import com.bromax.pestilence.ModRegistry;
import com.bromax.pestilence.block.InfestedBlock;
import com.bromax.pestilence.block.InfestedLogBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

/**
 * Infestation: the plague in the ground itself. Blight from nests, Death-Knells and Plague Zones turns
 * dirt, stone, cobblestone, sand, gravel, mud and logs into infested blocks. An infested block with a
 * nest or Plague Zone within reach creeps into the exposed blocks around it; with none, it stops
 * spreading but stays until cleansed (quicklime, Hallowed Water, brazier smoke) or dug out. Never
 * inside a brazier's circle. Digging one gives the clean block, and sometimes lets out a rat or flies.
 */
public final class Infestation {
    private Infestation() {}

    /** The infested form of this block, or null if the plague can't take it. */
    @Nullable
    public static BlockState infested(BlockState state) {
        Block b = state.getBlock();
        if (b == Blocks.DIRT || b == Blocks.COARSE_DIRT) return DangerRegistry.INFESTED_DIRT.get().defaultBlockState();
        if (b == Blocks.STONE) return DangerRegistry.INFESTED_STONE.get().defaultBlockState();
        if (b == Blocks.COBBLESTONE) return DangerRegistry.INFESTED_COBBLESTONE.get().defaultBlockState();
        if (b == Blocks.SAND) return DangerRegistry.INFESTED_SAND.get().defaultBlockState();
        if (b == Blocks.GRAVEL) return DangerRegistry.INFESTED_GRAVEL.get().defaultBlockState();
        if (b == Blocks.MUD) return DangerRegistry.INFESTED_MUD.get().defaultBlockState();
        return InfestedLogBlock.from(state, DangerRegistry.INFESTED_LOG.get().defaultBlockState());
    }

    public static boolean isInfested(BlockState state) {
        return state.getBlock() instanceof InfestedBlock || state.getBlock() instanceof InfestedLogBlock;
    }

    /** The clean block this infested one came from, or null if it is not infested. */
    @Nullable
    public static BlockState restored(BlockState state) {
        if (state.getBlock() instanceof InfestedBlock b) return b.restored(state);
        if (state.getBlock() instanceof InfestedLogBlock b) return b.restored(state);
        return null;
    }

    /** Infests the block here if it can be. Returns whether it did. */
    public static boolean infest(ServerLevel level, BlockPos pos) {
        if (!DangerConfig.INFESTATION.get() || Tracker.inBrazier(level, pos)) return false;
        BlockState to = infested(level.getBlockState(pos));
        if (to == null) return false;
        level.setBlock(pos, to, Block.UPDATE_ALL);
        return true;
    }

    /** Cleans the block here. Returns false if it was not infested. */
    public static boolean cleanse(ServerLevel level, BlockPos pos) {
        BlockState clean = restored(level.getBlockState(pos));
        if (clean == null) return false;
        level.setBlock(pos, clean, Block.UPDATE_ALL);
        if (level.getBlockState(pos.above()).is(DangerRegistry.PLAGUE_FUNGUS.get())) level.destroyBlock(pos.above(), false);
        return true;
    }

    /** A random tick of an infested block: it creeps into a neighbour while the plague is near, and grows fungus. */
    public static void tick(ServerLevel level, BlockPos pos, RandomSource random) {
        if (!DangerConfig.INFESTATION.get() || Tracker.inBrazier(level, pos)) return;
        BlockPos up = pos.above();
        if (random.nextDouble() < DangerConfig.INFEST_FUNGUS.get() && level.getBlockState(up).isAir()
                && DangerRegistry.PLAGUE_FUNGUS.get().defaultBlockState().canSurvive(level, up) && !crowded(level, pos)) {
            level.setBlock(up, DangerRegistry.PLAGUE_FUNGUS.get().defaultBlockState(), Block.UPDATE_ALL);
        }
        if (random.nextDouble() >= DangerConfig.INFEST_SPREAD.get()) return;
        int range = DangerConfig.INFEST_SOURCE_RANGE.get();
        if (!Tracker.nestWithin(level, pos, range) && Tracker.zoneAt(level, pos).isEmpty()) return;
        BlockPos to = pos.offset(random.nextInt(3) - 1, random.nextInt(3) - 1, random.nextInt(3) - 1);
        if (to.equals(pos) || !level.isLoaded(to) || !exposed(level, to)) return;
        infest(level, to);
    }

    /** Only blocks open to the air are taken, so it creeps over the land instead of through it. */
    private static boolean exposed(ServerLevel level, BlockPos pos) {
        for (Direction d : Direction.values()) {
            BlockState n = level.getBlockState(pos.relative(d));
            if (n.isAir() || !n.isSolidRender(level, pos.relative(d))) return true;
        }
        return false;
    }

    private static boolean crowded(ServerLevel level, BlockPos pos) {
        int n = 0;
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-3, 0, -3), pos.offset(3, 2, 3))) {
            if (level.getBlockState(p).is(DangerRegistry.PLAGUE_FUNGUS.get()) && ++n >= 3) return true;
        }
        return false;
    }

    /** An infested block was dug out: sometimes a rat (or, from wood, flies) comes out with it. */
    public static void disturbed(ServerLevel level, BlockPos pos, boolean wood) {
        level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 12, 0.3, 0.3, 0.3, 0.01);
        if (level.random.nextDouble() >= DangerConfig.INFEST_VERMIN.get()) return;
        Mob mob = (wood ? ModRegistry.FLY_SWARM.get() : ModRegistry.PLAGUE_RAT.get()).create(level);
        if (mob == null) return;
        mob.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, level.random.nextFloat() * 360, 0);
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.TRIGGERED, null);
        level.addFreshEntity(mob);
        level.playSound(null, pos, wood ? SoundEvents.BEEHIVE_EXIT : SoundEvents.SILVERFISH_AMBIENT, SoundSource.HOSTILE, 1f, 0.8f);
    }
}
