package com.bromax.pestilence.block;

import com.bromax.pestilence.ModRegistry;
import com.bromax.pestilence.entity.PlagueRat;
import com.bromax.pestilence.world.Tracker;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * A rat burrow dug in a Plague Zone. While a player is within 24 blocks and the zone stands, rats
 * keep coming up out of it (no more than four about at once). Dig it out to stop them.
 */
public class RatBurrowBlock extends Block {
    public static final MapCodec<RatBurrowBlock> CODEC = simpleCodec(RatBurrowBlock::new);

    public RatBurrowBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (Tracker.zoneAt(level, pos).isEmpty() || Tracker.inBrazier(level, pos)) return;
        if (level.getNearestPlayer(pos.getX(), pos.getY(), pos.getZ(), 24, false) == null) return;
        if (!level.getBlockState(pos.above()).isAir()) return;
        if (level.getEntitiesOfClass(PlagueRat.class, new AABB(pos).inflate(16)).size() >= 4) return;
        PlagueRat rat = ModRegistry.PLAGUE_RAT.get().create(level);
        if (rat == null) return;
        rat.moveTo(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, random.nextFloat() * 360f, 0f);
        rat.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.SPAWNER, null);
        level.addFreshEntity(rat);
        level.playSound(null, pos, SoundEvents.ROOTED_DIRT_BREAK, SoundSource.BLOCKS, 0.8f, 0.8f);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(8) == 0) level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, 0, 0.02, 0);
    }
}
