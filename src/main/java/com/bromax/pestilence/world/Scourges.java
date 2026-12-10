package com.bromax.pestilence.world;

import com.bromax.pestilence.DangerConfig;
import com.bromax.pestilence.Pestilence;
import com.bromax.pestilence.ScourgeRegistry;
import com.bromax.pestilence.block.NestBlock;
import com.bromax.pestilence.entity.form.Blackened;
import com.bromax.pestilence.entity.form.ChokingShade;
import com.bromax.pestilence.entity.form.FormMob;
import com.bromax.pestilence.entity.form.GnawingMass;
import com.bromax.pestilence.entity.form.Mouldhusk;
import com.bromax.pestilence.entity.scourge.ScourgeMob;
import com.bromax.pestilence.phase.Phase;
import com.bromax.pestilence.phase.PestilenceData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.List;
import java.util.function.Supplier;

/**
 * Where Scourges come from and what they may break.
 * <ul>
 *   <li><b>Ascension:</b> a Pestilent Form that kills {@code ascendKills} more times churns for six
 *   seconds (announced) and becomes one of its line's two Scourges.</li>
 *   <li><b>Zone cores:</b> at night, a player standing in a Plague Zone's core has a small chance each
 *   check that one rises nearby (announced, with a roar).</li>
 * </ul>
 * Both are phase-gated, capped world-wide and kept apart, so a Scourge is an event, not a crowd.
 */
public final class Scourges {
    private Scourges() {}

    public static final TagKey<Block> SCOURGE_PROOF = TagKey.create(Registries.BLOCK, Pestilence.id("scourge_proof"));

    public static boolean enabled() {
        return DangerConfig.SCOURGES.get();
    }

    // ---- lines -----------------------------------------------------------------------------------

    /** The two Scourges each Form line can ascend into. */
    public static List<Supplier<? extends EntityType<? extends ScourgeMob>>> lineOf(FormMob form) {
        if (form instanceof ChokingShade) return List.of(ScourgeRegistry.STILTSHADE, ScourgeRegistry.CARRION_SHROUD);
        if (form instanceof Blackened) return List.of(ScourgeRegistry.CINDERHOUND, ScourgeRegistry.ASH_SOWER);
        if (form instanceof Mouldhusk) return List.of(ScourgeRegistry.MOULD_COLOSSUS, ScourgeRegistry.ROTBELL);
        if (form instanceof GnawingMass) return List.of(ScourgeRegistry.WARREN_TITAN, ScourgeRegistry.GNAWING_RAM);
        return List.of();
    }

    /** All eight, for zone spawns with no nest nearby. */
    public static final List<Supplier<? extends EntityType<? extends ScourgeMob>>> ALL = List.of(
            ScourgeRegistry.STILTSHADE, ScourgeRegistry.CARRION_SHROUD, ScourgeRegistry.CINDERHOUND, ScourgeRegistry.ASH_SOWER,
            ScourgeRegistry.MOULD_COLOSSUS, ScourgeRegistry.ROTBELL, ScourgeRegistry.WARREN_TITAN, ScourgeRegistry.GNAWING_RAM);

    // ---- caps ------------------------------------------------------------------------------------

    public static List<? extends ScourgeMob> loaded(ServerLevel level) {
        return level.getEntities(EntityTypeTest.forClass(ScourgeMob.class), ScourgeMob::isAlive);
    }

    /** Room for one more here: under the world cap and not near another. */
    public static boolean room(ServerLevel level, BlockPos pos) {
        var all = loaded(level);
        if (all.size() >= DangerConfig.SCOURGE_MAX_LOADED.get()) return false;
        double spacing = DangerConfig.SCOURGE_SPACING.get();
        return all.stream().noneMatch(s -> s.blockPosition().distSqr(pos) < spacing * spacing);
    }

    // ---- ascension -------------------------------------------------------------------------------

    public static boolean canAscend(ServerLevel level, FormMob form, int kills) {
        int need = DangerConfig.SCOURGE_ASCEND_KILLS.get();
        return enabled() && need > 0 && kills >= need && !(form instanceof ScourgeMob) && !lineOf(form).isEmpty()
                && PestilenceData.phase(level) >= DangerConfig.SCOURGE_PHASE.get() && room(level, form.blockPosition());
    }

    /** The Form is gone; a Scourge of its line stands in its place at full health. */
    public static void ascend(ServerLevel level, FormMob form) {
        var line = lineOf(form);
        if (line.isEmpty()) return;
        // in water, any line ascends into the Sunken Hulk
        EntityType<? extends ScourgeMob> type = form.isInWater() ? ScourgeRegistry.SUNKEN_HULK.get() : line.get(level.random.nextInt(line.size())).get();
        ScourgeMob scourge = type.create(level);
        if (scourge == null) return;
        scourge.moveTo(form.getX(), form.getY(), form.getZ(), form.getYRot(), 0);
        scourge.finalizeSpawn(level, level.getCurrentDifficultyAt(form.blockPosition()), MobSpawnType.CONVERSION, null);
        if (form.getTarget() != null) scourge.setTarget(form.getTarget());
        form.discard();
        level.addFreshEntity(scourge);
        rise(level, scourge, "message.bromaxpestilence.scourge_ascends", form.getDisplayName());
    }

    private static void rise(ServerLevel level, ScourgeMob scourge, String key, Component from) {
        level.sendParticles(ParticleTypes.LARGE_SMOKE, scourge.getX(), scourge.getY() + scourge.getBbHeight() * 0.5, scourge.getZ(), 120,
                scourge.getBbWidth(), scourge.getBbHeight() * 0.5, scourge.getBbWidth(), 0.06);
        level.playSound(null, scourge.blockPosition(), SoundEvents.WARDEN_EMERGE, SoundSource.HOSTILE, 4f, 0.6f);
        level.playSound(null, scourge.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 2f, 0.5f);
        Component msg = from == null ? Component.translatable(key, scourge.getDisplayName()) : Component.translatable(key, from, scourge.getDisplayName());
        level.players().stream().filter(p -> p.blockPosition().distSqr(scourge.blockPosition()) < 96 * 96)
                .forEach(p -> p.sendSystemMessage(msg.copy().withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD)));
    }

    // ---- zone cores at night ---------------------------------------------------------------------

    public static void tick(ServerLevel level, ServerPlayer player) {
        if (!enabled() || !DangerConfig.ZONES.get()) return;
        double chance = DangerConfig.SCOURGE_ZONE_CHANCE.get();
        if (chance <= 0 || player.isCreative() || player.isSpectator()) return;
        if (player.tickCount % DangerConfig.SCOURGE_CHECK_TICKS.get() != 0) return;
        long time = level.getDayTime() % 24000L;
        if (time < 13000 || time > 23000) return;
        if (PestilenceData.phase(level) < DangerConfig.SCOURGE_PHASE.get()) return;
        if (!Tracker.inZoneCore(level, player.blockPosition())) return;
        if (level.random.nextDouble() >= chance) return;
        if (!room(level, player.blockPosition())) return;
        if (player.isInWater() || player.getVehicle() instanceof net.minecraft.world.entity.vehicle.VehicleEntity && player.getVehicle().isInWater()) {
            spawnInWater(level, player);
        } else {
            spawnNear(level, player, pick(level, player.blockPosition()));
        }
    }

    /** The nearest nest's line decides; the Rot takes some from the Danse Macabre. */
    public static EntityType<? extends ScourgeMob> pick(ServerLevel level, BlockPos pos) {
        var r = level.random;
        if (PestilenceData.phase(level) >= Phase.DANSE_MACABRE && r.nextFloat() < 0.4f) {
            return (r.nextBoolean() ? ScourgeRegistry.MOULD_COLOSSUS : ScourgeRegistry.ROTBELL).get();
        }
        var nest = Tracker.nearestNest(level, pos, 160);
        if (nest.isPresent() && level.getBlockState(nest.get()).getBlock() instanceof NestBlock block) {
            return switch (block.kind()) {
                case WARREN -> (r.nextBoolean() ? ScourgeRegistry.WARREN_TITAN : ScourgeRegistry.GNAWING_RAM).get();
                case WELL -> (r.nextBoolean() ? ScourgeRegistry.STILTSHADE : ScourgeRegistry.CARRION_SHROUD).get();
                case PIT -> (r.nextBoolean() ? ScourgeRegistry.CINDERHOUND : ScourgeRegistry.ASH_SOWER).get();
            };
        }
        return ALL.get(r.nextInt(ALL.size())).get();
    }

    /** Rises 24 to 36 blocks from the player, on open ground, never in a brazier's circle. */
    public static ScourgeMob spawnNear(ServerLevel level, ServerPlayer player, EntityType<? extends ScourgeMob> type) {
        for (int attempt = 0; attempt < 12; attempt++) {
            float angle = level.random.nextFloat() * Mth.TWO_PI;
            double dist = 24 + level.random.nextDouble() * 12;
            int x = Mth.floor(player.getX() + Mth.cos(angle) * dist), z = Mth.floor(player.getZ() + Mth.sin(angle) * dist);
            BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            if (!level.isLoaded(pos) || Math.abs(pos.getY() - player.getBlockY()) > 16) continue;
            if (Tracker.inBrazier(level, pos) || !level.noCollision(type.getSpawnAABB(x + 0.5, pos.getY(), z + 0.5))) continue;
            if (!SpawnPlacements.isSpawnPositionOk(type, level, pos) && type != ScourgeRegistry.CARRION_SHROUD.get()) continue;
            ScourgeMob mob = type.create(level);
            if (mob == null) return null;
            mob.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, level.random.nextFloat() * 360f, 0f);
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
            mob.setTarget(player);
            level.addFreshEntity(mob);
            rise(level, mob, "message.bromaxpestilence.scourge_rises", null);
            return mob;
        }
        return null;
    }

    /** A Sunken Hulk rises 16-28 blocks away, a few blocks under the surface, in water deep enough to hold it. */
    public static ScourgeMob spawnInWater(ServerLevel level, ServerPlayer player) {
        EntityType<? extends ScourgeMob> type = ScourgeRegistry.SUNKEN_HULK.get();
        for (int attempt = 0; attempt < 16; attempt++) {
            float angle = level.random.nextFloat() * Mth.TWO_PI;
            double dist = 16 + level.random.nextDouble() * 12;
            int x = Mth.floor(player.getX() + Mth.cos(angle) * dist), z = Mth.floor(player.getZ() + Mth.sin(angle) * dist);
            BlockPos top = new BlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1, z);
            if (!level.isLoaded(top) || !level.getFluidState(top).is(net.minecraft.tags.FluidTags.WATER)) continue;
            BlockPos pos = top.below(3);
            if (!level.getFluidState(pos).is(net.minecraft.tags.FluidTags.WATER) || !level.noCollision(type.getSpawnAABB(x + 0.5, pos.getY(), z + 0.5))) continue;
            ScourgeMob mob = type.create(level);
            if (mob == null) return null;
            mob.moveTo(x + 0.5, pos.getY(), z + 0.5, level.random.nextFloat() * 360f, 0f);
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
            mob.setTarget(player);
            level.addFreshEntity(mob);
            rise(level, mob, "message.bromaxpestilence.scourge_rises_water", null);
            return mob;
        }
        return null;
    }

    // ---- breaking --------------------------------------------------------------------------------

    /**
     * Whether a Scourge may break this block. Needs the config switch and mobGriefing; never air,
     * fluids, block entities (chests and the like), unbreakable or {@code scourge_proof} blocks,
     * anything harder than the cap, or anything inside a lit brazier's circle.
     */
    public static boolean breakable(ServerLevel level, ScourgeMob mob, BlockPos pos, ScourgeMob.Breaks breaks) {
        if (!DangerConfig.SCOURGE_BREAK_BLOCKS.get() || !level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return false;
        BlockState state = level.getBlockState(pos);
        if (state.isAir() || !state.getFluidState().isEmpty() || state.hasBlockEntity() || state.is(SCOURGE_PROOF)) return false;
        float hardness = state.getDestroySpeed(level, pos);
        if (hardness < 0) return false;
        if (!net.neoforged.neoforge.event.EventHooks.canEntityGrief(level, mob)) return false;
        if (Tracker.inBrazier(level, pos)) return false;
        boolean light = isLight(state);
        boolean ok = switch (breaks) {
            case LIGHT -> light;
            case WOOD -> light || isWood(state);
            case SOIL -> state.is(BlockTags.MINEABLE_WITH_SHOVEL) && hardness <= 0.8f;
            case HEAVY -> light || hardness <= DangerConfig.SCOURGE_MAX_HARDNESS.get();
        };
        return ok && (light ? !hardOpenable(state) : hardness <= DangerConfig.SCOURGE_MAX_HARDNESS.get());
    }

    /** Glass, leaves, plants, and doors, trapdoors and gates you can open by hand. */
    private static boolean isLight(BlockState state) {
        if (state.is(BlockTags.LEAVES) || state.is(net.neoforged.neoforge.common.Tags.Blocks.GLASS_BLOCKS)
                || state.is(net.neoforged.neoforge.common.Tags.Blocks.GLASS_PANES) || state.is(BlockTags.REPLACEABLE)
                || state.is(BlockTags.FLOWERS) || state.is(BlockTags.WOOL_CARPETS)) return true;
        Block b = state.getBlock();
        if (b instanceof DoorBlock door) return door.type().canOpenByHand();
        if (b instanceof TrapDoorBlock) return state.is(BlockTags.WOODEN_TRAPDOORS);
        return b instanceof FenceGateBlock;
    }

    /** Iron doors and trapdoors never count as light. */
    private static boolean hardOpenable(BlockState state) {
        Block b = state.getBlock();
        if (b instanceof DoorBlock door) return !door.type().canOpenByHand();
        if (b instanceof TrapDoorBlock) return !state.is(BlockTags.WOODEN_TRAPDOORS);
        return false;
    }

    private static boolean isWood(BlockState state) {
        return state.is(BlockTags.PLANKS) || state.is(BlockTags.LOGS) || state.is(BlockTags.WOODEN_FENCES) || state.is(BlockTags.WOODEN_STAIRS)
                || state.is(BlockTags.WOODEN_SLABS) || state.is(BlockTags.WOODEN_DOORS) || state.is(BlockTags.WOODEN_TRAPDOORS)
                || state.is(BlockTags.FENCE_GATES) || state.is(BlockTags.MINEABLE_WITH_AXE) && state.getBlock().defaultDestroyTime() <= 2.5f;
    }
}
