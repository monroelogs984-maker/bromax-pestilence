package com.bromax.pestilence.phase;

import com.bromax.pestilence.PestConfig;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.List;

/**
 * World-wide Plague Points, stored with the Overworld. The phase is derived from the points and
 * the configured thresholds; it rises and falls with them.
 */
public class PestilenceData extends SavedData {
    private static final String NAME = "bromaxpestilence_phase";
    private static final Factory<PestilenceData> FACTORY = new Factory<>(PestilenceData::new, PestilenceData::load, null);

    private double points;
    private int phase;
    private long lastDay = -1;
    private int halt = -1;
    private boolean blackblight;
    private java.util.UUID rider;
    private long riderSince;
    /** Game time before which the phase may not climb again (see DangerConfig.PHASE_MIN_TICKS). */
    private long holdUntil;
    /** Game time until which a votive stills all growth. */
    private long stilledUntil;
    /** Ticks of Overworld play since phase 1, and the Maturity step reached. */
    private long matureTicks;
    private int maturity;
    private boolean forcing;

    public static PestilenceData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, NAME);
    }

    /** Current phase, or 0 on the client / without a server. */
    public static int phase(Level level) {
        MinecraftServer server = level.getServer();
        return server == null ? 0 : get(server).phase();
    }

    private static PestilenceData load(CompoundTag tag, HolderLookup.Provider registries) {
        PestilenceData data = new PestilenceData();
        data.points = tag.getDouble("points");
        data.phase = tag.getInt("phase");
        data.lastDay = tag.contains("lastDay") ? tag.getLong("lastDay") : -1;
        if (tag.hasUUID("rider")) data.rider = tag.getUUID("rider");
        data.riderSince = tag.getLong("riderSince");
        data.halt = tag.contains("halt") ? tag.getInt("halt") : -1;
        data.blackblight = tag.getBoolean("blackblight");
        data.holdUntil = tag.getLong("holdUntil");
        data.stilledUntil = tag.getLong("stilledUntil");
        data.matureTicks = tag.getLong("matureTicks");
        data.maturity = tag.getInt("maturity");
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putDouble("points", points);
        tag.putInt("phase", phase);
        tag.putLong("lastDay", lastDay);
        if (rider != null) tag.putUUID("rider", rider);
        tag.putLong("riderSince", riderSince);
        tag.putInt("halt", halt);
        tag.putBoolean("blackblight", blackblight);
        tag.putLong("holdUntil", holdUntil);
        tag.putLong("stilledUntil", stilledUntil);
        tag.putLong("matureTicks", matureTicks);
        tag.putInt("maturity", maturity);
        return tag;
    }

    public double points() {
        return points;
    }

    public int phase() {
        return blackblight ? Phase.BLACKBLIGHT : phase;
    }

    public boolean blackblight() {
        return blackblight;
    }

    /** The Heart is burned: the secret ninth phase. Points stop mattering until the Black Bloom dies. */
    public void unleash(MinecraftServer server) {
        if (blackblight) return;
        int from = phase();
        blackblight = true;
        setDirty();
        Phase.announce(server, from, Phase.BLACKBLIGHT);
    }

    /** The Black Bloom is dead: the Pestilence is wiped back to nothing. */
    public void cleanse(MinecraftServer server) {
        int from = phase();
        blackblight = false;
        points = 0;
        phase = 0;
        rider = null;
        setDirty();
        if (from != 0) Phase.announce(server, from, 0);
    }

    /** Growth and relief from play. Growth is ignored while a votive burns. */
    public void add(MinecraftServer server, double amount) {
        if (amount > 0 && stilled(server)) return;
        set(server, points + amount);
    }

    /** Commands: ignores the phase hold and votives. */
    public void force(MinecraftServer server, double value) {
        forcing = true;
        try {
            set(server, value);
        } finally {
            forcing = false;
        }
    }

    public boolean stilled(MinecraftServer server) {
        return server.overworld().getGameTime() < stilledUntil;
    }

    /** Ticks left on a votive's stillness (0 when none). */
    public long stilledFor(MinecraftServer server) {
        return Math.max(0, stilledUntil - server.overworld().getGameTime());
    }

    /** A votive is lit: still the growth for this long (capped). */
    public void still(MinecraftServer server, long ticks, long maxTicks) {
        long now = server.overworld().getGameTime();
        stilledUntil = Math.min(Math.max(stilledUntil, now) + ticks, now + maxTicks);
        setDirty();
    }

    /** Ticks left before the phase may climb again (0 when free). */
    public long heldFor(MinecraftServer server) {
        return Math.max(0, holdUntil - server.overworld().getGameTime());
    }

    public int maturity() {
        return maturity;
    }

    /** The highest phase the Pestilence may reach: the config/preset cap, or where a player halted it. */
    public int cap() {
        return halt >= 0 ? Math.min(halt, PestConfig.maxPhase()) : PestConfig.maxPhase();
    }

    public int halted() {
        return halt;
    }

    public void halt(MinecraftServer server, int atPhase) {
        halt = atPhase;
        set(server, points);
    }

    public void resume() {
        halt = -1;
        setDirty();
    }

    public void set(MinecraftServer server, double value) {
        points = Math.max(0, Math.min(value, threshold(Phase.MAX) * 1.25));
        if (cap() < Phase.MAX) points = Math.min(points, threshold(cap() + 1) - 0.01);
        if (blackblight) {
            setDirty();
            return;
        }
        long now = server.overworld().getGameTime();
        // A fresh phase holds for a while: points can pile up to just under the next threshold, no further.
        if (!forcing && now < holdUntil && phase < Phase.MAX) points = Math.min(points, threshold(phase + 1) - 0.01);
        int newPhase = phaseFor(points);
        if (newPhase != phase) {
            int old = phase;
            phase = newPhase;
            if (newPhase > old) holdUntil = now + com.bromax.pestilence.DangerConfig.PHASE_MIN_TICKS.get();
            Phase.announce(server, old, newPhase);
        }
        setDirty();
    }

    /** Called every server tick: daily growth, passive growth each minute, and Maturity. */
    public void tickDay(MinecraftServer server) {
        var overworld = server.overworld();
        boolean someone = !overworld.players().isEmpty();
        if (someone && server.getTickCount() % 1200 == 0 && !blackblight) {
            double perMinute = com.bromax.pestilence.DangerConfig.perPhase(com.bromax.pestilence.DangerConfig.PASSIVE_PER_MINUTE.get(), phase);
            if (perMinute > 0) add(server, perMinute * PestConfig.preset().growthScale());
        }
        if (someone && phase >= 1 && server.getTickCount() % 20 == 0 && com.bromax.pestilence.DangerConfig.MATURITY.get()) {
            matureTicks += 20;
            int step = 0;
            List<? extends Integer> steps = com.bromax.pestilence.DangerConfig.MATURITY_TICKS.get();
            for (int i = 0; i < steps.size() && i < 5; i++) if (matureTicks >= steps.get(i)) step = i + 1;
            if (step > maturity) {
                maturity = step;
                Phase.announceMaturity(server, step);
            }
            if (server.getTickCount() % 600 == 0) setDirty();
        }
        long day = overworld.getDayTime() / 24000L;
        if (lastDay < 0) {
            lastDay = day;
            setDirty();
        } else if (day > lastDay) {
            lastDay = day;
            add(server, PestConfig.dailyGrowth());
        }
    }

    /** A boss has fallen: the Pestilence drops `phases` phases (to the start of the lower one). */
    public void fall(MinecraftServer server, int phases) {
        set(server, threshold(Math.max(0, phase - phases)));
        if (phase == 0) rider = null;
    }

    /** The Pale Rider currently abroad, remembered for three days so it is not summoned twice while out of sight. */
    @org.jetbrains.annotations.Nullable
    public java.util.UUID rider(long gameTime) {
        if (rider != null && gameTime - riderSince > 72000) rider = null;
        return rider;
    }

    public void setRider(java.util.UUID id, long gameTime) {
        rider = id;
        riderSince = gameTime;
        setDirty();
    }

    public static double threshold(int phase) {
        if (phase <= 0) return 0;
        List<? extends Integer> list = PestConfig.PHASE_THRESHOLDS.get();
        return list.get(Math.min(phase, list.size()) - 1);
    }

    private static int phaseFor(double points) {
        int p = 0;
        for (int i = 1; i <= Phase.MAX; i++) {
            if (points >= threshold(i)) p = i;
        }
        return p;
    }
}
