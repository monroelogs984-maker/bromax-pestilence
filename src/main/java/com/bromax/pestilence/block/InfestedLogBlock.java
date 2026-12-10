package com.bromax.pestilence.block;

import com.bromax.pestilence.world.Infestation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.loot.LootParams;

import java.util.List;

/** A log the plague has got into: it remembers its wood, burns well, and lets out flies when cut. */
public class InfestedLogBlock extends RotatedPillarBlock {
    public static final EnumProperty<WoodSpecies> SPECIES = EnumProperty.create("species", WoodSpecies.class);

    public InfestedLogBlock(Properties properties) {
        super(properties.randomTicks());
        registerDefaultState(defaultBlockState().setValue(SPECIES, WoodSpecies.OAK));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(SPECIES);
    }

    public static BlockState from(BlockState log, BlockState infested) {
        WoodSpecies s = WoodSpecies.of(log.getBlock());
        return s == null ? null : infested.setValue(SPECIES, s).setValue(AXIS, log.getValue(AXIS));
    }

    public BlockState restored(BlockState state) {
        return state.getValue(SPECIES).log.defaultBlockState().setValue(AXIS, state.getValue(AXIS));
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        return restored(state).getDrops(builder);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        Infestation.tick(level, pos, random);
    }

    @Override
    protected void spawnAfterBreak(BlockState state, ServerLevel level, BlockPos pos, ItemStack tool, boolean dropXp) {
        super.spawnAfterBreak(state, level, pos, tool, dropXp);
        Infestation.disturbed(level, pos, true);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(16) == 0) {
            level.addParticle(ParticleTypes.SPORE_BLOSSOM_AIR, pos.getX() + random.nextDouble(), pos.getY() + random.nextDouble(), pos.getZ() + random.nextDouble(), 0, 0, 0);
        }
    }

    @Override public boolean isFlammable(BlockState state, BlockGetter level, BlockPos pos, Direction face) { return true; }
    @Override public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction face) { return 10; }
    @Override public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction face) { return 10; }
}
