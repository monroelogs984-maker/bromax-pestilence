package com.bromax.pestilence.entity.afflicted;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.projectile.LlamaSpit;
import net.minecraft.world.level.Level;

/**
 * Spits from range: it rears its head back for a moment (the warning), then spits a foul gob that
 * sours the stomach and may carry the sickness (see Dangers). Close in and it bites like the rest.
 * Savannas and windswept hills.
 */
public class AfflictedLlama extends AfflictedMob {
    public static final String SPIT_TAG = "bromaxpestilence_afflicted_spit";
    private int rearing;
    private int cooldown = 40;

    public AfflictedLlama(EntityType<? extends AfflictedMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return base(22, 0.24, 3);
    }

    public boolean isRearing() {
        return rearing > 0;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        LivingEntity target = getTarget();
        if (cooldown > 0) cooldown--;
        if (rearing > 0) {
            getNavigation().stop();
            if (target != null) getLookControl().setLookAt(target);
            if (--rearing == 0 && target != null && target.isAlive()) spit(target);
            return;
        }
        if (target != null && cooldown <= 0 && distanceToSqr(target) > 9 && distanceToSqr(target) < 256 && hasLineOfSight(target)) {
            rearing = 16;
            telegraph();
            playSound(SoundEvents.LLAMA_ANGRY, 1.2f, 0.6f);
        }
    }

    private void spit(LivingEntity target) {
        LlamaSpit spit = new LlamaSpit(EntityType.LLAMA_SPIT, level());
        spit.setOwner(this);
        spit.setPos(getX() - (getBbWidth() + 1f) * 0.5 * Math.sin(yBodyRot * Math.PI / 180), getEyeY() - 0.1, getZ() + (getBbWidth() + 1f) * 0.5 * Math.cos(yBodyRot * Math.PI / 180));
        spit.getPersistentData().putBoolean(SPIT_TAG, true);
        double dx = target.getX() - spit.getX(), dy = target.getY(0.33) - spit.getY(), dz = target.getZ() - spit.getZ();
        double flat = Math.sqrt(dx * dx + dz * dz) * 0.2;
        spit.shoot(dx, dy + flat, dz, 1.5f, 6f);
        level().addFreshEntity(spit);
        playSound(SoundEvents.LLAMA_SPIT, 1f, 0.7f);
        cooldown = 70;
    }

    @Override protected SoundEvent ambient() { return SoundEvents.LLAMA_AMBIENT; }
    @Override protected SoundEvent hurt() { return SoundEvents.LLAMA_HURT; }
    @Override protected SoundEvent death() { return SoundEvents.LLAMA_DEATH; }
    @Override protected SoundEvent step() { return SoundEvents.LLAMA_STEP; }

    @Override
    public boolean pauseChase() {
        return super.pauseChase() || isRearing();
    }
}
