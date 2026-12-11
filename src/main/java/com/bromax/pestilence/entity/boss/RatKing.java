package com.bromax.pestilence.entity.boss;

import com.bromax.pestilence.ModRegistry;
import com.bromax.pestilence.disease.Disease;
import com.bromax.pestilence.entity.PlagueRat;
import com.bromax.pestilence.entity.afflicted.AfflictedMob;
import com.bromax.pestilence.phase.Phase;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Rats knotted together by their tails, crowned in bone. It squeals up plague rats, rams its prey,
 * and at two-thirds and one-third health tears loose a swarm and a pack of sewer rats. Fire
 * hurts it half again as much.
 */
public class RatKing extends PlagueBoss {
    private int splits;

    public RatKing(EntityType<? extends AfflictedMob> type, Level level) {
        super(type, level, BossEvent.BossBarColor.RED);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return base(120, 0.3, 5).add(Attributes.KNOCKBACK_RESISTANCE, 0.8).add(Attributes.ARMOR, 4).add(Attributes.FOLLOW_RANGE, 32);
    }

    @Override
    protected Disease contactDisease() {
        return Disease.BUBONIC;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return super.hurt(source, source.is(DamageTypeTags.IS_FIRE) ? amount * 1.5f : amount);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!(level() instanceof ServerLevel level)) return;
        float hp = getHealth() / getMaxHealth();
        if (splits == 0 && hp < 0.66f || splits == 1 && hp < 0.33f) {
            splits++;
            playSound(SoundEvents.SILVERFISH_DEATH, 2f, 0.5f);
            spawn(level, ModRegistry.RAT_SWARM.get(), 1);
            spawn(level, ModRegistry.SEWER_RAT.get(), 3);
        }
    }

    private void spawn(ServerLevel level, EntityType<? extends Mob> type, int count) {
        for (int i = 0; i < count; i++) {
            Mob mob = type.create(level);
            if (mob == null) continue;
            mob.moveTo(getX() + random.nextGaussian(), getY(), getZ() + random.nextGaussian(), random.nextFloat() * 360f, 0f);
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(blockPosition()), MobSpawnType.MOB_SUMMONED, null);
            mob.setTarget(getTarget());
            level.addFreshEntity(mob);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("splits", splits);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        splits = tag.getInt("splits");
    }

    @Override protected SoundEvent ambient() { return SoundEvents.SILVERFISH_AMBIENT; }
    @Override protected SoundEvent hurt() { return SoundEvents.SILVERFISH_HURT; }
    @Override protected SoundEvent death() { return SoundEvents.SILVERFISH_DEATH; }
    @Override protected SoundEvent step() { return SoundEvents.SILVERFISH_STEP; }

    @Override
    public float getVoicePitch() {
        return 0.5f;
    }

    /** Spawned once by a Rat Warren reaching stage IV (from Rat Season). */
    public static int minimumPhase() {
        return Phase.RAT_SEASON;
    }

    // ---- special moves (see ai/Move): every attack has a tell ----

    @Override
    protected java.util.List<com.bromax.pestilence.entity.ai.Move> moves() {
        return java.util.List.of(
                com.bromax.pestilence.entity.ai.Move.of("squeal", 20, 200, 0, 16, SoundEvents.SILVERFISH_AMBIENT, (l, t) -> spawn(l, ModRegistry.PLAGUE_RAT.get(), 2))
                        .when(t -> level().getEntitiesOfClass(PlagueRat.class, getBoundingBox().inflate(16)).size() < 6).blind(),
                com.bromax.pestilence.entity.ai.Move.of("ram", 16, 140, 3, 12, SoundEvents.RAVAGER_ROAR, (l, t) -> dash(t, 14, 6f, 1.4f)));
    }
}
