package com.bromax.pestilence.block;

import com.bromax.pestilence.Plague;
import com.bromax.pestilence.disease.Disease;
import com.bromax.pestilence.world.Tracker;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.WaterlilyBlock;
import net.minecraft.world.level.block.state.BlockState;

/** A foul film on still water in a Plague Zone. Wading or swimming through it risks the sickness. Boats pass through it. */
public class PlagueScumBlock extends WaterlilyBlock {
    public static final MapCodec<PlagueScumBlock> CODEC = simpleCodec(PlagueScumBlock::new);

    public PlagueScumBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<WaterlilyBlock> codec() {
        return (MapCodec) CODEC;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!level.isClientSide && entity instanceof LivingEntity living && living.tickCount % 20 == 0) {
            Plague.tryContactInfect(living, 0.05, Disease.SEPTICEMIC);
        }
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (Tracker.zoneAt(level, pos).isEmpty() && random.nextInt(4) == 0) level.removeBlock(pos, false);
    }
}
