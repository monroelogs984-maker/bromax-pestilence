package com.bromax.pestilence.block;

import com.bromax.pestilence.DangerConfig;
import com.bromax.pestilence.Pestilence;
import com.bromax.pestilence.entity.DeathKnell;
import com.bromax.pestilence.phase.Phase;
import com.bromax.pestilence.phase.PestilenceData;
import com.bromax.pestilence.world.Hunts;
import com.bromax.pestilence.world.Omens;
import com.bromax.pestilence.world.PlagueMemory;
import com.bromax.pestilence.world.Tracker;
import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

/**
 * The Watch Ledger: a watch-house's book of reports. Set within eight blocks of a bell (word comes
 * by the bell), it reads out everything known of the Pestilence: phase and points, how long the
 * phase holds, any votive's stillness, the plague's Maturity and what it has learned, the current
 * Omen, your Hunt mark, the Plague Zone you stand in, and the nests and Knells within 256 blocks.
 */
public class WatchLedgerBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<WatchLedgerBlock> CODEC = simpleCodec(WatchLedgerBlock::new);
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 13, 15);
    private static final int RANGE = 256;

    public WatchLedgerBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    private static boolean bellNear(Level level, BlockPos pos) {
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-8, -4, -8), pos.offset(8, 6, 8))) {
            if (level.getBlockState(p).is(Blocks.BELL)) return true;
        }
        return false;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level instanceof ServerLevel server) || !(player instanceof ServerPlayer sp)) return InteractionResult.SUCCESS;
        if (!bellNear(level, pos)) {
            sp.displayClientMessage(Component.translatable("block." + Pestilence.MODID + ".watch_ledger.no_bell").withStyle(ChatFormatting.GRAY), true);
            return InteractionResult.CONSUME;
        }
        level.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 1f, 0.9f);
        for (Component line : report(server, sp, pos)) sp.sendSystemMessage(line);
        return InteractionResult.CONSUME;
    }

    private static MutableComponent line(String key, Object... args) {
        return Component.translatable("ledger." + Pestilence.MODID + "." + key, args);
    }

    private static String direction(BlockPos from, BlockPos to) {
        double dx = to.getX() - from.getX(), dz = to.getZ() - from.getZ();
        String[] names = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
        int i = (int) Math.round((Math.atan2(-dx, dz) / (2 * Math.PI)) * 8 + 8) % 8;
        return names[i];
    }

    public static List<Component> report(ServerLevel level, ServerPlayer player, BlockPos pos) {
        MinecraftServer server = level.getServer();
        PestilenceData data = PestilenceData.get(server);
        int phase = data.phase();
        java.util.List<Component> out = new java.util.ArrayList<>();
        out.add(line("title").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        String next = phase >= Phase.MAX ? "-" : String.valueOf((int) PestilenceData.threshold(phase + 1));
        out.add(line("phase", phase, Phase.name(phase), (int) data.points(), next).withStyle(ChatFormatting.WHITE));
        long held = data.heldFor(server);
        if (held > 0) out.add(line("held", held / 1200 + 1).withStyle(ChatFormatting.GRAY));
        long stilled = data.stilledFor(server);
        if (stilled > 0) out.add(line("stilled", stilled / 1200 + 1).withStyle(ChatFormatting.DARK_GREEN));
        if (DangerConfig.MATURITY.get()) {
            int m = data.maturity();
            out.add(line("maturity", m, m == 0 ? Component.translatable("maturity." + Pestilence.MODID + ".0") : Component.translatable("maturity." + Pestilence.MODID + "." + m))
                    .withStyle(ChatFormatting.GRAY));
        }
        var learned = PlagueMemory.learned(server);
        out.add((learned == null ? line("memory_none")
                : line("memory", Component.translatable("harm." + Pestilence.MODID + "." + learned.name().toLowerCase(java.util.Locale.ROOT))))
                .withStyle(learned == null ? ChatFormatting.GRAY : ChatFormatting.RED));
        Omens.Omen omen = Omens.active(server);
        if (omen != null) out.add(line("omen", Component.translatable("omen." + Pestilence.MODID + "." + omen.key()),
                Omens.get(server).remaining(server) / 20).withStyle(ChatFormatting.DARK_PURPLE));
        if (DangerConfig.HUNTS.get()) out.add(line("mark", Hunts.mark(player), DangerConfig.HUNT_THRESHOLD.get()).withStyle(ChatFormatting.GRAY));
        var zone = Tracker.zoneAt(level, player.blockPosition());
        out.add(zone.map(z -> line("zone_in", (int) z.distance(player.blockPosition()), z.radius()).withStyle(ChatFormatting.RED))
                .orElse(line("zone_out").withStyle(ChatFormatting.GRAY)));
        int[] byStage = new int[5];
        BlockPos nearest = null;
        for (BlockPos n : Tracker.nestsNear(level, pos, RANGE)) {
            BlockState s = level.getBlockState(n);
            if (s.getBlock() instanceof NestBlock) byStage[s.getValue(NestBlock.STAGE)]++;
            if (nearest == null || n.distSqr(pos) < nearest.distSqr(pos)) nearest = n;
        }
        out.add(line("nests", byStage[1], byStage[2], byStage[3], byStage[4]).withStyle(ChatFormatting.GRAY));
        if (nearest != null) out.add(line("nearest_nest", (int) Math.sqrt(nearest.distSqr(pos)), direction(pos, nearest)).withStyle(ChatFormatting.GRAY));
        var knells = level.getEntitiesOfClass(DeathKnell.class, new AABB(pos).inflate(RANGE));
        if (!knells.isEmpty()) {
            DeathKnell k = knells.stream().min(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(pos.getX(), pos.getY(), pos.getZ()))).get();
            out.add(line("knells", knells.size(), (int) Math.sqrt(k.blockPosition().distSqr(pos)), direction(pos, k.blockPosition())).withStyle(ChatFormatting.RED));
        }
        out.add(line("loaded_only").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        return out;
    }
}
