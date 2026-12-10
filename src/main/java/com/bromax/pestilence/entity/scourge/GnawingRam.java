package com.bromax.pestilence.entity.scourge;

import com.bromax.pestilence.disease.Disease;
import com.bromax.pestilence.entity.form.FormMob;
import net.minecraft.core.particles.BlockParticleOption;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;

/**
 * Scourge of the Gnawing Mass line: a low, wide heap of rats packed hard as a battering ram. It
 * scrapes the ground for a second, locks its line, and charges up to thirty blocks, straight through
 * walls. Whatever it hits is thrown. Step aside: if it runs into something it can't break it is
 * left stunned for three seconds and takes half again as much damage.
 */
public class GnawingRam extends ScourgeMob {
    private static final int SCRAPE = 1, CHARGE = 2, STUNNED = 3;
    private int chargeCooldown = 60;
    private Vec3 dir = Vec3.ZERO;
    private final Set<Integer> hit = new HashSet<>();

    public GnawingRam(EntityType<? extends FormMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return scourge(260, 0.27, 18, 14, 4).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.ATTACK_KNOCKBACK, 2.0);
    }

    @Override
    protected Breaks bulk() {
        return Breaks.HEAVY;
    }

    @Override
    protected String actionName(int id) {
        return switch (id) {
            case SCRAPE -> "scrape";
            case CHARGE -> "charge";
            default -> "stunned";
        };
    }

    @Override
    protected void scourgeTick(ServerLevel level, LivingEntity target) {
        if (chargeCooldown > 0) chargeCooldown--;
        if (target == null || chargeCooldown > 0 || !onGround()) return;
        double d2 = distanceToSqr(target);
        if (d2 > 5 * 5 && d2 < 26 * 26 && Math.abs(target.getY() - getY()) < 4 && hasLineOfSight(target)) {
            startAction(SCRAPE, 22);
            level.playSound(null, blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 3f, 0.7f);
        }
    }

    @Override
    protected void actionTick(ServerLevel level, int id, int left) {
        LivingEntity target = getTarget();
        switch (id) {
            case SCRAPE -> {
                if (target != null) {
                    float want = (float) Math.toDegrees(Math.atan2(target.getZ() - getZ(), target.getX() - getX())) - 90f;
                    setYRot(net.minecraft.util.Mth.approachDegrees(getYRot(), want, 12f));
                    yBodyRot = yHeadRot = getYRot();
                }
                var under = getBlockStateOn();
                if (!under.isAir() && left % 2 == 0) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, under), getX(), getY() + 0.1, getZ(), 10, 0.8, 0.1, 0.8, 0.15);
                if (left % 6 == 0) level.playSound(null, blockPosition(), SoundEvents.RAVAGER_STEP, SoundSource.HOSTILE, 2f, 0.5f);
                if (left == 1) {
                    dir = Vec3.directionFromRotation(0, getYRot());
                    hit.clear();
                    startAction(CHARGE, 40);
                }
            }
            case CHARGE -> {
                if (!rush(level, dir, 0.85, dmg(28), 3.0, hit)) {
                    startAction(STUNNED, 60);
                    level.playSound(null, blockPosition(), SoundEvents.RAVAGER_STUNNED, SoundSource.HOSTILE, 3f, 0.6f);
                    return;
                }
                if (left == 1) {
                    chargeCooldown = 70;
                    setDeltaMovement(getDeltaMovement().multiply(0.3, 1, 0.3));
                }
            }
            default -> {
                setDeltaMovement(getDeltaMovement().multiply(0, 1, 0));
                if (left % 5 == 0) level.sendParticles(ParticleTypes.CRIT, getX(), getY() + getBbHeight() + 0.3, getZ(), 6, 0.6, 0.1, 0.6, 0.05);
                if (left == 1) chargeCooldown = 60;
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (action() == STUNNED) amount *= 1.5f;
        return super.hurt(source, amount);
    }

    @Override protected Disease disease() { return Disease.BUBONIC; }
    @Override protected SoundEvent ambient() { return SoundEvents.RAVAGER_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.RAVAGER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.RAVAGER_DEATH; }
}
