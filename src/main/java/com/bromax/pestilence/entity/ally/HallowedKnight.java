package com.bromax.pestilence.entity.ally;

import com.bromax.pestilence.entity.DeathKnell;
import com.bromax.pestilence.entity.herald.HeraldMob;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.UUID;

/**
 * Answers a Hallowed Votive lit at a Votive Shrine by night (once a night). For that night he hunts
 * the Heralds and Death-Knells around the one who called him, and the plague's other creatures if
 * they come at him; at dawn he leaves. Only the Hallowed plate makes him hard to kill.
 */
public class HallowedKnight extends AllyMob {
    private UUID caller;
    private int life = 12000;

    public HallowedKnight(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.ATTACK_DAMAGE, 7)
                .add(Attributes.ARMOR, 10).add(Attributes.ARMOR_TOUGHNESS, 2).add(Attributes.KNOCKBACK_RESISTANCE, 0.5).add(Attributes.FOLLOW_RANGE, 32);
    }

    public void setCaller(Player player) {
        caller = player.getUUID();
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true));
        goalSelector.addGoal(6, new FollowCallerGoal());
        goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 0.6));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Mob.class, 5, false, false,
                e -> e.isAlive() && (e instanceof HeraldMob || e instanceof DeathKnell)));
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Mob.class, 10, true, false, AllyMob::enemy));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!(level() instanceof ServerLevel level)) return;
        long time = level.getDayTime() % 24000;
        if (--life <= 0 || time < 13000 && time > 200) {
            level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1, getZ(), 30, 0.4, 0.8, 0.4, 0.05);
            level.playSound(null, blockPosition(), SoundEvents.BEACON_DEACTIVATE, getSoundSource(), 1f, 1.2f);
            Player p = callerPlayer();
            if (p != null && p.distanceToSqr(this) < 96 * 96) {
                p.displayClientMessage(Component.translatable("message.bromaxpestilence.knight_leaves").withStyle(ChatFormatting.GOLD), true);
            }
            discard();
        }
    }

    private Player callerPlayer() {
        return caller == null ? null : level().getPlayerByUUID(caller);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (caller != null) tag.putUUID("Caller", caller);
        tag.putInt("Life", life);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Caller")) caller = tag.getUUID("Caller");
        life = tag.getInt("Life");
    }

    /** Stays within reach of the one who called him when there is nothing to fight. */
    private class FollowCallerGoal extends net.minecraft.world.entity.ai.goal.Goal {
        FollowCallerGoal() {
            setFlags(java.util.EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            Player p = callerPlayer();
            return getTarget() == null && p != null && p.isAlive() && distanceToSqr(p) > 10 * 10;
        }

        @Override
        public void tick() {
            Player p = callerPlayer();
            if (p == null) return;
            if (distanceToSqr(p) > 40 * 40) teleportTo(p.getX(), p.getY(), p.getZ());
            else if (getNavigation().isDone()) getNavigation().moveTo(p, 1.0);
        }
    }
}
