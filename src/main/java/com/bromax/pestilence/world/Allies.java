package com.bromax.pestilence.world;

import com.bromax.pestilence.AllyRegistry;
import com.bromax.pestilence.DangerConfig;
import com.bromax.pestilence.Pestilence;
import com.bromax.pestilence.block.HerbBrazierBlock;
import com.bromax.pestilence.block.PyreBlock;
import com.bromax.pestilence.entity.ally.HallowedKnight;
import com.bromax.pestilence.entity.ally.Herbwife;
import com.bromax.pestilence.entity.ally.LazarettoNurse;
import com.bromax.pestilence.entity.ally.MendicantFriar;
import com.bromax.pestilence.entity.ally.Ratter;
import com.bromax.pestilence.entity.ally.Searcher;
import com.bromax.pestilence.entity.ally.Watchman;
import com.bromax.pestilence.phase.PestilenceData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.AABB;

/**
 * The plague's opponents among the living, and where they turn up. Checked every minute per
 * Overworld player: Watchmen post themselves in villages from the Outbreak (two a village); stray
 * Ratters hang about villages; a Searcher comes to a village where a pyre is burning; the Herbwife
 * and (from the Heralds) the Mendicant Friar wander in like the Plague Doctor; a Lazaretto Nurse
 * settles by a lit herb brazier with two or more beds around it. The Hallowed Knight answers a
 * Hallowed Votive lit by night (see VotiveShrineBlock), once a night per player.
 */
public final class Allies {
    private static final ResourceLocation HEALTH = Pestilence.id("ally_health");
    private static final ResourceLocation DAMAGE = Pestilence.id("ally_damage");

    private Allies() {}

    /** The allies' health and damage multipliers (config): Vanilla+ by default, raised for harsher packs. */
    public static void strengthen(Mob mob) {
        double hp = DangerConfig.ALLY_HEALTH.get(), dmg = DangerConfig.ALLY_DAMAGE.get();
        var h = mob.getAttribute(Attributes.MAX_HEALTH);
        if (h != null && hp != 1 && !h.hasModifier(HEALTH)) h.addTransientModifier(new AttributeModifier(HEALTH, hp - 1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        var d = mob.getAttribute(Attributes.ATTACK_DAMAGE);
        if (d != null && dmg != 1 && !d.hasModifier(DAMAGE)) d.addTransientModifier(new AttributeModifier(DAMAGE, dmg - 1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        mob.setHealth(mob.getMaxHealth());
    }

    public static void tick(ServerLevel level, ServerPlayer player) {
        if (!DangerConfig.ALLIES.get() || level.dimension() != Level.OVERWORLD || player.isSpectator()) return;
        if (player.tickCount % 1200 != 600) return;
        int phase = PestilenceData.phase(level);
        var random = level.random;
        BlockPos pos = player.blockPosition();
        var village = VillageOutbreaks.centre(level, pos, VillageOutbreaks.RADIUS);
        if (village.isPresent()) {
            BlockPos centre = village.get();
            if (phase >= DangerConfig.WATCHMAN_PHASE.get() && count(level, Watchman.class, centre, 64) < 2 && random.nextDouble() < 0.5) {
                Watchman w = spawn(level, AllyRegistry.WATCHMAN.get(), centre, 4, 16);
                if (w != null) w.setPost(centre);
            }
            if (phase >= 1 && count(level, Ratter.class, centre, 64) == 0 && random.nextDouble() < 0.15) spawn(level, AllyRegistry.RATTER.get(), centre, 4, 20);
            if (phase >= 2 && count(level, Searcher.class, centre, 64) == 0 && random.nextDouble() < 0.4 && litPyreNear(level, pos, 24)) {
                spawn(level, AllyRegistry.SEARCHER.get(), pos, 12, 20);
            }
        }
        if (random.nextDouble() < DangerConfig.HERBWIFE_CHANCE.get() && count(level, Herbwife.class, pos, 96) == 0) {
            Herbwife h = spawn(level, AllyRegistry.HERBWIFE.get(), pos, 16, 32);
            if (h != null) h.setDespawnDelay(24000);
        }
        if (phase >= DangerConfig.FRIAR_PHASE.get() && random.nextDouble() < DangerConfig.FRIAR_CHANCE.get() && count(level, MendicantFriar.class, pos, 128) == 0) {
            MendicantFriar f = spawn(level, AllyRegistry.MENDICANT_FRIAR.get(), pos, 16, 32);
            if (f != null) {
                f.setDespawnDelay(24000);
                player.displayClientMessage(Component.translatable("message.bromaxpestilence.friar_near").withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC), true);
            }
        }
        settleNurse(level, player);
    }

    /** A lit herb brazier near the player with two or more beds within 8 blocks of it is a lazaretto: a nurse comes. */
    private static void settleNurse(ServerLevel level, ServerPlayer player) {
        for (BlockPos p : BlockPos.betweenClosed(player.blockPosition().offset(-8, -3, -8), player.blockPosition().offset(8, 3, 8))) {
            BlockState s = level.getBlockState(p);
            if (!(s.getBlock() instanceof HerbBrazierBlock) || !s.getValue(HerbBrazierBlock.LIT)) continue;
            BlockPos brazier = p.immutable();
            if (count(level, LazarettoNurse.class, brazier, 32) > 0) return;
            int beds = 0;
            for (BlockPos b : BlockPos.betweenClosed(brazier.offset(-8, -2, -8), brazier.offset(8, 2, 8))) {
                BlockState bs = level.getBlockState(b);
                if (bs.is(BlockTags.BEDS) && bs.getValue(BedBlock.PART) == BedPart.HEAD) beds++;
            }
            if (beds < 2) return;
            LazarettoNurse nurse = spawn(level, AllyRegistry.LAZARETTO_NURSE.get(), brazier, 2, 5);
            if (nurse != null) {
                nurse.setWard(brazier);
                player.sendSystemMessage(Component.translatable("message.bromaxpestilence.nurse_arrives").withStyle(ChatFormatting.GREEN));
            }
            return;
        }
    }

    /** A Hallowed Votive lit by night: a Hallowed Knight answers, once a night per player. */
    public static void answerHallowedVotive(ServerLevel level, BlockPos shrine, ServerPlayer player) {
        if (!DangerConfig.ALLIES.get()) return;
        long time = level.getDayTime() % 24000;
        if (time < 13000 || time >= 23000) {
            player.displayClientMessage(Component.translatable("message.bromaxpestilence.knight_by_night").withStyle(ChatFormatting.GRAY), false);
            return;
        }
        long night = level.getDayTime() / 24000;
        var data = player.getPersistentData();
        if (data.getLong("bromaxpestilence_knight_night") == night + 1) {
            player.displayClientMessage(Component.translatable("message.bromaxpestilence.knight_already").withStyle(ChatFormatting.GRAY), false);
            return;
        }
        HallowedKnight knight = spawn(level, AllyRegistry.HALLOWED_KNIGHT.get(), shrine, 2, 4);
        if (knight == null) return;
        data.putLong("bromaxpestilence_knight_night", night + 1);
        knight.setCaller(player);
        level.sendParticles(ParticleTypes.END_ROD, knight.getX(), knight.getY() + 1, knight.getZ(), 40, 0.4, 1, 0.4, 0.05);
        level.playSound(null, shrine, SoundEvents.BEACON_ACTIVATE, SoundSource.NEUTRAL, 1.5f, 1.2f);
        player.sendSystemMessage(Component.translatable("message.bromaxpestilence.knight_answers").withStyle(ChatFormatting.GOLD));
    }

    private static boolean litPyreNear(ServerLevel level, BlockPos pos, int r) {
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-r, -4, -r), pos.offset(r, 4, r))) {
            BlockState s = level.getBlockState(p);
            if (s.getBlock() instanceof PyreBlock && s.getValue(PyreBlock.LIT)) return true;
        }
        return false;
    }

    private static int count(ServerLevel level, Class<? extends Mob> type, BlockPos at, double r) {
        return level.getEntitiesOfClass(type, new AABB(at).inflate(r), Mob::isAlive).size();
    }

    /** Open floor at about this height (indoors too): a sturdy block with room for the mob above it, dry. */
    private static BlockPos floor(ServerLevel level, EntityType<?> type, int x, int y, int z) {
        for (int dy = 4; dy >= -6; dy--) {
            BlockPos pos = new BlockPos(x, y + dy, z);
            if (!level.isLoaded(pos) || !level.getFluidState(pos).isEmpty()) continue;
            if (level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), net.minecraft.core.Direction.UP)
                    && level.noCollision(type.getSpawnAABB(x + 0.5, pos.getY(), z + 0.5))) return pos;
        }
        return null;
    }

    private static <T extends Mob> T spawn(ServerLevel level, EntityType<T> type, BlockPos near, double min, double max) {
        for (int attempt = 0; attempt < 12; attempt++) {
            float angle = level.random.nextFloat() * Mth.TWO_PI;
            double dist = min + level.random.nextDouble() * (max - min);
            int x = Mth.floor(near.getX() + Mth.cos(angle) * dist), z = Mth.floor(near.getZ() + Mth.sin(angle) * dist);
            BlockPos pos = floor(level, type, x, near.getY(), z);
            if (pos == null) continue;
            T mob = type.create(level);
            if (mob == null) return null;
            mob.moveTo(x + 0.5, pos.getY(), z + 0.5, level.random.nextFloat() * 360, 0);
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null);
            level.addFreshEntity(mob);
            return mob;
        }
        return null;
    }
}
