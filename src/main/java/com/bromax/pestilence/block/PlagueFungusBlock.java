package com.bromax.pestilence.block;

import com.bromax.pestilence.entity.MiasmaCloud;
import com.bromax.pestilence.world.Infestation;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Pale grey-green fungus that sprouts on infested ground. Break it without a mask and it puffs out
 * a little miasma. Only grows on the plague's ground.
 */
public class PlagueFungusBlock extends BushBlock {
    public static final MapCodec<PlagueFungusBlock> CODEC = simpleCodec(PlagueFungusBlock::new);
    private static final VoxelShape SHAPE = box(3, 0, 3, 13, 9, 13);

    public PlagueFungusBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return Infestation.isInfested(state) || state.is(com.bromax.pestilence.ModRegistry.BLIGHTED_SOIL.get());
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (level instanceof ServerLevel server && !player.isCreative()) {
            MiasmaCloud.spawn(server, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 1.5f, 60);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(6) == 0) {
            level.addParticle(ParticleTypes.SPORE_BLOSSOM_AIR, pos.getX() + 0.5 + random.nextGaussian() * 0.2, pos.getY() + 0.6, pos.getZ() + 0.5 + random.nextGaussian() * 0.2, 0, 0.02, 0);
        }
    }
}
