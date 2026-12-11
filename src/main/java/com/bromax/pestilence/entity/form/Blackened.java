package com.bromax.pestilence.entity.form;

import com.bromax.pestilence.PestConfig;
import com.bromax.pestilence.disease.Disease;
import com.bromax.pestilence.world.Blight;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;

/**
 * Septicemic Form: a lean, soot-dark shape, quick on its feet. Its blows sap strength (and, once
 * Pestilent, slow), and the ground it crosses blights behind it (the same reversible Blight as nests).
 */
public class Blackened extends FormMob {
    public Blackened(EntityType<? extends FormMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return base(30, 0.32, 5, 1);
    }

    @Override
    protected Disease disease() {
        return Disease.SEPTICEMIC;
    }

    @Override
    protected void onHit(LivingEntity target) {
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100 + 40 * tier(), tier() >= GREATER ? 1 : 0));
        if (tier() >= PESTILENT) target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0));
    }

    private int dodgeCooldown;

    @Override
    protected void formTick(ServerLevel level) {
        // quick on its feet: when its prey swings at it up close, it sometimes hops aside (a puff of soot shows it)
        if (dodgeCooldown > 0) dodgeCooldown--;
        if (dodgeCooldown <= 0 && onGround() && getTarget() instanceof net.minecraft.world.entity.player.Player p && p.swinging && distanceTo(p) < 4
                && random.nextFloat() < 0.25f + 0.1f * tier()) {
            dodgeCooldown = 80;
            var away = position().subtract(p.position()).multiply(1, 0, 1).normalize();
            double side = random.nextBoolean() ? 1 : -1;
            setDeltaMovement(-away.z * side * 0.7 + away.x * 0.2, 0.32, away.x * side * 0.7 + away.z * 0.2);
            hasImpulse = true;
            level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 0.5, getZ(), 8, 0.3, 0.3, 0.3, 0.02);
            playSound(SoundEvents.HUSK_STEP, 1f, 1.6f);
        }
        if (PestConfig.BLIGHT_ENABLED.get() && tickCount % 20 == 0 && walkDist != walkDistO) {
            Blight.spread(level, blockPosition(), 1, tier());
        }
    }

    @Override protected SoundEvent ambient() { return SoundEvents.HUSK_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.HUSK_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.HUSK_DEATH; }
}
