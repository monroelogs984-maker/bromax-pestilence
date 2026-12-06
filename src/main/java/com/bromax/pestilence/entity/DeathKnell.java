package com.bromax.pestilence.entity;

import com.bromax.pestilence.DangerConfig;
import com.bromax.pestilence.DangerRegistry;
import com.bromax.pestilence.ModRegistry;
import com.bromax.pestilence.Plague;
import com.bromax.pestilence.block.NestKind;
import com.bromax.pestilence.phase.Phase;
import com.bromax.pestilence.phase.PestilenceData;
import com.bromax.pestilence.world.Blight;
import com.bromax.pestilence.world.NestSeeding;
import com.bromax.pestilence.world.Omens;
import com.bromax.pestilence.world.Tracker;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.function.Supplier;

/**
 * A Death-Knell: a ragged bell-post the plague raises where one of its creatures fell. It never
 * moves. It tolls (loud, low) when it rises, at each growth and each time it calls its kin; it
 * grows from stage I to IV in minutes, blights the ground around it from the Outbreak on, and at
 * stage IV it plants a nest. Destroying it heals the blight around it. Fire burns it twice as fast.
 */
public class DeathKnell extends Monster implements GeoEntity {
    private static final EntityDataAccessor<Integer> STAGE = SynchedEntityData.defineId(DeathKnell.class, EntityDataSerializers.INT);
    private static final ResourceLocation STAGE_HEALTH = ResourceLocation.fromNamespaceAndPath("bromaxpestilence", "knell_stage_health");
    private static final RawAnimation SWAY = RawAnimation.begin().thenLoop("animation.death_knell.idle");
    private static final RawAnimation TOLL = RawAnimation.begin().thenPlay("animation.death_knell.toll");

    /** Kin each stage may call (later stages add to the earlier lists). */
    private static final List<List<Supplier<? extends EntityType<? extends Mob>>>> KIN = List.of(
            List.of(ModRegistry.PLAGUE_RAT, ModRegistry.AFFLICTED_PIG, ModRegistry.AFFLICTED_COW, ModRegistry.AFFLICTED_SHEEP, ModRegistry.AFFLICTED_CHICKEN),
            List.of(ModRegistry.SEWER_RAT, ModRegistry.AFFLICTED_WOLF, ModRegistry.AFFLICTED_VILLAGER),
            List.of(ModRegistry.GRAVEDIGGER, ModRegistry.FLAGELLANT, ModRegistry.RATCATCHER, ModRegistry.BLOATED_RAT),
            List.of(ModRegistry.MOURNER, ModRegistry.BONE_COLLECTOR, ModRegistry.PLAGUE_BEARER));

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int growth;
    private int timer;

    public DeathKnell(EntityType<? extends DeathKnell> type, Level level) {
        super(type, level);
        this.xpReward = 8;
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 20)
                .add(Attributes.MOVEMENT_SPEED, 0)
                .add(Attributes.ATTACK_DAMAGE, 0)
                .add(Attributes.ARMOR, 2)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    // ---- raising one --------------------------------------------------------------------------

    /** Called when a plague creature dies: perhaps a Knell rises where it fell. */
    public static void maybeRaise(ServerLevel level, net.minecraft.world.entity.LivingEntity fallen) {
        if (!DangerConfig.KNELLS.get() || level.dimension() != Level.OVERWORLD) return;
        int phase = PestilenceData.phase(level);
        double chance = DangerConfig.perPhase(DangerConfig.KNELL_CHANCE.get(), phase);
        if (Omens.active(level.getServer()) == Omens.Omen.KNELL_ANSWERS) chance += 0.15;
        if (chance <= 0 || level.random.nextDouble() >= chance) return;
        BlockPos pos = fallen.blockPosition();
        int x = pos.getX(), z = pos.getZ();
        BlockPos ground = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
        if (Math.abs(ground.getY() - pos.getY()) > 4) ground = pos;
        if (!level.getBlockState(ground.below()).isSolid() || !level.getBlockState(ground).isAir() || !level.getBlockState(ground.above()).isAir()) return;
        if (Tracker.inBrazier(level, ground)) return;
        if (!level.getEntitiesOfClass(DeathKnell.class, new AABB(ground).inflate(32)).isEmpty()) return;
        if (level.getEntitiesOfClass(DeathKnell.class, new AABB(ground).inflate(96)).size() >= 3) return;
        DeathKnell knell = DangerRegistry.DEATH_KNELL.get().create(level);
        if (knell == null) return;
        knell.moveTo(ground.getX() + 0.5, ground.getY(), ground.getZ() + 0.5, level.random.nextFloat() * 360f, 0f);
        knell.finalizeSpawn(level, level.getCurrentDifficultyAt(ground), MobSpawnType.EVENT, null);
        level.addFreshEntity(knell);
        knell.toll(level, Component.translatable("message.bromaxpestilence.knell_rises").withStyle(ChatFormatting.DARK_RED));
        Plague.addPoints(level, DangerConfig.POINTS_KNELL_STAGE.get());
    }

    // ---- stages -------------------------------------------------------------------------------

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(STAGE, 1);
    }

    public int stage() {
        return entityData.get(STAGE);
    }

    private void setStage(int stage) {
        stage = Math.max(1, Math.min(4, stage));
        float fraction = getHealth() / Math.max(1f, getMaxHealth());
        entityData.set(STAGE, stage);
        var health = getAttribute(Attributes.MAX_HEALTH);
        if (health != null) {
            health.removeModifier(STAGE_HEALTH);
            // 20 / 35 / 55 / 80
            double extra = switch (stage) { case 2 -> 15; case 3 -> 35; case 4 -> 60; default -> 0; };
            if (extra > 0) health.addPermanentModifier(new AttributeModifier(STAGE_HEALTH, extra, AttributeModifier.Operation.ADD_VALUE));
        }
        setHealth(Math.max(1f, getMaxHealth() * fraction));
        refreshDimensions();
    }

    public float stageScale() {
        return 0.8f + 0.15f * stage();
    }

    @Override
    public EntityDimensions getDefaultDimensions(Pose pose) {
        return super.getDefaultDimensions(pose).scale(stageScale());
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (STAGE.equals(key)) refreshDimensions();
    }

    @Override
    protected Component getTypeName() {
        return Component.translatable("entity.bromaxpestilence.death_knell.stage", super.getTypeName(), Component.translatable("enchantment.level." + stage()));
    }

    // ---- behaviour ----------------------------------------------------------------------------

    @Override
    protected void registerGoals() {}

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void knockback(double strength, double x, double z) {}

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return !effect.is(ModRegistry.PLAGUE) && super.canBeAffected(effect);
    }

    @Override
    public void travel(Vec3 input) {
        super.travel(Vec3.ZERO);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!(level() instanceof ServerLevel level)) return;
        timer++;
        if (Tracker.inBrazier(level, blockPosition())) {
            // A brazier's smoke stops it dead and gnaws at it.
            if (timer % 40 == 0) hurt(damageSources().magic(), 2f);
            return;
        }
        int stage = stage();
        if (stage < 4) {
            int need = DangerConfig.perPhaseInt(DangerConfig.KNELL_STAGE_TICKS.get(), stage - 1);
            if (++growth >= need) {
                growth = 0;
                setStage(stage + 1);
                heal(getMaxHealth() * 0.25f);
                Plague.addPoints(level, DangerConfig.POINTS_KNELL_STAGE.get() * (stage + 1));
                toll(level, Component.translatable("message.bromaxpestilence.knell_grows", Component.translatable("enchantment.level." + (stage + 1)))
                        .withStyle(ChatFormatting.DARK_RED));
            }
        } else if (++growth >= 12000) {
            growth = 0;
            NestKind[] kinds = NestKind.values();
            NestSeeding.placeNear(level, blockPosition(), kinds[level.random.nextInt(kinds.length)], 10);
            toll(level, Component.translatable("message.bromaxpestilence.knell_nest").withStyle(ChatFormatting.DARK_RED));
        }
        if (timer % DangerConfig.KNELL_CALL_INTERVAL.get() == 0
                && level.getNearestPlayer(getX(), getY(), getZ(), 48, false) != null) callKin(level);
        if (timer % 100 == 0 && PestilenceData.phase(level) >= Phase.OUTBREAK) Blight.spread(level, blockPosition(), blightRadius(), stage);
        if (timer % 30 == 0) {
            level.sendParticles(ParticleTypes.ASH, getX(), getY() + getBbHeight() * 0.8, getZ(), 2 + stage, 0.4, 0.3, 0.4, 0.01);
        }
    }

    private int blightRadius() {
        return 2 + 2 * stage();
    }

    /** Calls 1 + stage of its kin, up to a cap of plague creatures already about. */
    private void callKin(ServerLevel level) {
        int stage = stage();
        int about = level.getEntitiesOfClass(Mob.class, new AABB(blockPosition()).inflate(24),
                m -> com.bromax.pestilence.world.SpawnBudget.isPlagueMob(m) && !(m instanceof DeathKnell)).size();
        int room = 4 + 2 * stage - about;
        if (room <= 0) return;
        int phase = PestilenceData.phase(level);
        java.util.List<Supplier<? extends EntityType<? extends Mob>>> pool = new java.util.ArrayList<>();
        for (int i = 0; i < stage; i++) pool.addAll(KIN.get(i));
        int count = Math.min(room, 1 + stage);
        int called = 0;
        for (int attempt = 0; attempt < count * 3 && called < count; attempt++) {
            Mob mob = pool.get(level.random.nextInt(pool.size())).get().create(level);
            if (mob == null) continue;
            if (mob instanceof PhaseGated gated && phase < gated.minPhase()) {
                mob.discard();
                continue;
            }
            BlockPos at = blockPosition().offset(level.random.nextInt(7) - 3, 0, level.random.nextInt(7) - 3);
            at = new BlockPos(at.getX(), level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at.getX(), at.getZ()), at.getZ());
            if (Math.abs(at.getY() - getBlockY()) > 4) continue;
            mob.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, level.random.nextFloat() * 360f, 0f);
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.MOB_SUMMONED, null);
            level.addFreshEntity(mob);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, mob.getX(), mob.getY() + 0.5, mob.getZ(), 8, 0.3, 0.4, 0.3, 0.02);
            called++;
        }
        if (called > 0) toll(level, null);
    }

    /** A loud, low toll heard far off; with a message to everyone within 64 blocks if given. */
    private void toll(ServerLevel level, Component message) {
        level.playSound(null, blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 3f, 0.45f);
        triggerAnim("toll", "toll");
        if (message != null) {
            Component located = message.copy().append(Component.literal(" (" + blockPosition().getX() + ", " + blockPosition().getZ() + ")").withStyle(ChatFormatting.DARK_GRAY));
            level.players().stream().filter(p -> p.distanceToSqr(this) < 64 * 64).forEach(p -> p.sendSystemMessage(located));
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypeTags.IS_FIRE)) amount *= 2;
        if (source.getEntity() instanceof Player p && com.bromax.pestilence.gear.Gear.ringsTheBell(p)) amount *= 1.5f;
        return super.hurt(source, amount);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!(level() instanceof ServerLevel level)) return;
        // Its blight dies with it.
        int r = blightRadius() + 2;
        BlockPos c = blockPosition();
        for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
            if (dx * dx + dz * dz > r * r) continue;
            int x = c.getX() + dx, z = c.getZ() + dz;
            int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
            for (int y = top; y >= top - 3; y--) Blight.heal(level, new BlockPos(x, y, z));
        }
        level.sendParticles(ParticleTypes.WHITE_ASH, getX(), getY() + 1, getZ(), 60, r * 0.4, 0.5, r * 0.4, 0.02);
        level.playSound(null, c, SoundEvents.BELL_RESONATE, SoundSource.HOSTILE, 2f, 1.3f);
        if (source.getEntity() instanceof Player player) {
            Plague.addPoints(level, DangerConfig.POINTS_KNELL_KILLED.get() * stage());
            com.bromax.pestilence.disease.Consecration.deed(player, com.bromax.pestilence.disease.Consecration.NEST);
            if (stage() >= 4) Omens.provoke(level.getServer(), c);
        }
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WOOD_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WOOD_BREAK;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Stage", stage());
        tag.putInt("Growth", growth);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Stage")) setStage(tag.getInt("Stage"));
        growth = tag.getInt("Growth");
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "sway", 0, state -> state.setAndContinue(SWAY)));
        controllers.add(new AnimationController<>(this, "toll", 0, state -> PlayState.STOP).triggerableAnim("toll", TOLL));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
