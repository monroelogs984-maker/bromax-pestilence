package com.bromax.pestilence.entity.scourge;

import com.bromax.pestilence.disease.Disease;
import com.bromax.pestilence.entity.MiasmaCloud;
import com.bromax.pestilence.entity.form.FormMob;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Scourge of the Choking Shade line: a vast tattered kite of rags and crows. It circles high, drops
 * miasma on you, and now and then shrieks, hangs a full second, and dives. A dive that lands hits
 * hard and snatches you up: it climbs with you for under two seconds (about eight blocks) and lets
 * go. Sneak to struggle free early, or land a solid blow on it and it drops you at once.
 */
public class CarrionShroud extends ScourgeMob {
    private static final int SHRIEK = 1, CARRY = 2;
    private enum Mode { CIRCLE, DIVE, CLIMB }
    private Mode mode = Mode.CIRCLE;
    private int timer = 120;
    private int miasma = 80;
    private float circleAngle;
    private Vec3 diveAt = Vec3.ZERO;

    public CarrionShroud(EntityType<? extends FormMob> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 20, true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return scourge(160, 0.3, 16, 4, 0).add(Attributes.FLYING_SPEED, 1.0).add(Attributes.FOLLOW_RANGE, 56);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
        nav.setCanFloat(true);
        return nav;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(6, new WaterAvoidingRandomFlyingGoal(this, 0.8));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override
    protected boolean wantsMelee() {
        return false;
    }

    @Override
    protected Breaks bulk() {
        return Breaks.LIGHT;
    }

    @Override
    protected String actionName(int id) {
        return id == SHRIEK ? "shriek" : "carry";
    }

    @Override
    protected void scourgeTick(ServerLevel level, LivingEntity target) {
        if (target == null) {
            mode = Mode.CIRCLE;
            return;
        }
        timer--;
        switch (mode) {
            case CIRCLE -> {
                circleAngle += 0.04f;
                Vec3 at = target.position().add(Mth.cos(circleAngle) * 11, 13, Mth.sin(circleAngle) * 11);
                moveControl.setWantedPosition(at.x, at.y, at.z, 1.0);
                if (--miasma <= 0) {
                    miasma = 100;
                    MiasmaCloud.spawn(level, target.getX(), target.getY() + 0.5, target.getZ(), 2.2f, 120);
                    level.playSound(null, target.blockPosition(), SoundEvents.PHANTOM_FLAP, SoundSource.HOSTILE, 2f, 0.4f);
                }
                if (timer <= 0 && hasLineOfSight(target)) {
                    startAction(SHRIEK, 22);
                    level.playSound(null, blockPosition(), SoundEvents.PHANTOM_SWOOP, SoundSource.HOSTILE, 3f, 0.4f);
                    level.playSound(null, blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 1.5f, 1.8f);
                }
            }
            case DIVE -> {
                moveControl.setWantedPosition(diveAt.x, diveAt.y, diveAt.z, 2.6);
                if (getBoundingBox().inflate(0.6).intersects(target.getBoundingBox())) {
                    if (strike(level, target.position(), 1.5, 360, dmg(16), 0.2, 0, true) > 0 && canSnatch(target)) {
                        target.startRiding(this, true);
                        startAction(CARRY, 34);
                        level.playSound(null, blockPosition(), SoundEvents.PHANTOM_BITE, SoundSource.HOSTILE, 2f, 0.5f);
                        return;
                    }
                    climb();
                } else if (timer <= 0 || position().distanceToSqr(diveAt) < 1.5) {
                    climb();
                }
            }
            case CLIMB -> {
                moveControl.setWantedPosition(getX(), target.getY() + 13, getZ(), 1.2);
                if (timer <= 0) {
                    mode = Mode.CIRCLE;
                    boolean hurt = target.getHealth() < target.getMaxHealth() * 0.5f;
                    timer = hurt ? 70 + random.nextInt(40) : 120 + random.nextInt(60);
                }
            }
        }
    }

    private boolean canSnatch(LivingEntity target) {
        return target.isAlive() && !target.isPassenger() && target.getBbHeight() <= 2.2f && target.getBbWidth() <= 1.2f;
    }

    @Override
    protected void actionTick(ServerLevel level, int id, int left) {
        if (id == SHRIEK) {
            setDeltaMovement(getDeltaMovement().scale(0.4));
            LivingEntity target = getTarget();
            if (target != null) getLookControl().setLookAt(target);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 0.6, getZ(), 3, 1.2, 0.3, 1.2, 0.01);
            if (left == 1 && target != null) {
                mode = Mode.DIVE;
                timer = 50;
                diveAt = target.position().add(0, target.getBbHeight() * 0.5, 0);
            }
        } else {
            // up it goes, drifting a little
            setDeltaMovement(getDeltaMovement().x * 0.6, 0.28, getDeltaMovement().z * 0.6);
            if (getPassengers().isEmpty()) {
                endAction();
                climb();
            } else if (left == 1) {
                release();
            }
        }
    }

    private void release() {
        ejectPassengers();
        endAction();
        climb();
    }

    private void climb() {
        mode = Mode.CLIMB;
        timer = 40;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && !level().isClientSide) {
            if (action() == CARRY && amount >= 3) release();      // a solid blow and it lets go
            else if (mode == Mode.DIVE) climb();
        }
        return hurt;
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction move) {
        move.accept(passenger, getX(), getY() - passenger.getBbHeight() + 0.2, getZ());
    }

    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return getPassengers().isEmpty() && passenger instanceof LivingEntity;
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {}

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("DiveTimer", timer);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        timer = tag.getInt("DiveTimer");
    }

    @Override protected Disease disease() { return Disease.PNEUMONIC; }
    @Override protected SoundEvent ambient() { return SoundEvents.PHANTOM_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.PHANTOM_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.PHANTOM_DEATH; }
}
