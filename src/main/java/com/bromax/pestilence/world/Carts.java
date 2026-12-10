package com.bromax.pestilence.world;

import com.bromax.pestilence.DangerConfig;
import com.bromax.pestilence.ModRegistry;
import com.bromax.pestilence.Plague;
import com.bromax.pestilence.block.NestKind;
import com.bromax.pestilence.entity.Corpse;
import com.bromax.pestilence.entity.PlagueCart;
import com.bromax.pestilence.phase.PestilenceData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Dead-carts (SRP's Dispatchers, made readable): from the Outbreak a cart may set out from 64-96
 * blocks away toward a spot near a player, ringing its bell, with two of the Afflicted walking
 * beside it. If it arrives, it tips out its dead and a young nest opens where it stopped. Break it
 * on the road and nothing comes of it. One at a time, and never ending near anyone's bed.
 */
public final class Carts {
    private Carts() {}

    public static void tick(ServerLevel level, ServerPlayer player) {
        if (!DangerConfig.CARTS.get() || player.isCreative() || player.isSpectator()) return;
        if (player.tickCount % DangerConfig.CART_CHECK_TICKS.get() != 0) return;
        if (PestilenceData.phase(level) < DangerConfig.CART_PHASE.get()) return;
        if (level.random.nextDouble() >= DangerConfig.CART_CHANCE.get()) return;
        if (level.getEntities(EntityTypeTest.forClass(PlagueCart.class), PlagueCart::isAlive).size() >= DangerConfig.CART_MAX_LOADED.get()) return;
        send(level, player);
    }

    /** Sets a cart on the road toward the player. Returns it, or null if there was nowhere to start or end. */
    public static PlagueCart send(ServerLevel level, ServerPlayer player) {
        BlockPos goal = null;
        for (int i = 0; i < 12 && goal == null; i++) {
            float a = level.random.nextFloat() * Mth.TWO_PI;
            double d = 16 + level.random.nextDouble() * 24;
            BlockPos at = ground(level, player.getX() + Mth.cos(a) * d, player.getZ() + Mth.sin(a) * d);
            if (at != null && allowedEnd(level, at)) goal = at;
        }
        if (goal == null) return null;
        for (int i = 0; i < 12; i++) {
            float a = level.random.nextFloat() * Mth.TWO_PI;
            double d = 64 + level.random.nextDouble() * 32;
            BlockPos start = ground(level, player.getX() + Mth.cos(a) * d, player.getZ() + Mth.sin(a) * d);
            if (start == null || Tracker.inBrazier(level, start)) continue;
            PlagueCart cart = com.bromax.pestilence.ScourgeRegistry.PLAGUE_CART.get().create(level);
            if (cart == null) return null;
            cart.moveTo(start.getX() + 0.5, start.getY(), start.getZ() + 0.5, level.random.nextFloat() * 360, 0);
            cart.finalizeSpawn(level, level.getCurrentDifficultyAt(start), MobSpawnType.EVENT, null);
            cart.setDestination(goal);
            level.addFreshEntity(cart);
            for (int e = 0; e < 2; e++) escort(level, cart);
            Component msg = Component.translatable("message.bromaxpestilence.cart_sets_out", direction(player, start))
                    .withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC);
            for (ServerPlayer p : level.players()) if (p.blockPosition().distSqr(start) < 128 * 128) p.sendSystemMessage(msg);
            player.playNotifySound(SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 0.6f, 1.9f);
            return cart;
        }
        return null;
    }

    private static void escort(ServerLevel level, PlagueCart cart) {
        Mob mob = ModRegistry.AFFLICTED_VILLAGER.get().create(level);
        if (mob == null) return;
        mob.moveTo(cart.getX() + level.random.nextGaussian(), cart.getY(), cart.getZ() + level.random.nextGaussian(), cart.getYRot(), 0);
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(cart.blockPosition()), MobSpawnType.EVENT, null);
        mob.setPersistenceRequired();
        level.addFreshEntity(mob);
    }

    /** "to the north-east" and the like, from the player to a spot. */
    private static Component direction(ServerPlayer player, BlockPos at) {
        double dx = at.getX() - player.getX(), dz = at.getZ() - player.getZ();
        int octant = Math.floorMod((int) Math.round(Math.atan2(dx, -dz) / (Math.PI / 4)), 8);
        return Component.translatable("message.bromaxpestilence.dir." + octant);
    }

    /** Never ends within 32 blocks of any player's bed or respawn point, nor in a brazier's circle. */
    private static boolean allowedEnd(ServerLevel level, BlockPos pos) {
        if (Tracker.inBrazier(level, pos) || Tracker.nestWithin(level, pos, 16)) return false;
        for (ServerPlayer p : level.getServer().getPlayerList().getPlayers()) {
            BlockPos home = p.getRespawnPosition();
            if (home != null && p.getRespawnDimension() == Level.OVERWORLD && home.distSqr(pos) < 32 * 32) return false;
        }
        return true;
    }

    private static BlockPos ground(ServerLevel level, double x, double z) {
        int bx = Mth.floor(x), bz = Mth.floor(z);
        BlockPos pos = new BlockPos(bx, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz), bz);
        if (!level.isLoaded(pos) || !level.getFluidState(pos.below()).isEmpty()) return null;
        return pos;
    }

    /** It got there: its dead are tipped out and a young nest opens. */
    public static void arrive(ServerLevel level, PlagueCart cart, BlockPos at) {
        BlockPos pos = cart.blockPosition();
        if (allowedEnd(level, pos)) {
            NestKind kind = NestSeeding.kindFor(Math.max(PestilenceData.phase(level), NestKind.WARREN.phase), level.random);
            if (kind != null && !NestSeeding.placeAt(level, pos, kind)) NestSeeding.placeNear(level, pos, kind, 3);
            Plague.addPoints(level, DangerConfig.POINTS_CART_ARRIVED.get());
        }
        for (int i = 0; i < 3; i++) {
            EntityType<?> who = level.random.nextBoolean() ? EntityType.VILLAGER : EntityType.COW;
            Corpse.place(level, who, 0, cart.getX() + level.random.nextGaussian(), cart.getY(), cart.getZ() + level.random.nextGaussian(), level.random.nextFloat() * 360);
        }
        level.sendParticles(ParticleTypes.LARGE_SMOKE, cart.getX(), cart.getY() + 1, cart.getZ(), 40, 1, 0.6, 1, 0.02);
        level.playSound(null, pos, SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 4f, 0.5f);
        Component msg = Component.translatable("message.bromaxpestilence.cart_arrives").withStyle(ChatFormatting.DARK_RED);
        for (ServerPlayer p : level.players()) if (p.blockPosition().distSqr(pos) < 96 * 96) p.sendSystemMessage(msg);
        cart.discard();
    }

    public static void broken(ServerLevel level, PlagueCart cart) {
        Component msg = Component.translatable("message.bromaxpestilence.cart_broken").withStyle(ChatFormatting.DARK_GREEN);
        for (ServerPlayer p : level.players()) if (p.blockPosition().distSqr(cart.blockPosition()) < 96 * 96) p.sendSystemMessage(msg);
    }
}
