package com.bromax.pestilence.entity.herald;

import com.bromax.pestilence.entity.afflicted.AfflictedMob;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;

/** Lashes at you with a long whip (it pulls you in), and chants over its kin: Strength and Speed to every Herald and Afflicted within 8 blocks. Kill it first. */
public class Flagellant extends HeraldMob {
    public Flagellant(EntityType<? extends AfflictedMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return base(18, 0.3, 3);
    }

    // ---- special moves (see ai/Move); each has an "action.<name>" wind-up animation ----

    @Override
    protected java.util.List<com.bromax.pestilence.entity.ai.Move> moves() {
        return java.util.List.of(
                com.bromax.pestilence.entity.ai.Move.of("lash", 12, 80, 2.2, 4.8, net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_SWEEP, (l, t) -> {
                    if (distanceTo(t) < 5.5 && t.hurt(damageSources().mobAttack(this), 4f)) {
                        var pull = position().subtract(t.position()).multiply(1, 0, 1).normalize().scale(0.6);
                        t.push(pull.x, 0.1, pull.z);
                        t.hurtMarked = true;
                    }
                }),
                com.bromax.pestilence.entity.ai.Move.of("chant", 20, 220, 0, 16, net.minecraft.sounds.SoundEvents.EVOKER_PREPARE_WOLOLO, (l, t) -> {
                    for (AfflictedMob kin : l.getEntitiesOfClass(AfflictedMob.class, getBoundingBox().inflate(8))) {
                        kin.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_BOOST, 140, 0));
                        kin.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, 140, 0));
                        l.sendParticles(net.minecraft.core.particles.ParticleTypes.ASH, kin.getX(), kin.getEyeY() + 0.4, kin.getZ(), 6, 0.2, 0.2, 0.2, 0.01);
                    }
                    l.sendParticles(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE, getX(), getY() + 0.2, getZ(), 20, 0.6, 0.1, 0.6, 0.02);
                }).when(t -> level().getEntitiesOfClass(AfflictedMob.class, getBoundingBox().inflate(8)).size() > 1));
    }
}
