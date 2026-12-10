package com.bromax.pestilence.entity.scourge;

import com.bromax.pestilence.ModRegistry;
import com.bromax.pestilence.disease.Disease;
import com.bromax.pestilence.entity.form.FormMob;
import com.bromax.pestilence.phase.Phase;
import com.bromax.pestilence.phase.PestilenceData;
import com.bromax.pestilence.world.SpawnBudget;
import com.bromax.pestilence.world.Tracker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.function.Supplier;

/**
 * Scourge of the Mouldhusk line: a hulking figure with a great cracked bell on its back. It lifts
 * the bell (a low hum builds for over a second) and tolls: a shockwave that throws you back and
 * shatters glass and doors, while every plague creature that hears it fights harder. Every second
 * toll calls more of them. Kill it first.
 */
public class Rotbell extends ScourgeMob {
    private static final int TOLL = 1;
    private static final List<Supplier<? extends EntityType<? extends Mob>>> KIN = List.of(
            ModRegistry.AFFLICTED_VILLAGER, ModRegistry.FLAGELLANT, ModRegistry.PLAGUE_BEARER, ModRegistry.MOURNER);
    private int tollCooldown = 100;
    private int tolls;

    public Rotbell(EntityType<? extends FormMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return scourge(280, 0.24, 18, 10, 2);
    }

    @Override
    protected Breaks bulk() {
        return Breaks.HEAVY;
    }

    @Override
    protected String actionName(int id) {
        return "toll";
    }

    @Override
    protected void scourgeTick(ServerLevel level, LivingEntity target) {
        if (tollCooldown > 0) tollCooldown--;
        if (target == null || tollCooldown > 0 || distanceToSqr(target) > 24 * 24) return;
        startAction(TOLL, 28);
        level.playSound(null, blockPosition(), SoundEvents.BELL_RESONATE, SoundSource.HOSTILE, 3f, 0.5f);
    }

    @Override
    protected void actionTick(ServerLevel level, int id, int left) {
        if (left > 3) {
            level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, getX(), getY() + getBbHeight(), getZ(), 4, 1, 0.3, 1, 0);
            if (left % 6 == 0) ring(level, position(), 6, ParticleTypes.SPORE_BLOSSOM_AIR);
            return;
        }
        if (left != 3) return;
        tolls++;
        tollCooldown = 260;
        for (int i = 0; i < 3; i++) level.playSound(null, blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 5f, 0.35f + i * 0.05f);
        // the shockwave
        int hit = strike(level, position(), 6, 360, dmg(12), 1.8, 0.4, true);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(6), victims())) {
            if (e instanceof Player) e.addEffect(new MobEffectInstance(ModRegistry.DREAD, 160, 0));
        }
        smash(level, new AABB(blockPosition()).inflate(6, 3, 6), Breaks.LIGHT, true);
        for (int i = 0; i < 3; i++) ring(level, position().add(0, 0.5 + i, 0), 2 + i * 2, ParticleTypes.SONIC_BOOM);
        // the plague fights harder
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(24), e -> e != this && SpawnBudget.isPlagueMob(e))) {
            e.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 240, 0));
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 240, 0));
            e.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 240, 0));
        }
        if (tolls % 2 == 0) callKin(level);
    }

    /** Three of the dead answer, from just out of sight. */
    private void callKin(ServerLevel level) {
        int phase = PestilenceData.phase(level);
        int sent = 0;
        for (int i = 0; i < 12 && sent < 3; i++) {
            EntityType<? extends Mob> type = KIN.get(random.nextInt(phase >= Phase.HERALDS ? KIN.size() : 1)).get();
            float a = random.nextFloat() * Mth.TWO_PI;
            double d = 8 + random.nextDouble() * 6;
            int x = Mth.floor(getX() + Mth.cos(a) * d), z = Mth.floor(getZ() + Mth.sin(a) * d);
            BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            if (Math.abs(pos.getY() - getBlockY()) > 8 || Tracker.inBrazier(level, pos)) continue;
            Mob mob = type.create(level);
            if (mob == null) continue;
            mob.moveTo(x + 0.5, pos.getY(), z + 0.5, random.nextFloat() * 360, 0);
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.REINFORCEMENT, null);
            if (getTarget() != null) mob.setTarget(getTarget());
            level.addFreshEntity(mob);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, x + 0.5, pos.getY() + 1, z + 0.5, 15, 0.4, 0.6, 0.4, 0.02);
            sent++;
        }
    }

    @Override
    protected void onHit(LivingEntity target) {
        com.bromax.pestilence.Plague.tryContactInfect(target, 0.2, Disease.ROT);
    }

    @Override protected Disease disease() { return Disease.ROT; }
    @Override protected SoundEvent ambient() { return SoundEvents.BELL_RESONATE; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.IRON_GOLEM_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.IRON_GOLEM_DEATH; }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Tolls", tolls);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        tolls = tag.getInt("Tolls");
    }
}
