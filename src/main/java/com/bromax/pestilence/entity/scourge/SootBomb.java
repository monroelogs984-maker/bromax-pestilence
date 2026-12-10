package com.bromax.pestilence.entity.scourge;

import com.bromax.pestilence.DangerRegistry;
import com.bromax.pestilence.ScourgeRegistry;
import com.bromax.pestilence.world.Blight;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The Ash Sower's lobbed soot: bursts where it lands, cratering soft ground and blighting it. */
public class SootBomb extends ThrowableItemProjectile {
    public static final double RADIUS = 2.6;
    private float damage = 14;

    public SootBomb(EntityType<? extends SootBomb> type, Level level) {
        super(type, level);
    }

    public SootBomb(Level level, LivingEntity thrower) {
        super(ScourgeRegistry.SOOT_BOMB.get(), thrower, level);
    }

    @Override
    protected Item getDefaultItem() {
        return DangerRegistry.PLAGUE_ASH_ITEM.get().asItem();
    }

    /** Sets a high arc that comes down on {@code at}. */
    public void lob(Vec3 at, float damage) {
        this.damage = damage;
        Vec3 to = at.subtract(position());
        double flat = Math.sqrt(to.x * to.x + to.z * to.z);
        double ticks = Math.max(14, flat / 0.7);
        double g = getDefaultGravity();
        // a little extra to make up for air drag over the flight
        double drag = 1 + ticks * 0.006;
        setDeltaMovement(to.x / ticks * drag, to.y / ticks + 0.5 * g * ticks, to.z / ticks * drag);
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel level && tickCount % 2 == 0) {
            level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY(), getZ(), 1, 0.1, 0.1, 0.1, 0);
            level.sendParticles(ParticleTypes.FLAME, getX(), getY(), getZ(), 1, 0.1, 0.1, 0.1, 0);
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!(level() instanceof ServerLevel level)) return;
        Vec3 at = position();
        BlockPos c = BlockPos.containing(at);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(RADIUS),
                e -> e.distanceToSqr(at) <= RADIUS * RADIUS + 1 && !com.bromax.pestilence.world.SpawnBudget.isPlagueMob(e))) {
            if (e.hurt(damageSources().thrown(this, getOwner()), damage)) {
                e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0));
                Vec3 push = e.position().subtract(at).multiply(1, 0, 1);
                if (push.lengthSqr() > 0.01) e.knockback(0.8, -push.x, -push.z);
            }
        }
        if (getOwner() instanceof ScourgeMob sower) {
            sower.craterAt(level, c);
        }
        if (com.bromax.pestilence.PestConfig.BLIGHT_ENABLED.get()) Blight.spread(level, c, 2, 3);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y + 0.5, at.z, 40, 1.4, 0.6, 1.4, 0.05);
        level.sendParticles(ParticleTypes.ASH, at.x, at.y + 0.5, at.z, 80, 2, 0.8, 2, 0.02);
        level.sendParticles(ParticleTypes.FLAME, at.x, at.y + 0.3, at.z, 20, 1.2, 0.3, 1.2, 0.04);
        level.playSound(null, c, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.6f, 0.7f);
        discard();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("Damage", damage);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        damage = tag.getFloat("Damage");
    }
}
