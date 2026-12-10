package com.bromax.pestilence.entity;

import com.bromax.pestilence.DangerConfig;
import com.bromax.pestilence.ModRegistry;
import com.bromax.pestilence.Plague;
import com.bromax.pestilence.phase.Phase;
import com.bromax.pestilence.world.Carts;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.constant.DefaultAnimations;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * The dead-cart: a driverless cart of shrouded dead, drawn by a sick horse, its handbell ringing.
 * It makes for a spot near the players and, if it gets there, tips out its load and a nest opens
 * where it stood. Slow, loud, never fights, stops now and then to ring: find it and break it before
 * it arrives. Mourners walk beside it and do the fighting.
 */
public class PlagueCart extends Monster implements GeoEntity, PhaseGated {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private BlockPos destination;
    private int pause;
    private int stuck;
    private double lastDist = Double.MAX_VALUE;
    private int sinceProgress;
    private int legStart;

    public PlagueCart(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 10;
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.MOVEMENT_SPEED, 0.13)
                .add(Attributes.ARMOR, 2).add(Attributes.KNOCKBACK_RESISTANCE, 0.8).add(Attributes.FOLLOW_RANGE, 48)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
    }

    public void setDestination(BlockPos pos) {
        destination = pos.immutable();
    }

    @Override
    public int minPhase() {
        return DangerConfig.CART_PHASE.get();
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!(level() instanceof ServerLevel level)) return;
        if (tickCount % 50 == 0) {
            level.playSound(null, blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 3f, 1.9f);
            level.sendParticles(ModRegistry.FLY.get(), getX(), getY() + 1.4, getZ(), 6, 0.8, 0.3, 0.8, 0);
        }
        if (destination == null) return;
        double dist = Math.sqrt(blockPosition().distSqr(destination));
        if (dist < 4) {
            Carts.arrive(level, this, destination);
            return;
        }
        if (pause > 0) {
            // a halt on the road: it waits and rings
            pause--;
            getNavigation().stop();
            return;
        }
        // stops for ten seconds every twenty blocks or so: time for someone to reach it
        if (walkDist - legStart > 20) {
            legStart = (int) walkDist;
            pause = 200;
            return;
        }
        if (tickCount % 40 == 0 || getNavigation().isDone()) {
            Vec3 to = Vec3.atBottomCenterOf(destination).subtract(position());
            Vec3 step = to.length() > 24 ? to.normalize().scale(24) : to;
            getNavigation().moveTo(getX() + step.x, getY() + step.y, getZ() + step.z, 1.0);
        }
        // a cart this wide often gets no path at all: then it simply drives at the next stretch of road
        var path = getNavigation().getPath();
        if (path == null || path.getNodeCount() <= 1 || getNavigation().isDone()) {
            Vec3 to = Vec3.atBottomCenterOf(destination).subtract(position());
            Vec3 step = to.length() > 8 ? to.normalize().scale(8) : to;
            getMoveControl().setWantedPosition(getX() + step.x, getY() + step.y, getZ() + step.z, 1.0);
            if (horizontalCollision && onGround()) getJumpControl().jump();
        }
        if (dist < lastDist - 0.5) {
            lastDist = dist;
            sinceProgress = 0;
        } else if (++sinceProgress > 1200) {
            // couldn't get any closer for a minute: it stops here
            Carts.arrive(level, this, blockPosition());
        }
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (level() instanceof ServerLevel level) {
            spawnAtLocation(new ItemStack(com.bromax.pestilence.DangerRegistry.ROTTEN_PLANKS_ITEM.get(), 3));
            spawnAtLocation(new ItemStack(com.bromax.pestilence.DangerRegistry.TAINTED_RATIONS.get(), 2));
            if (source.getEntity() instanceof Player) {
                Plague.addPoints(this, DangerConfig.POINTS_CART_BROKEN.get());
                Carts.broken(level, this);
            }
        }
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (destination != null) tag.put("Destination", NbtUtils.writeBlockPos(destination));
        tag.putInt("Pause", pause);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        NbtUtils.readBlockPos(tag, "Destination").ifPresent(p -> destination = p);
        pause = tag.getInt("Pause");
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.HORSE_BREATHE; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.WOOD_HIT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.WOOD_BREAK; }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(DefaultAnimations.genericWalkIdleController(this));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
