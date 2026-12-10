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
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Scourge of the Choking Shade line: a ragged figure five blocks tall on stilt legs, arms hanging to
 * the ground. Long strides, steps over two-high walls, tears through leaves and glass. Its sweep
 * reaches five and a half blocks: it lifts both arms high for most of a second first. Back off or
 * get under something: it cannot follow you beneath a roof it can't break.
 */
public class Stiltshade extends ScourgeMob {
    private static final int SWEEP = 1;
    private int cooldown = 40;

    public Stiltshade(EntityType<? extends FormMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return scourge(220, 0.32, 12, 6, 2).add(Attributes.STEP_HEIGHT, 2.1).add(Attributes.FOLLOW_RANGE, 48);
    }

    @Override
    protected Breaks bulk() {
        return Breaks.LIGHT;
    }

    @Override
    protected String actionName(int id) {
        return "sweep";
    }

    @Override
    protected void scourgeTick(ServerLevel level, LivingEntity target) {
        if (cooldown > 0) cooldown--;
        if (target == null || cooldown > 0) return;
        Vec3 to = target.position().subtract(position());
        if (to.horizontalDistanceSqr() < 5.5 * 5.5 && Math.abs(to.y) < 4.5 && hasLineOfSight(target)) {
            getLookControl().setLookAt(target, 30, 30);
            startAction(SWEEP, 16);
            level.playSound(null, blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 1.6f, 1.5f);
        }
    }

    @Override
    protected void actionTick(ServerLevel level, int id, int left) {
        LivingEntity target = getTarget();
        if (left > 5 && target != null) {
            // it tracks you during the wind-up, but slowly: step around it, not just back
            float want = (float) Math.toDegrees(Math.atan2(target.getZ() - getZ(), target.getX() - getX())) - 90f;
            setYRot(net.minecraft.util.Mth.approachDegrees(getYRot(), want, 6f));
            yBodyRot = yHeadRot = getYRot();
        }
        if (left == 5) {
            Vec3 facing = Vec3.directionFromRotation(0, getYRot());
            strike(level, position(), 5.5, 150, dmg(20), 1.6, 0.35, false);
            for (int i = 0; i < 5; i++) {
                Vec3 p = position().add(facing.scale(1 + i)).add(0, 1, 0);
                level.sendParticles(ParticleTypes.SWEEP_ATTACK, p.x, p.y, p.z, 1, 0.4, 0.2, 0.4, 0);
            }
            smash(level, new AABB(position().add(facing.scale(3)), position().add(facing.scale(3))).inflate(2.5, 0, 2.5).setMaxY(getY() + 4), Breaks.LIGHT, true);
            level.playSound(null, blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 2f, 0.4f);
            cooldown = 30;
        }
    }

    @Override protected Disease disease() { return Disease.PNEUMONIC; }
    @Override protected SoundEvent ambient() { return SoundEvents.ELDER_GUARDIAN_AMBIENT_LAND; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.VEX_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.ELDER_GUARDIAN_DEATH_LAND; }
}
