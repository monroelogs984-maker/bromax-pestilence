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
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Scourge of the Blackened line: a tall, hunched figure swinging a great censer of burning soot. It
 * keeps its distance and lobs soot bombs; a ring of embers marks where each will land the moment
 * it winds up, so keep moving. The bombs crater soft ground and blight it, so a dirt wall won't
 * hold. Get close and it swings the censer round to throw you off.
 */
public class AshSower extends ScourgeMob {
    private static final int THROW = 1, SWING = 2;
    private int throwCooldown = 40;
    private int swingCooldown;
    private Vec3 aim = Vec3.ZERO;

    public AshSower(EntityType<? extends FormMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return scourge(180, 0.26, 12, 6, 1);
    }

    @Override
    protected boolean wantsMelee() {
        return false;
    }

    @Override
    protected Breaks bulk() {
        return Breaks.WOOD;
    }

    @Override
    protected String actionName(int id) {
        return id == THROW ? "throw" : "swing";
    }

    @Override
    protected void scourgeTick(ServerLevel level, LivingEntity target) {
        if (throwCooldown > 0) throwCooldown--;
        if (swingCooldown > 0) swingCooldown--;
        if (target == null) return;
        getLookControl().setLookAt(target, 30, 30);
        double d = Math.sqrt(distanceToSqr(target));
        boolean sees = hasLineOfSight(target);
        if (d < 3.5 && swingCooldown <= 0) {
            startAction(SWING, 12);
            level.playSound(null, blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.HOSTILE, 2f, 0.5f);
            return;
        }
        if (tickCount % 10 == 0) {
            if (d < 8) {
                Vec3 away = DefaultRandomPos.getPosAway(this, 10, 4, target.position());
                if (away != null) getNavigation().moveTo(away.x, away.y, away.z, 1.1);
            } else if (d > 16 || !sees) {
                getNavigation().moveTo(target, 1.0);
            } else {
                getNavigation().stop();
            }
        }
        if (throwCooldown <= 0 && sees && d >= 5 && d <= 24) {
            // lead a running target a little; the ring shows the spot
            Vec3 lead = target.getDeltaMovement().multiply(1, 0, 1).scale(8);
            aim = target.position().add(lead);
            startAction(THROW, 18);
            level.playSound(null, blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 1.5f, 0.5f);
        }
    }

    @Override
    protected void actionTick(ServerLevel level, int id, int left) {
        if (id == THROW) {
            if (left % 4 == 0) ring(level, aim, SootBomb.RADIUS, ParticleTypes.FLAME);
            if (left == 4) {
                SootBomb bomb = new SootBomb(level, this);
                Vec3 from = position().add(0, getBbHeight() * 0.85, 0);
                bomb.setPos(from);
                bomb.lob(aim, dmg(14));
                level.addFreshEntity(bomb);
                level.playSound(null, blockPosition(), SoundEvents.WITCH_THROW, SoundSource.HOSTILE, 2f, 0.4f);
                throwCooldown = 50 + random.nextInt(20);
            }
        } else if (left == 4) {
            strike(level, position(), 4, 360, dmg(14), 2.2, 0.4, false);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1.5, getZ(), 30, 2, 0.5, 2, 0.02);
            level.playSound(null, blockPosition(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.HOSTILE, 2f, 0.5f);
            swingCooldown = 50;
        }
    }

    @Override protected Disease disease() { return Disease.SEPTICEMIC; }
    @Override protected SoundEvent ambient() { return SoundEvents.HUSK_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.HUSK_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.HUSK_DEATH; }
}
