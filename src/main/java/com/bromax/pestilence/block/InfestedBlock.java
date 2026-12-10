package com.bromax.pestilence.block;

import com.bromax.pestilence.world.Infestation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;

import java.util.List;
import java.util.function.Supplier;

/**
 * Ground the plague has got into: dirt, stone, cobblestone, sand, gravel or mud gone grey-green with
 * mould. While a nest or Plague Zone is near it creeps into the blocks around it. It stays until it
 * is cleansed (quicklime, Hallowed Water, a brazier's smoke) or dug out; digging it gives the clean
 * block back, but now and then something crawls out.
 */
public class InfestedBlock extends Block {
    private final Supplier<Block> original;

    public InfestedBlock(Supplier<Block> original, Properties properties) {
        super(properties.randomTicks());
        this.original = original;
    }

    public BlockState restored(BlockState state) {
        return original.get().defaultBlockState();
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
        Infestation.disturbed(level, pos, false);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(12) != 0 || !level.getBlockState(pos.above()).isAir()) return;
        level.addParticle(random.nextBoolean() ? ParticleTypes.SPORE_BLOSSOM_AIR : ParticleTypes.MYCELIUM,
                pos.getX() + random.nextDouble(), pos.getY() + 1.05, pos.getZ() + random.nextDouble(), 0, 0.01, 0);
    }
}
