package com.bromax.pestilence.world;

import com.bromax.pestilence.DangerConfig;
import com.bromax.pestilence.Pestilence;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Omens: when the plague is badly hurt (a nest destroyed, a Form or boss felled, a full-grown Knell
 * brought down) it may answer with a short curse on the world. Never silent: an Omen is announced
 * with a bell, its name and what it does, and a bar at the top of the screen counts it down. One
 * at a time, then a rest. The Reliquary keeps its wearer out of it.
 */
public class Omens extends SavedData {
    private static final String NAME = "bromaxpestilence_omens";
    private static final Factory<Omens> FACTORY = new Factory<>(Omens::new, Omens::load, null);

    public enum Omen {
        /** Plague creatures near players are hastened. */
        DEAD_WALK_FASTER,
        /** Players hunger. */
        FOOD_SOURS,
        /** Every blow you strike costs your weapon extra wear. */
        BLADES_DULL,
        /** Healing is halved. */
        WOUNDS_FESTER,
        /** More Death-Knells rise from the fallen. */
        KNELL_ANSWERS;

        public String key() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    private int active = -1;
    private long until;
    private long restUntil;
    private ServerBossEvent bar;

    public static Omens get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, NAME);
    }

    /** The Omen in force, or null. */
    public static Omen active(MinecraftServer server) {
        if (server == null) return null;
        Omens o = get(server);
        return o.active >= 0 && server.overworld().getGameTime() < o.until ? Omen.values()[o.active] : null;
    }

    /** The plague has been badly hurt near this spot: maybe it answers. */
    public static void provoke(MinecraftServer server, BlockPos where) {
        if (server == null || !DangerConfig.OMENS.get()) return;
        Omens o = get(server);
        long now = server.overworld().getGameTime();
        if (o.active >= 0 && now < o.until || now < o.restUntil) return;
        if (server.overworld().random.nextDouble() >= DangerConfig.OMEN_CHANCE.get()) return;
        o.begin(server, Omen.values()[server.overworld().random.nextInt(Omen.values().length)]);
    }

    public void begin(MinecraftServer server, Omen omen) {
        active = omen.ordinal();
        until = server.overworld().getGameTime() + DangerConfig.OMEN_TICKS.get();
        setDirty();
        Component title = Component.translatable("message." + Pestilence.MODID + ".omen", Component.translatable("omen." + Pestilence.MODID + "." + omen.key()))
                .withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD);
        Component detail = Component.translatable("omen." + Pestilence.MODID + "." + omen.key() + ".desc").withStyle(ChatFormatting.GRAY);
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            p.sendSystemMessage(title);
            p.sendSystemMessage(detail);
            p.playNotifySound(SoundEvents.BELL_RESONATE, SoundSource.AMBIENT, 1f, 0.5f);
        }
    }

    public void end(MinecraftServer server) {
        if (active < 0) return;
        active = -1;
        restUntil = server.overworld().getGameTime() + DangerConfig.OMEN_COOLDOWN.get();
        setDirty();
        if (bar != null) {
            bar.removeAllPlayers();
            bar = null;
        }
        Component msg = Component.translatable("message." + Pestilence.MODID + ".omen_ends").withStyle(ChatFormatting.DARK_GREEN);
        for (ServerPlayer p : server.getPlayerList().getPlayers()) p.sendSystemMessage(msg);
    }

    /** Every second: keep the countdown bar on everyone's screen, and end it when it runs out. */
    public void tick(MinecraftServer server) {
        if (active < 0) return;
        long now = server.overworld().getGameTime();
        if (now >= until) {
            end(server);
            return;
        }
        Omen omen = Omen.values()[active];
        if (bar == null) {
            bar = new ServerBossEvent(Component.translatable("omen." + Pestilence.MODID + "." + omen.key()), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS);
        }
        bar.setProgress(Math.max(0, Math.min(1, (until - now) / (float) DangerConfig.OMEN_TICKS.get())));
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (!bar.getPlayers().contains(p)) bar.addPlayer(p);
        }
    }

    public long remaining(MinecraftServer server) {
        return active < 0 ? 0 : Math.max(0, until - server.overworld().getGameTime());
    }

    private static Omens load(CompoundTag tag, HolderLookup.Provider registries) {
        Omens o = new Omens();
        o.active = tag.contains("active") ? tag.getInt("active") : -1;
        if (o.active >= Omen.values().length) o.active = -1;
        o.until = tag.getLong("until");
        o.restUntil = tag.getLong("restUntil");
        return o;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("active", active);
        tag.putLong("until", until);
        tag.putLong("restUntil", restUntil);
        return tag;
    }
}
