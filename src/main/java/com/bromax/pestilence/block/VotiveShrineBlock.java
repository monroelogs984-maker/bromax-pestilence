package com.bromax.pestilence.block;

import com.bromax.pestilence.DangerConfig;
import com.bromax.pestilence.Pestilence;
import com.bromax.pestilence.item.VotiveItem;
import com.bromax.pestilence.phase.PestilenceData;
import com.bromax.pestilence.world.Hunts;
import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A Votive Shrine. Set a votive on it in the Overworld and the Pestilence's growth stands still for
 * a while: a Tallow Votive for a few minutes, a Herbal one for longer, a Hallowed one longest; less
 * at higher phases, never more than half an hour banked. Its light draws the plague's eye: lighting
 * one adds to your Hunt mark.
 */
public class VotiveShrineBlock extends Block {
    public static final MapCodec<VotiveShrineBlock> CODEC = simpleCodec(VotiveShrineBlock::new);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 12, 14);

    public VotiveShrineBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    /** Lights the shrine with a votive of this tier: the Pestilence stands still for a while. */
    public void light(ServerLevel server, BlockPos pos, BlockState state, int tier) {
        PestilenceData data = PestilenceData.get(server.getServer());
        int minutes = DangerConfig.perPhaseInt(DangerConfig.VOTIVE_MINUTES.get(), tier);
        long ticks = (long) (minutes * 1200L * Math.max(0.4, 1 - 0.06 * data.phase()));
        data.still(server.getServer(), ticks, DangerConfig.VOTIVE_MAX_MINUTES.get() * 1200L);
        server.setBlock(pos, state.setValue(LIT, true), Block.UPDATE_ALL);
        server.scheduleTick(pos, this, (int) Math.min(Integer.MAX_VALUE, data.stilledFor(server.getServer())));
        server.playSound(null, pos, SoundEvents.CANDLE_AMBIENT, SoundSource.BLOCKS, 1.5f, 0.8f);
        server.playSound(null, pos, SoundEvents.BELL_RESONATE, SoundSource.BLOCKS, 0.6f, 1.6f);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(stack.getItem() instanceof VotiveItem votive)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!(level instanceof ServerLevel server)) return ItemInteractionResult.SUCCESS;
        if (level.dimension() != Level.OVERWORLD) {
            player.displayClientMessage(Component.translatable("block." + Pestilence.MODID + ".votive_shrine.wrong_world").withStyle(ChatFormatting.GRAY), true);
            return ItemInteractionResult.CONSUME;
        }
        PestilenceData data = PestilenceData.get(server.getServer());
        light(server, pos, state, votive.tier());
        if (votive.tier() >= 2 && player instanceof ServerPlayer caller) com.bromax.pestilence.world.Allies.answerHallowedVotive(server, pos, caller);
        stack.consume(1, player);
        player.displayClientMessage(Component.translatable("block." + Pestilence.MODID + ".votive_shrine.lit", data.stilledFor(server.getServer()) / 1200 + 1)
                .withStyle(ChatFormatting.DARK_GREEN), true);
        if (player instanceof ServerPlayer sp) Hunts.add(sp, DangerConfig.VOTIVE_HUNT_MARK.get());
        return ItemInteractionResult.CONSUME;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) return;
        long left = PestilenceData.get(level.getServer()).stilledFor(level.getServer());
        if (left > 20) level.scheduleTick(pos, this, (int) left);
        else level.setBlock(pos, state.setValue(LIT, false), Block.UPDATE_ALL);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) return;
        for (int i = 0; i < 3; i++) {
            double x = pos.getX() + 0.3 + random.nextDouble() * 0.4, z = pos.getZ() + 0.3 + random.nextDouble() * 0.4;
            level.addParticle(ParticleTypes.SMALL_FLAME, x, pos.getY() + 0.85, z, 0, 0, 0);
        }
        if (random.nextInt(4) == 0) level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 0, 0.02, 0);
    }
}
