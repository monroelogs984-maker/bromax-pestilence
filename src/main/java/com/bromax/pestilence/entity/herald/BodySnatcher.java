package com.bromax.pestilence.entity.herald;

import com.bromax.pestilence.entity.afflicted.AfflictedMob;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Comes for the ones left behind. It only goes after a player with no one else within 24 blocks,
 * makes no sound of its own, and hits half again as hard on anyone below half health. Between
 * hunts it bags up the dead (corpses vanish into its sack and mend it). Travel together.
 */
public class BodySnatcher extends HeraldMob {
    public BodySnatcher(EntityType<? extends AfflictedMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return base(26, 0.31, 5);
    }

    public static boolean alone(LivingEntity player) {
        return player.level().getEntitiesOfClass(Player.class, player.getBoundingBox().inflate(24), p -> p != player && !p.isSpectator()).isEmpty();
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true));
        goalSelector.addGoal(4, new SeekCorpseGoal(this, 1.0, 32, corpse -> {
            if (level() instanceof ServerLevel level) {
                level.sendParticles(ParticleTypes.LARGE_SMOKE, corpse.getX(), corpse.getY() + 0.3, corpse.getZ(), 10, 0.3, 0.2, 0.3, 0.01);
                corpse.discard();
                heal(8f);
                swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            }
        }));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16f));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, false, false, BodySnatcher::alone));
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean weak = target instanceof LivingEntity l && l.getHealth() < l.getMaxHealth() * 0.5f;
        var damage = getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        double before = damage.getBaseValue();
        if (weak) damage.setBaseValue(before * 1.5);
        boolean hit = super.doHurtTarget(target);
        if (weak) damage.setBaseValue(before);
        return hit;
    }

    /** No muttering and soft feet; it still cries out when struck. */
    @Override protected SoundEvent ambient() { return null; }
    @Override protected SoundEvent step() { return net.minecraft.sounds.SoundEvents.WOOL_STEP; }
}
