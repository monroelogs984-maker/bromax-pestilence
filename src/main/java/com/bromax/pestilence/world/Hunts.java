package com.bromax.pestilence.world;

import com.bromax.pestilence.DangerConfig;
import com.bromax.pestilence.DangerRegistry;
import com.bromax.pestilence.ModRegistry;
import com.bromax.pestilence.Pestilence;
import com.bromax.pestilence.entity.PhaseGated;
import com.bromax.pestilence.phase.Phase;
import com.bromax.pestilence.phase.PestilenceData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Hunts. Every plague creature you kill marks you a little; the mark fades day by day. Past the
 * threshold you are Marked (an effect icon and a warning: crows follow you), and at the next dusk
 * the plague hunts you: waves of its creatures close in from out of sight, every half minute.
 * Lighting a votive marks you too. Never without warning; a hunt only comes at dusk.
 */
public final class Hunts {
    private static final Map<UUID, Run> RUNS = new HashMap<>();

    private record Run(int wavesLeft, long nextWave) {}

    private static final List<Supplier<? extends EntityType<? extends Mob>>> EARLY = List.of(
            ModRegistry.PLAGUE_RAT, ModRegistry.AFFLICTED_PIG, ModRegistry.AFFLICTED_COW, ModRegistry.AFFLICTED_WOLF, ModRegistry.AFFLICTED_SHEEP);
    private static final List<Supplier<? extends EntityType<? extends Mob>>> LATE = List.of(
            ModRegistry.AFFLICTED_VILLAGER, ModRegistry.GRAVEDIGGER, ModRegistry.FLAGELLANT, ModRegistry.RATCATCHER, ModRegistry.MOURNER,
            ModRegistry.BONE_COLLECTOR, ModRegistry.AFFLICTED_WOLF, ModRegistry.SEWER_RAT);

    private Hunts() {}

    public static int mark(ServerPlayer player) {
        decay(player);
        return player.getData(DangerRegistry.HUNT_MARK);
    }

    private static void decay(ServerPlayer player) {
        long day = player.serverLevel().getDayTime() / 24000L;
        long last = player.getData(DangerRegistry.HUNT_DAY);
        if (day > last) {
            int mark = player.getData(DangerRegistry.HUNT_MARK);
            if (mark > 0) {
                double kept = Math.pow(DangerConfig.HUNT_DECAY.get(), Math.min(30, day - last));
                player.setData(DangerRegistry.HUNT_MARK, (int) Math.floor(mark * kept));
            }
            player.setData(DangerRegistry.HUNT_DAY, day);
        }
    }

    /** Add to a player's mark (kills, votives). Crossing the threshold Marks them, with a warning. */
    public static void add(ServerPlayer player, int amount) {
        if (!DangerConfig.HUNTS.get() || amount <= 0) return;
        if (com.bromax.pestilence.gear.Gear.wearing(player, com.bromax.pestilence.GearRegistry.ABRACADABRA_AMULET.get())) amount = Math.max(1, amount * 3 / 4);
        int before = mark(player);
        int now = before + amount;
        player.setData(DangerRegistry.HUNT_MARK, now);
        int threshold = DangerConfig.HUNT_THRESHOLD.get();
        if (before < threshold && now >= threshold && PestilenceData.phase(player.level()) >= DangerConfig.HUNT_MIN_PHASE.get()) {
            player.addEffect(new MobEffectInstance(DangerRegistry.MARKED, -1, 0, false, false, true));
            player.sendSystemMessage(Component.translatable("message." + Pestilence.MODID + ".marked").withStyle(ChatFormatting.DARK_RED));
            player.playNotifySound(SoundEvents.PARROT_IMITATE_PHANTOM, SoundSource.HOSTILE, 1f, 0.6f);
        }
    }

    /** Every second for each Overworld player: start a hunt at dusk, and send its waves. */
    public static void tick(ServerLevel level, ServerPlayer player) {
        if (!DangerConfig.HUNTS.get()) return;
        long time = level.getDayTime() % 24000L;
        Run run = RUNS.get(player.getUUID());
        if (run == null) {
            if (time < 12400 || time > 12700 || PestilenceData.phase(level) < DangerConfig.HUNT_MIN_PHASE.get()) return;
            if (mark(player) < DangerConfig.HUNT_THRESHOLD.get()) return;
            int phase = PestilenceData.phase(level);
            run = new Run(2 + phase / 3, level.getGameTime() + 200);
            RUNS.put(player.getUUID(), run);
            player.setData(DangerRegistry.HUNT_MARK, 0);
            player.removeEffect(DangerRegistry.MARKED);
            player.sendSystemMessage(Component.translatable("message." + Pestilence.MODID + ".hunt_begins").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD));
            player.playNotifySound(SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 1.5f, 0.35f);
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE, player.getX(), player.getY() + 12, player.getZ(), 30, 6, 1, 6, 0.01);
            return;
        }
        if (level.getGameTime() < run.nextWave) return;
        if (run.wavesLeft <= 0 || !player.isAlive() || level.dimension() != player.level().dimension()) {
            RUNS.remove(player.getUUID());
            player.sendSystemMessage(Component.translatable("message." + Pestilence.MODID + ".hunt_ends").withStyle(ChatFormatting.DARK_GREEN));
            return;
        }
        boolean last = run.wavesLeft == 1;
        wave(level, player, last);
        RUNS.put(player.getUUID(), new Run(run.wavesLeft - 1, level.getGameTime() + 600));
    }

    private static void wave(ServerLevel level, ServerPlayer player, boolean last) {
        int phase = PestilenceData.phase(level);
        int size = 3 + phase / 3;
        List<Supplier<? extends EntityType<? extends Mob>>> pool = phase >= Phase.HERALDS ? LATE : EARLY;
        float base = player.getRandom().nextFloat() * Mth.TWO_PI;
        int sent = 0;
        for (int i = 0; i < size * 3 && sent < size; i++) {
            EntityType<? extends Mob> type = pool.get(player.getRandom().nextInt(pool.size())).get();
            if (spawnNear(level, player, type, base) != null) sent++;
        }
        if (last && phase >= Phase.BLACK_DEATH && com.bromax.pestilence.PestConfig.FORMS_ENABLED.get()) {
            spawnNear(level, player, player.getRandom().nextBoolean() ? ModRegistry.GNAWING_MASS.get() : ModRegistry.BLACKENED.get(), base);
        }
        if (sent > 0) {
            player.sendSystemMessage(Component.translatable("message." + Pestilence.MODID + (last ? ".hunt_last_wave" : ".hunt_wave")).withStyle(ChatFormatting.RED), true);
            player.playNotifySound(SoundEvents.ZOMBIE_VILLAGER_AMBIENT, SoundSource.HOSTILE, 1f, 0.5f);
        }
    }

    private static Mob spawnNear(ServerLevel level, ServerPlayer player, EntityType<? extends Mob> type, float base) {
        for (int attempt = 0; attempt < 8; attempt++) {
            float angle = base + (player.getRandom().nextFloat() - 0.5f) * 1.6f;
            double dist = 14 + player.getRandom().nextDouble() * 8;
            int x = Mth.floor(player.getX() + Mth.cos(angle) * dist), z = Mth.floor(player.getZ() + Mth.sin(angle) * dist);
            BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            if (!level.isLoaded(pos) || Math.abs(pos.getY() - player.getBlockY()) > 10) continue;
            if (!SpawnPlacements.isSpawnPositionOk(type, level, pos) || Tracker.inBrazier(level, pos)) continue;
            Mob mob = type.create(level);
            if (mob == null) return null;
            if (mob instanceof PhaseGated gated && PestilenceData.phase(level) < Math.min(gated.minPhase(), Phase.RAT_SEASON)) {
                mob.discard();
                return null;
            }
            mob.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, player.getRandom().nextFloat() * 360f, 0f);
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
            mob.setTarget(player);
            level.addFreshEntity(mob);
            return mob;
        }
        return null;
    }

    public static boolean hunting(ServerPlayer player) {
        return RUNS.containsKey(player.getUUID());
    }

    public static void clear() {
        RUNS.clear();
    }
}
