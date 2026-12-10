package com.bromax.pestilence.entity.scourge;

import com.bromax.pestilence.ModRegistry;
import com.bromax.pestilence.disease.Disease;
import com.bromax.pestilence.entity.form.FormMob;
import com.bromax.pestilence.world.Scourges;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;

/**
 * Scourge of the Mouldhusk line: a fungal husk six blocks tall. Slow to turn, but nothing it does
 * is small. It raises both arms and slams the ground (the ring shows the reach); it tears a chunk of
 * the ground out and hurls it at you; and it lowers its head and charges a few blocks, going through
 * walls. Every one has a long wind-up. Its blows spread the Rot.
 */
public class MouldColossus extends ScourgeMob {
    private static final int SLAM = 1, TEAR = 2, CHARGE = 3;
    private int slamCooldown = 20, throwCooldown = 60, chargeCooldown = 120;
    private BlockState torn = Blocks.DIRT.defaultBlockState();
    private Vec3 chargeDir = Vec3.ZERO;
    private final Set<Integer> chargeHit = new HashSet<>();

    public MouldColossus(EntityType<? extends FormMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return scourge(360, 0.24, 20, 12, 4).add(Attributes.STEP_HEIGHT, 1.6).add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected Breaks bulk() {
        return Breaks.HEAVY;
    }

    @Override
    protected String actionName(int id) {
        return switch (id) {
            case SLAM -> "slam";
            case TEAR -> "tear";
            default -> "charge";
        };
    }

    private Vec3 slamCentre() {
        return position().add(Vec3.directionFromRotation(0, getYRot()).scale(1.8));
    }

    @Override
    protected void scourgeTick(ServerLevel level, LivingEntity target) {
        if (slamCooldown > 0) slamCooldown--;
        if (throwCooldown > 0) throwCooldown--;
        if (chargeCooldown > 0) chargeCooldown--;
        if (target == null) return;
        double d = Math.sqrt(distanceToSqr(target));
        boolean sees = hasLineOfSight(target);
        if (d <= 5 && slamCooldown <= 0) {
            getLookControl().setLookAt(target, 30, 30);
            startAction(SLAM, 24);
            level.playSound(null, blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 2.5f, 0.4f);
        } else if (d >= 7 && d <= 22 && sees && throwCooldown <= 0) {
            startAction(TEAR, 26);
            level.playSound(null, blockPosition(), SoundEvents.ROOTED_DIRT_BREAK, SoundSource.HOSTILE, 2f, 0.4f);
        } else if (d >= 6 && d <= 14 && sees && chargeCooldown <= 0 && onGround()) {
            startAction(CHARGE, 44);
            level.playSound(null, blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 3f, 0.3f);
        }
    }

    @Override
    protected void actionTick(ServerLevel level, int id, int left) {
        LivingEntity target = getTarget();
        switch (id) {
            case SLAM -> {
                if (left > 6 && target != null) turnTo(target, 4f);
                if (left % 4 == 0 && left > 4) ring(level, slamCentre(), 4.5, ParticleTypes.SPORE_BLOSSOM_AIR);
                if (left == 4) {
                    Vec3 c = slamCentre();
                    strike(level, c, 4.5, 360, dmg(26), 1.2, 0.6, true);
                    BlockState under = level.getBlockState(BlockPos.containing(c).below());
                    if (!under.isAir()) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, under), c.x, c.y + 0.2, c.z, 120, 2.2, 0.2, 2.2, 0.2);
                    level.sendParticles(ParticleTypes.EXPLOSION, c.x, c.y + 0.3, c.z, 3, 1.5, 0.1, 1.5, 0);
                    level.playSound(null, BlockPos.containing(c), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 2f, 0.5f);
                    level.playSound(null, BlockPos.containing(c), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.5f, 0.4f);
                    slamCooldown = 50;
                }
            }
            case TEAR -> {
                if (target != null) turnTo(target, 8f);
                if (left == 14) {
                    // claws up the ground in front of it (or just earth, if that can't be broken)
                    BlockPos at = BlockPos.containing(position().add(Vec3.directionFromRotation(0, getYRot()).scale(1.6))).below();
                    BlockState state = level.getBlockState(at);
                    if (Scourges.breakable(level, this, at, Breaks.HEAVY) && state.isCollisionShapeFullBlock(level, at)) {
                        torn = state;
                        level.destroyBlock(at, false, this);
                    } else {
                        torn = Blocks.DIRT.defaultBlockState();
                    }
                    level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, torn), at.getX() + 0.5, at.getY() + 1, at.getZ() + 0.5, 40, 0.6, 0.4, 0.6, 0.1);
                }
                if (left == 4 && target != null) {
                    HurledEarth rock = new HurledEarth(level, this, torn);
                    rock.setPos(getX(), getY() + getBbHeight() * 0.9, getZ());
                    rock.hurl(target.position().add(0, target.getBbHeight() * 0.4, 0).add(target.getDeltaMovement().multiply(1, 0, 1).scale(6)), dmg(18));
                    level.addFreshEntity(rock);
                    level.playSound(null, blockPosition(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.HOSTILE, 2f, 0.3f);
                    throwCooldown = 80 + random.nextInt(40);
                }
            }
            case CHARGE -> {
                if (left > 30) {
                    // 0.7 s of pawing at the ground: it locks its line at the end of this
                    if (target != null) turnTo(target, 10f);
                    BlockState under = getBlockStateOn();
                    if (!under.isAir()) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, under), getX(), getY() + 0.1, getZ(), 6, 1, 0.1, 1, 0.1);
                    if (left == 31) {
                        chargeDir = Vec3.directionFromRotation(0, getYRot());
                        chargeHit.clear();
                    }
                    return;
                }
                if (!rush(level, chargeDir, 0.7, dmg(22), 2.4, chargeHit)) endCharge();
                if (left == 1) endCharge();
            }
            default -> {}
        }
    }

    private void endCharge() {
        endAction();
        chargeCooldown = 160;
        setDeltaMovement(getDeltaMovement().multiply(0.2, 1, 0.2));
    }

    private void turnTo(LivingEntity target, float step) {
        float want = (float) Math.toDegrees(Math.atan2(target.getZ() - getZ(), target.getX() - getX())) - 90f;
        setYRot(net.minecraft.util.Mth.approachDegrees(getYRot(), want, step));
        yBodyRot = yHeadRot = getYRot();
    }

    @Override
    protected void onHit(LivingEntity target) {
        com.bromax.pestilence.Plague.tryContactInfect(target, 0.25, Disease.ROT);
        if (target instanceof Player) target.addEffect(new MobEffectInstance(ModRegistry.ROTTING, 160, 0));
        if (target instanceof Player p && p.isBlocking()) p.disableShield();
    }

    @Override protected Disease disease() { return Disease.ROT; }
    @Override protected SoundEvent ambient() { return SoundEvents.RAVAGER_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.RAVAGER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.RAVAGER_DEATH; }
}
