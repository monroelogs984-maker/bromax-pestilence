package com.bromax.pestilence.entity.herald;

import com.bromax.pestilence.entity.MiasmaCloud;
import com.bromax.pestilence.entity.afflicted.AfflictedMob;
import com.bromax.pestilence.phase.Phase;
import com.bromax.pestilence.phase.PestilenceData;
import com.bromax.pestilence.world.Blight;
import com.bromax.pestilence.world.Tracker;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;

/** Swings a censer of foul smoke: leaves miasma behind it, and from the Outbreak on blights the ground it walks. */
public class CenserMonk extends HeraldMob {
    public CenserMonk(EntityType<? extends AfflictedMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return base(22, 0.24, 3);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (tickCount % 160 != 0 || !(level() instanceof ServerLevel level) || Tracker.inBrazier(level, blockPosition())) return;
        MiasmaCloud.spawn(level, getX(), getY(), getZ(), 2.5f, 140);
        if (PestilenceData.phase(level) >= Phase.OUTBREAK) Blight.spread(level, blockPosition(), 3, 2);
    }

    // ---- special moves (see ai/Move); each has an "action.<name>" wind-up animation ----

    @Override
    protected java.util.List<com.bromax.pestilence.entity.ai.Move> moves() {
        return java.util.List.of(
                com.bromax.pestilence.entity.ai.Move.of("sweep", 16, 200, 0, 3.6, net.minecraft.sounds.SoundEvents.CHAIN_STEP, (l, t) -> {
                    burst(l, position(), 3.2, 3f, 0.6);
                    ring(l, position(), 3.2, net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE);
                    com.bromax.pestilence.entity.MiasmaCloud.spawn(l, getX(), getY(), getZ(), 3f, 100);
                }));
    }
}
