package com.bromax.pestilence.entity.herald;

import com.bromax.pestilence.entity.afflicted.AfflictedMob;
import com.bromax.pestilence.world.SpawnBudget;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * Carries the plague's black standard. While it stands, every plague creature within twelve blocks
 * fights harder (Resistance and Speed), shown by ash streaming off the banner. When it first sees
 * you it sounds a horn. Kill it first and the rest falter.
 */
public class HeraldCaptain extends HeraldMob {
    public static final int RADIUS = 12;
    private boolean sounded;

    public HeraldCaptain(EntityType<? extends AfflictedMob> type, Level level) {
        super(type, level);
        this.xpReward = 15;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return base(32, 0.27, 5).add(Attributes.ARMOR, 6);
    }

    @Override
    public int minPhase() {
        return com.bromax.pestilence.phase.Phase.BLACK_DEATH;
    }

    @Override
    public void setTarget(LivingEntity target) {
        super.setTarget(target);
        if (target != null && !sounded && level() instanceof ServerLevel level) {
            sounded = true;
            level.playSound(null, blockPosition(), SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 2f, 0.7f);
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (tickCount % 40 != 0 || !(level() instanceof ServerLevel level)) return;
        for (Mob kin : level.getEntitiesOfClass(Mob.class, new AABB(blockPosition()).inflate(RADIUS), m -> m != this && SpawnBudget.isPlagueMob(m))) {
            kin.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 0, true, true));
            kin.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 0, true, true));
        }
        level.sendParticles(ParticleTypes.ASH, getX(), getY() + 3.2, getZ(), 12, 0.4, 0.4, 0.4, 0.01);
    }

    // ---- special moves (see ai/Move); each has an "action.<name>" wind-up animation ----

    @Override
    protected java.util.List<com.bromax.pestilence.entity.ai.Move> moves() {
        return java.util.List.of(
                com.bromax.pestilence.entity.ai.Move.of("rally", 20, 300, 0, 16, net.minecraft.sounds.SoundEvents.EVOKER_PREPARE_ATTACK, (l, t) -> {
                    for (var kin : l.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, getBoundingBox().inflate(RADIUS), m -> m != this && com.bromax.pestilence.world.SpawnBudget.isPlagueMob(m))) {
                        kin.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_BOOST, 120, 0));
                        kin.setTarget(t);
                    }
                    playSound(net.minecraft.sounds.SoundEvents.RAID_HORN.value(), 2f, 0.9f);
                    ring(l, position(), RADIUS, net.minecraft.core.particles.ParticleTypes.ASH);
                }));
    }
}
