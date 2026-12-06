package com.bromax.pestilence.block;

import com.bromax.pestilence.Plague;
import com.bromax.pestilence.disease.Disease;
import com.bromax.pestilence.world.SpawnBudget;
import com.bromax.pestilence.world.Tracker;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * What a Plague Zone lays over the ground: Plague Mould (creeping, and it can give you the
 * sickness if you walk through it) and Plague Ash (grey drifts at a zone's core). Both are thin
 * layers; once the zone around them is gone, they fade away.
 */
public class ZoneGrowthBlock extends CarpetBlock {
    public enum Kind { MOULD, ASH }

    private final Kind kind;

    public ZoneGrowthBlock(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    @Override
    public MapCodec<? extends CarpetBlock> codec() {
        return simpleCodec(p -> new ZoneGrowthBlock(kind, p));
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (Tracker.zoneAt(level, pos).isEmpty() && random.nextInt(4) == 0) level.removeBlock(pos, false);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (kind == Kind.MOULD && !level.isClientSide && entity instanceof LivingEntity living && !SpawnBudget.isPlagueMob(living)
                && living.tickCount % 20 == 0) {
            Plague.tryContactInfect(living, 0.04, Disease.SEPTICEMIC);
        }
        super.stepOn(level, pos, state, entity);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(kind == Kind.ASH ? 10 : 14) != 0) return;
        level.addParticle(kind == Kind.ASH ? ParticleTypes.WHITE_ASH : ParticleTypes.SPORE_BLOSSOM_AIR,
                pos.getX() + random.nextDouble(), pos.getY() + 0.15, pos.getZ() + random.nextDouble(), 0, 0.01, 0);
    }
}
