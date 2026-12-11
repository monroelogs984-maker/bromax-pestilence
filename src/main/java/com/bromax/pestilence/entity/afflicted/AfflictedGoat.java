package com.bromax.pestilence.entity.afflicted;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Rams. When its prey is four to twelve blocks off and in sight it stops, lowers its head and
 * scrapes for a second (the bleat and the dust are the warning), then charges in a straight line.
 * Step aside and it runs on past; stand in its way and you are thrown. Mountains.
 */
public class AfflictedGoat extends AfflictedMob {
    private int windup;
    private int charging;
    private int cooldown = 60;
    private Vec3 heading = Vec3.ZERO;

    public AfflictedGoat(EntityType<? extends AfflictedMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return base(16, 0.28, 4).add(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE, 0.4);
    }

    public boolean isLowered() {
        return windup > 0 || charging > 0;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!(level() instanceof ServerLevel level)) return;
        LivingEntity target = getTarget();
        if (cooldown > 0) cooldown--;
        if (windup > 0) {
            getNavigation().stop();
            if (target != null) getLookControl().setLookAt(target);
            if (windup % 5 == 0) level.sendParticles(ParticleTypes.POOF, getX(), getY() + 0.1, getZ(), 2, 0.3, 0, 0.3, 0.01);
            if (--windup == 0 && target != null) {
                heading = target.position().subtract(position()).multiply(1, 0, 1).normalize();
                charging = 30;
                playSound(SoundEvents.GOAT_RAM_IMPACT, 1f, 0.6f);
            }
            return;
        }
        if (charging > 0) {
            charging--;
            setDeltaMovement(heading.x * 0.7, getDeltaMovement().y, heading.z * 0.7);
            for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.3), e -> e != this && !(e instanceof AfflictedMob))) {
                hit.hurt(damageSources().mobAttack(this), 7f);
                hit.knockback(2.2, -heading.x, -heading.z);
                com.bromax.pestilence.Dangers.attrition(this, hit);
                charging = 0;
            }
            if (horizontalCollision) charging = 0;
            if (charging == 0) cooldown = 120;
            return;
        }
        if (target != null && cooldown <= 0 && onGround()) {
            double d = distanceToSqr(target);
            if (d > 16 && d < 144 && hasLineOfSight(target)) {
                windup = 20;
                telegraph();
                playSound(SoundEvents.GOAT_SCREAMING_PREPARE_RAM, 1.5f, 0.7f);
            }
        }
    }

    @Override protected SoundEvent ambient() { return SoundEvents.GOAT_SCREAMING_AMBIENT; }
    @Override protected SoundEvent hurt() { return SoundEvents.GOAT_SCREAMING_HURT; }
    @Override protected SoundEvent death() { return SoundEvents.GOAT_SCREAMING_DEATH; }
    @Override protected SoundEvent step() { return SoundEvents.GOAT_STEP; }

    @Override
    public boolean pauseChase() {
        return super.pauseChase() || isLowered();
    }
}
