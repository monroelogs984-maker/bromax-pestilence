package com.bromax.pestilence.entity.ally;

import com.bromax.pestilence.entity.DeathKnell;
import com.bromax.pestilence.entity.herald.HeraldMob;
import com.bromax.pestilence.entity.scourge.ScourgeMob;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * A village watchman with a halberd and a lantern. Keeps to his village, fights the Afflicted and
 * vermin, and when he sees a Herald, a Death-Knell or a Scourge he rings the alarm: a bell toll,
 * the threat outlined for everyone near, and a warning in chat. The warning is his real use.
 */
public class Watchman extends AllyMob {
    private BlockPos post;
    private int alarmCooldown;

    public Watchman(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 30).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.ATTACK_DAMAGE, 5)
                .add(Attributes.ARMOR, 6).add(Attributes.FOLLOW_RANGE, 24).add(Attributes.ENTITY_INTERACTION_RANGE, 3.5);
    }

    public void setPost(BlockPos pos) {
        post = pos.immutable();
        restrictTo(post, 40);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true));
        goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 0.8));
        goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.6));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Mob.class, 5, true, false, AllyMob::enemy));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (alarmCooldown > 0) alarmCooldown--;
        if (tickCount % 40 != 0 || alarmCooldown > 0 || !(level() instanceof ServerLevel level)) return;
        var threats = level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(32),
                e -> e.isAlive() && (e instanceof HeraldMob || e instanceof DeathKnell || e instanceof ScourgeMob) && hasLineOfSight(e));
        if (threats.isEmpty()) return;
        alarmCooldown = 1200;
        level.playSound(null, blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.NEUTRAL, 4f, 1.0f);
        level.playSound(null, blockPosition(), SoundEvents.BELL_RESONATE, SoundSource.NEUTRAL, 2f, 1.0f);
        for (LivingEntity t : threats) t.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0));
        Component msg = Component.translatable("message.bromaxpestilence.watchman_alarm", threats.get(0).getDisplayName()).withStyle(ChatFormatting.GOLD);
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, new AABB(blockPosition()).inflate(64))) p.sendSystemMessage(msg);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (post != null) tag.put("Post", NbtUtils.writeBlockPos(post));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        NbtUtils.readBlockPos(tag, "Post").ifPresent(this::setPost);
    }
}
