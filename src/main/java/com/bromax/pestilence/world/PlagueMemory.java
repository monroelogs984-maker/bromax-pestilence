package com.bromax.pestilence.world;

import com.bromax.pestilence.DangerConfig;
import com.bromax.pestilence.Pestilence;
import com.bromax.pestilence.entity.form.FormMob;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * The plague's memory: every blow players land on its creatures is tallied by kind (melee, arrows,
 * magic, blasts). Once one kind is both past the threshold and at least half of all blows, the
 * plague has learned it: new Forms arrive already hardened against it and Heralds shrug off a share
 * of it. It is announced when learned and when forgotten, and fades by half each day, so changing
 * weapons wins it back.
 */
public class PlagueMemory extends SavedData {
    private static final String NAME = "bromaxpestilence_memory";
    private static final Factory<PlagueMemory> FACTORY = new Factory<>(PlagueMemory::new, PlagueMemory::load, null);

    private final double[] hits = new double[FormMob.Harm.values().length];
    private int learned = -1;
    private long lastDay = -1;

    public static PlagueMemory get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, NAME);
    }

    /** What the plague has learned, or null. */
    public static FormMob.Harm learned(MinecraftServer server) {
        if (server == null || !DangerConfig.MEMORY.get()) return null;
        int l = get(server).learned;
        return l < 0 ? null : FormMob.Harm.values()[l];
    }

    public void record(MinecraftServer server, FormMob.Harm harm) {
        if (!DangerConfig.MEMORY.get()) return;
        hits[harm.ordinal()]++;
        update(server);
        setDirty();
    }

    /** Once a day: the memory fades. */
    public void tick(MinecraftServer server) {
        long day = server.overworld().getDayTime() / 24000L;
        if (lastDay < 0) lastDay = day;
        if (day > lastDay) {
            lastDay = day;
            for (int i = 0; i < hits.length; i++) hits[i] *= DangerConfig.MEMORY_DECAY.get();
            update(server);
            setDirty();
        }
    }

    public double hits(FormMob.Harm harm) {
        return hits[harm.ordinal()];
    }

    private void update(MinecraftServer server) {
        double sum = 0;
        int top = 0;
        for (int i = 0; i < hits.length; i++) {
            sum += hits[i];
            if (hits[i] > hits[top]) top = i;
        }
        int threshold = DangerConfig.MEMORY_THRESHOLD.get();
        int now = learned;
        if (hits[top] >= threshold && hits[top] >= sum * 0.5) now = top;
        else if (learned >= 0 && hits[learned] < threshold * 0.5) now = -1;
        if (now == learned) return;
        int before = learned;
        learned = now;
        Component msg = now >= 0
                ? Component.translatable("message." + Pestilence.MODID + ".memory_learned", Component.translatable("harm." + Pestilence.MODID + "." + FormMob.Harm.values()[now].name().toLowerCase(java.util.Locale.ROOT)))
                        .withStyle(ChatFormatting.DARK_RED)
                : Component.translatable("message." + Pestilence.MODID + ".memory_forgotten", Component.translatable("harm." + Pestilence.MODID + "." + FormMob.Harm.values()[before].name().toLowerCase(java.util.Locale.ROOT)))
                        .withStyle(ChatFormatting.DARK_GREEN);
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            p.sendSystemMessage(msg);
            if (now >= 0) p.playNotifySound(SoundEvents.SHIELD_BLOCK, SoundSource.AMBIENT, 1f, 0.5f);
        }
    }

    private static PlagueMemory load(CompoundTag tag, HolderLookup.Provider registries) {
        PlagueMemory m = new PlagueMemory();
        for (int i = 0; i < m.hits.length; i++) m.hits[i] = tag.getDouble("h" + i);
        m.learned = tag.contains("learned") ? tag.getInt("learned") : -1;
        if (m.learned >= m.hits.length) m.learned = -1;
        m.lastDay = tag.contains("lastDay") ? tag.getLong("lastDay") : -1;
        return m;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        for (int i = 0; i < hits.length; i++) tag.putDouble("h" + i, hits[i]);
        tag.putInt("learned", learned);
        tag.putLong("lastDay", lastDay);
        return tag;
    }
}
