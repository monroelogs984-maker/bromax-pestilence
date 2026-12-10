package com.bromax.pestilence.entity.scourge;

import com.bromax.pestilence.disease.Disease;
import com.bromax.pestilence.entity.MiasmaCloud;
import com.bromax.pestilence.entity.form.FormMob;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;

/**
 * The water Scourge: the rotten hull of a plague barge, rats riding its spine and mould trailing
 * from it, that swims like a pike. A Pestilent Form that ascends in water becomes one, and in a
 * Plague Zone at night one may rise under a swimmer or a boat. A churning wake of bubbles marks it
 * coming in to ram: boats are smashed. A ram that finds a swimmer drags them under for a moment
 * (sneak or hit it to break free). Each time it surfaces it breathes out miasma. Slow and weak on
 * land: get out of the water.
 */
public class SunkenHulk extends ScourgeMob {
    private static final int WAKE = 1, DRAG = 2;
    private int ramCooldown = 60;
    private int breath = 200;
    private Vec3 ramDir = Vec3.ZERO;
    private final Set<Integer> rammed = new HashSet<>();

    public SunkenHulk(EntityType<? extends FormMob> type, Level level) {
        super(type, level);
        this.moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.02f, 0.1f, true);
        this.lookControl = new SmoothSwimmingLookControl(this, 10);
        setPathfindingMalus(PathType.WATER, 0.0f);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return scourge(130, 1.0, 10, 6, 1).add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new AmphibiousPathNavigation(this, level);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(2, new Chase(this, 1.0));
        goalSelector.addGoal(5, new RandomSwimmingGoal(this, 0.6, 20));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, false, false, e -> e.isInWater() || e.getVehicle() instanceof VehicleEntity));
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public void travel(Vec3 input) {
        if (isControlledByLocalInstance() && isInWater()) {
            moveRelative(getSpeed(), input);   // like a dolphin: quick in water, a crawl on land
            move(net.minecraft.world.entity.MoverType.SELF, getDeltaMovement());
            setDeltaMovement(getDeltaMovement().scale(0.9));
        } else {
            super.travel(input);
        }
    }

    @Override
    protected Breaks bulk() {
        return Breaks.WOOD;
    }

    @Override
    protected String actionName(int id) {
        return id == WAKE ? "wake" : "drag";
    }

    @Override
    protected void scourgeTick(ServerLevel level, LivingEntity target) {
        if (ramCooldown > 0) ramCooldown--;
        if (isInWater() && --breath <= 0) surface(level);
        if (target == null || !isInWater() || ramCooldown > 0) return;
        double d2 = distanceToSqr(target);
        if (d2 > 4 * 4 && d2 < 18 * 18 && hasLineOfSight(target)) {
            startAction(WAKE, 40);
            ramDir = Vec3.ZERO;
            rammed.clear();
            level.playSound(null, blockPosition(), SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.HOSTILE, 3f, 0.5f);
        }
    }

    /** It breaks the surface and breathes out miasma. */
    private void surface(ServerLevel level) {
        breath = 200 + random.nextInt(120);
        BlockPos top = blockPosition();
        for (int i = 0; i < 12 && level.getFluidState(top.above()).isSource(); i++) top = top.above();
        MiasmaCloud.spawn(level, getX(), top.getY() + 1.2, getZ(), 2.6f, 140);
        level.sendParticles(ParticleTypes.BUBBLE_POP, getX(), top.getY() + 1, getZ(), 40, 1.5, 0.2, 1.5, 0.05);
        level.playSound(null, top, SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 0.8f, 0.4f);
    }

    @Override
    protected void actionTick(ServerLevel level, int id, int left) {
        LivingEntity target = getTarget();
        if (id == WAKE) {
            // the first second is the wake coming in; then it rams in a straight line
            for (int i = 0; i < 3; i++) {
                level.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, getX() + random.nextGaussian() * 0.8, getY() + 0.5, getZ() + random.nextGaussian() * 0.8, 2, 0.2, 0.3, 0.2, 0.05);
            }
            if (left > 20) {
                if (target != null) getLookControl().setLookAt(target, 30, 30);
                setDeltaMovement(getDeltaMovement().scale(0.6));
                return;
            }
            if (left == 20 && target != null) ramDir = target.position().add(0, target.getBbHeight() * 0.3, 0).subtract(position()).normalize();
            if (ramDir.lengthSqr() < 0.01) return;
            setDeltaMovement(ramDir.scale(0.75));
            hasImpulse = true;
            smash(level, getBoundingBox().move(ramDir.scale(1.0)), Breaks.WOOD, true);
            for (Entity e : level.getEntities(this, getBoundingBox().inflate(0.8))) {
                if (!rammed.add(e.getId())) continue;
                if (e instanceof VehicleEntity boat) {
                    boat.ejectPassengers();
                    boat.hurt(damageSources().mobAttack(this), 1000f);     // smashed (a chest boat spills its load)
                    level.playSound(null, boat.blockPosition(), SoundEvents.WOOD_BREAK, SoundSource.HOSTILE, 2f, 0.6f);
                } else if (e instanceof LivingEntity living && victims().test(living)) {
                    if (living.hurt(damageSources().mobAttack(this), dmg(14))) {
                        living.knockback(1.2, -ramDir.x, -ramDir.z);
                        com.bromax.pestilence.Dangers.attrition(this, living);
                    }
                    if (living == target && living.isInWater() && !living.isPassenger() && living.getBbHeight() <= 2.2f) {
                        living.startRiding(this, true);
                        startAction(DRAG, 40);
                        level.playSound(null, blockPosition(), SoundEvents.DROWNED_SHOOT, SoundSource.HOSTILE, 2f, 0.4f);
                        return;
                    }
                }
            }
            if (left == 1) ramCooldown = 100;
        } else {
            // drags its catch down for two seconds
            setDeltaMovement(getDeltaMovement().x * 0.5, -0.12, getDeltaMovement().z * 0.5);
            if (getPassengers().isEmpty() || left == 1) {
                ejectPassengers();
                endAction();
                ramCooldown = 120;
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && !level().isClientSide && action() == DRAG && amount >= 3) {
            ejectPassengers();
            endAction();
            ramCooldown = 120;
        }
        return hurt;
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction move) {
        Vec3 front = Vec3.directionFromRotation(0, getYRot()).scale(1.4);
        move.accept(passenger, getX() + front.x, getY() + 0.2, getZ() + front.z);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return getPassengers().isEmpty() && passenger instanceof LivingEntity;
    }

    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    @Override protected Disease disease() { return Disease.BUBONIC; }
    @Override protected SoundEvent ambient() { return SoundEvents.ELDER_GUARDIAN_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.ELDER_GUARDIAN_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.ELDER_GUARDIAN_DEATH; }
}
