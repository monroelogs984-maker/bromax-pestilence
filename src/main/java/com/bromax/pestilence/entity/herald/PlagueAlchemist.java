package com.bromax.pestilence.entity.herald;

import com.bromax.pestilence.entity.afflicted.AfflictedMob;
import com.bromax.pestilence.entity.MiasmaCloud;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Brews the plague in clay flasks and lobs them. Keeps its distance; before each throw it holds a
 * flask up for a second (it clinks and fumes). Where a flask lands, a pall of miasma hangs for a
 * while: mask up or step out of it. Rush it: in close it only flails.
 */
public class PlagueAlchemist extends HeraldMob {
    private int windup;
    private int cooldown = 40;

    public PlagueAlchemist(EntityType<? extends AfflictedMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return base(22, 0.28, 2);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Player.class, 6f, 1.0, 1.25));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16f));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!(level() instanceof ServerLevel level)) return;
        LivingEntity target = getTarget();
        if (cooldown > 0) cooldown--;
        if (windup > 0) {
            getLookControl().setLookAt(target != null ? target : this);
            if (windup % 4 == 0) level.sendParticles(ParticleTypes.EFFECT, getX(), getY() + 2.3, getZ(), 2, 0.15, 0.1, 0.15, 0);
            if (--windup == 0 && target != null && target.isAlive()) {
                swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                playSound(SoundEvents.SPLASH_POTION_THROW, 1f, 0.6f);
                // Lands where the target stood a moment ago; a step aside escapes the worst of it.
                level.playSound(null, target.blockPosition(), SoundEvents.SPLASH_POTION_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 1f, 0.7f);
                level.sendParticles(ParticleTypes.ITEM_SLIME, target.getX(), target.getY() + 0.2, target.getZ(), 20, 0.6, 0.2, 0.6, 0.1);
                MiasmaCloud.spawn(level, target.getX(), target.getY(), target.getZ(), 2.5f, 160);
                cooldown = 140;
            }
            return;
        }
        if (target != null && cooldown <= 0 && distanceToSqr(target) < 400 && hasLineOfSight(target)) {
            windup = 20;
            telegraph();
            playSound(SoundEvents.BOTTLE_FILL, 1f, 0.6f);
        }
    }
}
