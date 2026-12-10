package com.bromax.pestilence.entity.scourge;

import com.bromax.pestilence.ModRegistry;
import com.bromax.pestilence.disease.Disease;
import com.bromax.pestilence.entity.form.FormMob;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Scourge of the Gnawing Mass line: an enormous heap of rats that digs. It sinks into the ground
 * (you'll see it go) and tunnels toward you; a trail of churned earth on the surface shows where it
 * is. Once under you the ground rumbles and a ring of dust marks the spot for a second and a half,
 * then it bursts up through the floor, throwing everything around it and shedding rats. Keep moving
 * and it comes up behind you. A floor it can't break (deepslate, obsidian, iron) keeps it out.
 */
public class WarrenTitan extends ScourgeMob {
    private static final EntityDataAccessor<Boolean> BURROWED = SynchedEntityData.defineId(WarrenTitan.class, EntityDataSerializers.BOOLEAN);
    private static final int DIG = 1, RUMBLE = 2;
    private int surfaced;
    private int underground;
    private Vec3 eruptAt = Vec3.ZERO;

    public WarrenTitan(EntityType<? extends FormMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return scourge(300, 0.27, 20, 10, 3);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(BURROWED, false);
    }

    public boolean isBurrowed() {
        return entityData.get(BURROWED);
    }

    private void setBurrowed(boolean b) {
        entityData.set(BURROWED, b);
        noPhysics = b;
        setNoGravity(b);
        if (b) underground = 0; else surfaced = 0;
    }

    @Override
    protected boolean wantsMelee() {
        return !isBurrowed();
    }

    @Override
    protected Breaks bulk() {
        return Breaks.HEAVY;
    }

    @Override
    protected String actionName(int id) {
        return id == DIG ? "dig" : "rumble";
    }

    @Override
    protected void scourgeTick(ServerLevel level, LivingEntity target) {
        if (isBurrowed()) {
            tunnel(level, target);
            return;
        }
        surfaced++;
        if (target != null && surfaced > 120 && onGround() && (distanceToSqr(target) > 7 * 7 || surfaced > 260)) {
            startAction(DIG, 24);
            level.playSound(null, blockPosition(), SoundEvents.ROOTED_DIRT_BREAK, SoundSource.HOSTILE, 3f, 0.5f);
        }
    }

    /** Underground: moves toward the target a few blocks below it, churning the surface above. */
    private void tunnel(ServerLevel level, LivingEntity target) {
        underground++;
        getNavigation().stop();
        setDeltaMovement(Vec3.ZERO);
        if (target == null) {
            if (underground > 200) erupt(level, position().add(0, 3, 0));
            return;
        }
        Vec3 goal = new Vec3(target.getX(), target.getY() - 3.5, target.getZ());
        Vec3 to = goal.subtract(position());
        double flat = Math.sqrt(to.x * to.x + to.z * to.z);
        if (flat < 1.2 || underground > 400) {
            eruptAt = target.position();
            startAction(RUMBLE, 32);
            level.playSound(null, BlockPos.containing(eruptAt), SoundEvents.WARDEN_DIG, SoundSource.HOSTILE, 3f, 0.6f);
            return;
        }
        Vec3 step = to.normalize().scale(Math.min(0.32, to.length()));
        setPos(getX() + step.x, getY() + step.y, getZ() + step.z);
        setYRot((float) Math.toDegrees(Math.atan2(to.z, to.x)) - 90f);
        yBodyRot = getYRot();
        if (tickCount % 3 == 0) churn(level, position().add(0, 3.5, 0), 4);
        if (tickCount % 20 == 0) level.playSound(null, blockPosition().above(3), SoundEvents.RAVAGER_STEP, SoundSource.HOSTILE, 2f, 0.4f);
    }

    /** Earth thrown up at the surface above a point. */
    private void churn(ServerLevel level, Vec3 near, int count) {
        BlockPos top = BlockPos.containing(near);
        for (int i = 0; i < 6 && level.getBlockState(top).isAir(); i++) top = top.below();
        for (int i = 0; i < 6 && !level.getBlockState(top.above()).isAir(); i++) top = top.above();
        BlockState state = level.getBlockState(top);
        if (state.isAir()) return;
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), near.x, top.getY() + 1.1, near.z, count, 0.8, 0.1, 0.8, 0.1);
    }

    @Override
    protected void actionTick(ServerLevel level, int id, int left) {
        if (id == DIG) {
            churn(level, position(), 8);
            if (left == 1) {
                setBurrowed(true);
                setPos(getX(), getY() - 3, getZ());
                level.playSound(null, blockPosition(), SoundEvents.ROOTED_DIRT_BREAK, SoundSource.HOSTILE, 3f, 0.4f);
            }
            return;
        }
        // rumbling under the marked spot
        setDeltaMovement(Vec3.ZERO);
        churn(level, eruptAt, 10);
        if (left % 5 == 0) ring(level, eruptAt, 2.8, ParticleTypes.CAMPFIRE_COSY_SMOKE);
        if (left % 10 == 0) level.playSound(null, BlockPos.containing(eruptAt), SoundEvents.WARDEN_DIG, SoundSource.HOSTILE, 2.5f, 0.5f);
        if (left == 1) erupt(level, eruptAt);
    }

    /**
     * Bursts up at a spot: breaks what it may between itself and there, then stands there. If what is
     * in the way can't be broken, it can't come up there and tries again from below.
     */
    private void erupt(ServerLevel level, Vec3 at) {
        setPos(at.x, Math.min(getY(), at.y - 3), at.z);
        smash(level, new AABB(at.x - 1.2, at.y - 3.5, at.z - 1.2, at.x + 1.2, at.y + getBbHeight(), at.z + 1.2), Breaks.HEAVY, true);
        AABB box = getType().getDimensions().makeBoundingBox(at);
        Vec3 stand = null;
        for (int dy = 0; dy <= 3 && stand == null; dy++) {
            if (level.noCollision(this, box.move(0, dy, 0))) stand = at.add(0, dy, 0);
        }
        if (stand == null) {
            underground = 0;
            level.playSound(null, BlockPos.containing(at), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.5f, 0.4f);
            return;
        }
        setBurrowed(false);
        setPos(stand.x, stand.y, stand.z);
        setDeltaMovement(0, 0.5, 0);
        strike(level, stand, 3, 360, dmg(24), 0.8, 0.9, true);
        churn(level, stand, 80);
        level.sendParticles(ParticleTypes.EXPLOSION, stand.x, stand.y + 0.5, stand.z, 3, 1, 0.3, 1, 0);
        level.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 2f, 0.5f);
        level.playSound(null, blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 2.5f, 0.6f);
        for (int i = 0; i < 2; i++) {
            Mob rat = ModRegistry.SEWER_RAT.get().create(level);
            if (rat == null) continue;
            rat.moveTo(stand.x + random.nextGaussian(), stand.y, stand.z + random.nextGaussian(), random.nextFloat() * 360, 0);
            rat.finalizeSpawn(level, level.getCurrentDifficultyAt(blockPosition()), MobSpawnType.MOB_SUMMONED, null);
            if (getTarget() != null) rat.setTarget(getTarget());
            level.addFreshEntity(rat);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        // dug in, only blasts reach it
        if (isBurrowed() && !source.is(DamageTypeTags.IS_EXPLOSION) && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        return super.hurt(source, amount);
    }

    @Override
    public boolean isInvisible() {
        return isBurrowed() || super.isInvisible();
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Burrowed", isBurrowed());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.getBoolean("Burrowed")) setBurrowed(true);
    }

    @Override protected Disease disease() { return Disease.BUBONIC; }
    @Override protected SoundEvent ambient() { return SoundEvents.SILVERFISH_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.RAVAGER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.RAVAGER_DEATH; }
}
