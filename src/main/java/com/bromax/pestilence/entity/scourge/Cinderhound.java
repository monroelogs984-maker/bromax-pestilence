package com.bromax.pestilence.entity.scourge;

import com.bromax.pestilence.disease.Disease;
import com.bromax.pestilence.entity.form.FormMob;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Scourge of the Blackened line: a horse-sized hound of soot with embers in the cracks. The fastest
 * of them all; it climbs walls and claws through wood and glass. It crouches, flaring its embers
 * with a crackle, before it pounces (up to sixteen blocks): the landing hits everything around it
 * and sets it alight. Fire is the one thing it fears: set it burning and it breaks off for a moment.
 */
public class Cinderhound extends ScourgeMob {
    private static final int CROUCH = 1;
    private int leapCooldown = 40;
    private int fleeCooldown;
    private int fleeing;
    private boolean pouncing;

    public Cinderhound(EntityType<? extends FormMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return scourge(180, 0.36, 14, 8, 2).add(Attributes.STEP_HEIGHT, 1.5).add(Attributes.FOLLOW_RANGE, 48);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WallClimberNavigation(this, level);
    }

    @Override
    public boolean onClimbable() {
        return horizontalCollision && getTarget() != null;
    }

    @Override
    protected double chaseSpeed() {
        return 1.3;
    }

    @Override
    protected boolean wantsMelee() {
        return fleeing <= 0;
    }

    @Override
    protected Breaks bulk() {
        return Breaks.WOOD;
    }

    @Override
    protected String actionName(int id) {
        return "crouch";
    }

    @Override
    protected void scourgeTick(ServerLevel level, LivingEntity target) {
        if (leapCooldown > 0) leapCooldown--;
        if (fleeCooldown > 0) fleeCooldown--;
        if (pouncing) {
            if (onGround() && tickCount % 1 == 0 && getDeltaMovement().y <= 0) land(level);
            return;
        }
        if (fleeing > 0) {
            fleeing--;
            return;
        }
        if (isOnFire() && fleeCooldown <= 0 && target != null) {
            fleeing = 40;
            fleeCooldown = 240;
            Vec3 away = DefaultRandomPos.getPosAway(this, 12, 5, target.position());
            if (away != null) getNavigation().moveTo(away.x, away.y, away.z, 1.4);
            level.playSound(null, blockPosition(), SoundEvents.WOLF_WHINE, SoundSource.HOSTILE, 2f, 0.4f);
            return;
        }
        if (target == null || leapCooldown > 0 || !onGround()) return;
        double d2 = distanceToSqr(target);
        if (d2 > 5 * 5 && d2 < 16 * 16 && Math.abs(target.getY() - getY()) < 6 && hasLineOfSight(target)) {
            startAction(CROUCH, 14);
            level.playSound(null, blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.2f, 0.5f);
            level.playSound(null, blockPosition(), SoundEvents.WOLF_GROWL, SoundSource.HOSTILE, 2f, 0.4f);
        }
    }

    @Override
    protected void actionTick(ServerLevel level, int id, int left) {
        LivingEntity target = getTarget();
        if (target != null) getLookControl().setLookAt(target, 60, 60);
        level.sendParticles(ParticleTypes.FLAME, getX(), getY() + 0.8, getZ(), 3, getBbWidth() * 0.4, 0.4, getBbWidth() * 0.4, 0.01);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 0.5, getZ(), 2, getBbWidth() * 0.4, 0.2, getBbWidth() * 0.4, 0.01);
        if (left == 1 && target != null) leap(target);
    }

    /** A ballistic leap aimed where the target is now: move and it lands short or long. */
    private void leap(LivingEntity target) {
        Vec3 to = target.position().subtract(position());
        double flat = Math.sqrt(to.x * to.x + to.z * to.z);
        double ticks = Math.max(8, flat / 0.9);
        double g = 0.08;
        double vy = Math.min(1.4, to.y / ticks + 0.5 * g * ticks);
        setDeltaMovement(to.x / ticks, vy, to.z / ticks);
        hasImpulse = true;
        pouncing = true;
        leapCooldown = 70;
        playSound(SoundEvents.RAVAGER_ROAR, 1.5f, 1.6f);
    }

    private void land(ServerLevel level) {
        pouncing = false;
        int hits = strike(level, position(), 2.6, 360, dmg(20), 0.9, 0.3, true);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(2.6), victims())) e.igniteForSeconds(3);
        level.sendParticles(ParticleTypes.FLAME, getX(), getY() + 0.2, getZ(), 40, 1.6, 0.2, 1.6, 0.05);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 0.3, getZ(), 30, 1.6, 0.3, 1.6, 0.02);
        level.playSound(null, blockPosition(), hits > 0 ? SoundEvents.PLAYER_ATTACK_CRIT : SoundEvents.GENERIC_SMALL_FALL, SoundSource.HOSTILE, 2f, 0.5f);
    }

    @Override
    protected void onHit(LivingEntity target) {
        target.igniteForSeconds(2);
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override protected Disease disease() { return Disease.SEPTICEMIC; }
    @Override protected SoundEvent ambient() { return SoundEvents.WOLF_GROWL; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.WOLF_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.WOLF_DEATH; }
}
