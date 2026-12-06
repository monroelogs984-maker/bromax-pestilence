package com.bromax.pestilence.entity.vermin;

import com.bromax.pestilence.entity.PhaseGated;
import com.bromax.pestilence.phase.Phase;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * A great carrion bird of the late plague. It circles high over its prey and, now and then (more
 * often once you are hurt), it shrieks, hangs a moment, and stoops on you in a straight dive. Side-
 * step the dive or meet it with a blade; it climbs back up after every pass.
 */
public class CarrionKite extends Monster implements GeoEntity, PhaseGated {
    private static final RawAnimation FLY = RawAnimation.begin().thenLoop("move.fly");
    private static final RawAnimation SHRIEK = RawAnimation.begin().thenPlay("misc.special");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private enum Mode { CIRCLE, WINDUP, DIVE, CLIMB }
    private Mode mode = Mode.CIRCLE;
    private int timer = 100;
    private float circleAngle;
    private Vec3 diveAt = Vec3.ZERO;

    public CarrionKite(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 20, true);
        this.xpReward = 6;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 14).add(Attributes.ATTACK_DAMAGE, 4)
                .add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FLYING_SPEED, 0.9).add(Attributes.FOLLOW_RANGE, 32);
    }

    @Override
    public int minPhase() {
        return Phase.HERALDS;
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
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()) {
            mode = Mode.CIRCLE;
            return;
        }
        timer--;
        switch (mode) {
            case CIRCLE -> {
                circleAngle += 0.05f;
                Vec3 at = target.position().add(Mth.cos(circleAngle) * 9, 11, Mth.sin(circleAngle) * 9);
                moveControl.setWantedPosition(at.x, at.y, at.z, 1.0);
                if (timer <= 0 && hasLineOfSight(target)) {
                    mode = Mode.WINDUP;
                    timer = 20;
                    triggerAnim("shriek", "shriek");
                    playSound(SoundEvents.PHANTOM_SWOOP, 2f, 0.6f);
                }
            }
            case WINDUP -> {
                setDeltaMovement(getDeltaMovement().scale(0.5));
                getLookControl().setLookAt(target);
                if (timer <= 0) {
                    mode = Mode.DIVE;
                    timer = 50;
                    diveAt = target.position().add(0, target.getBbHeight() * 0.5, 0);
                }
            }
            case DIVE -> {
                moveControl.setWantedPosition(diveAt.x, diveAt.y, diveAt.z, 2.2);
                if (getBoundingBox().inflate(0.4).intersects(target.getBoundingBox())) {
                    doHurtTarget(target);
                    climb();
                } else if (timer <= 0 || position().distanceToSqr(diveAt) < 1) {
                    climb();
                }
            }
            case CLIMB -> {
                moveControl.setWantedPosition(getX(), target.getY() + 12, getZ(), 1.2);
                if (timer <= 0) {
                    mode = Mode.CIRCLE;
                    boolean hurt = target.getHealth() < target.getMaxHealth() * 0.5f;
                    timer = hurt ? 80 + random.nextInt(40) : 140 + random.nextInt(60);
                }
            }
        }
    }

    private void climb() {
        mode = Mode.CLIMB;
        timer = 40;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && mode == Mode.DIVE) climb();   // a blow in the dive breaks it off
        return hurt;
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {}

    @Override
    public float getVoicePitch() {
        return 0.4f;
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.PARROT_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.PARROT_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.PARROT_DEATH; }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "fly", 0, state -> state.setAndContinue(FLY)));
        controllers.add(new AnimationController<>(this, "shriek", 0, state -> PlayState.STOP).triggerableAnim("shriek", SHRIEK));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
