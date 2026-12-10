package com.bromax.pestilence.entity.scourge;

import com.bromax.pestilence.DangerConfig;
import com.bromax.pestilence.DangerRegistry;
import com.bromax.pestilence.ModRegistry;
import com.bromax.pestilence.Plague;
import com.bromax.pestilence.entity.form.FormMob;
import com.bromax.pestilence.world.Scourges;
import com.bromax.pestilence.world.SpawnBudget;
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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.constant.DefaultAnimations;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;

/**
 * A Scourge: a Pestilent Form that kept killing until it became something else. Huge, fast for its
 * size, hits like a falling house, and breaks through what stands in its way (never past stone
 * hardness, never containers, never inside a lit brazier's circle). Always full-grown (it is a
 * Pestilent Form underneath, so it hardens, calls its nest and shows a boss bar), takes at least
 * ten hits to kill and knits itself back together unless burning or in smoke.
 * <p>
 * Every big attack has a tell: an {@link #startAction action} that freezes it in a wind-up pose for
 * a beat (synced to the client as an animation), so a player watching it can always react.
 */
public abstract class ScourgeMob extends FormMob {
    private static final EntityDataAccessor<Integer> ACTION = SynchedEntityData.defineId(ScourgeMob.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ACTION_SEQ = SynchedEntityData.defineId(ScourgeMob.class, EntityDataSerializers.INT);
    private static final ResourceLocation HEALTH_MULT = ResourceLocation.fromNamespaceAndPath("bromaxpestilence", "scourge_health");

    /** What a Scourge may break. */
    public enum Breaks {
        /** glass, panes, leaves, plants, wooden doors, trapdoors and gates */
        LIGHT,
        /** LIGHT plus wood: planks, logs, fences, stairs and slabs of wood */
        WOOD,
        /** soft ground only: dirt, sand, gravel and the like (craters) */
        SOIL,
        /** anything up to the configured hardness (stone by default) */
        HEAVY
    }

    private int actionTicks;
    private int smashCooldown;
    private final Map<Integer, RawAnimation> actionAnims = new HashMap<>();
    private int lastSeq = -1;

    protected ScourgeMob(EntityType<? extends FormMob> type, Level level) {
        super(type, level);
        this.xpReward = 120;
        setTier(PESTILENT);
        double mult = DangerConfig.SCOURGE_HEALTH.get();
        var health = getAttribute(Attributes.MAX_HEALTH);
        if (health != null && mult != 1.0) {
            health.addOrReplacePermanentModifier(new AttributeModifier(HEALTH_MULT, mult - 1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
        setHealth(getMaxHealth());
    }

    protected static AttributeSupplier.Builder scourge(double health, double speed, double damage, double armour, double toughness) {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, health)
                .add(Attributes.MOVEMENT_SPEED, speed)
                .add(Attributes.ATTACK_DAMAGE, damage)
                .add(Attributes.ARMOR, armour)
                .add(Attributes.ARMOR_TOUGHNESS, toughness)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9)
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.STEP_HEIGHT, 1.25)
                .add(Attributes.ATTACK_KNOCKBACK, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ACTION, 0);
        builder.define(ACTION_SEQ, 0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new Chase(this, chaseSpeed()));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16f));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false));
    }

    /** Speed modifier while chasing. */
    protected double chaseSpeed() {
        return 1.15;
    }

    /** The plain melee chase, which stands down whenever the Scourge is in the middle of something. */
    protected static class Chase extends MeleeAttackGoal {
        private final ScourgeMob scourge;

        Chase(ScourgeMob mob, double speed) {
            super(mob, speed, true);
            this.scourge = mob;
        }

        @Override
        public boolean canUse() {
            return !scourge.acting() && scourge.wantsMelee() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return !scourge.acting() && scourge.wantsMelee() && super.canContinueToUse();
        }
    }

    /** False for Scourges that keep their distance or fly. */
    protected boolean wantsMelee() {
        return true;
    }

    // ---- what it is ------------------------------------------------------------------------------

    @Override
    protected boolean tierBonus() {
        return false;
    }

    @Override
    public float tierScale() {
        return 1f;
    }

    @Override
    protected Component getTypeName() {
        return getType().getDescription();
    }

    @Override
    public void noteKill() {}

    @Override
    protected int minHits() {
        return DangerConfig.SCOURGE_MIN_HITS.get();
    }

    @Override
    protected double regenPerSecond() {
        return DangerConfig.SCOURGE_REGEN.get();
    }

    @Override
    protected BossEvent.BossBarColor barColor() {
        return BossEvent.BossBarColor.RED;
    }

    @Override
    public int minPhase() {
        return DangerConfig.SCOURGE_PHASE.get();
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    protected void dropRemains(ServerLevel level, DamageSource source) {
        spawnAtLocation(new ItemStack(DangerRegistry.FORM_REMAINS.get(), 6));
        spawnAtLocation(new ItemStack(ModRegistry.PESTILENT_ICHOR.get(), 3 + random.nextInt(3)));
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (level() instanceof ServerLevel level) {
            if (source.getEntity() instanceof Player) Plague.addPoints(this, DangerConfig.POINTS_SCOURGE_KILLED.get());
            level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + getBbHeight() * 0.5, getZ(), 80, getBbWidth(), getBbHeight() * 0.5, getBbWidth(), 0.04);
            announce(level, blockPosition(), Component.translatable("message.bromaxpestilence.scourge_falls", getDisplayName()).withStyle(ChatFormatting.GOLD));
        }
    }

    // ---- actions: every big attack has a wind-up you can see -------------------------------------

    public int action() {
        return entityData.get(ACTION);
    }

    public boolean acting() {
        return action() != 0;
    }

    /** Begins an action: it stops, plays the action's animation, and {@link #actionTick} runs each tick until it ends. */
    protected void startAction(int id, int ticks) {
        entityData.set(ACTION, id);
        entityData.set(ACTION_SEQ, entityData.get(ACTION_SEQ) + 1);
        actionTicks = ticks;
        getNavigation().stop();
    }

    protected void endAction() {
        entityData.set(ACTION, 0);
        actionTicks = 0;
    }

    /** Ticks left in the current action. */
    protected int actionTicks() {
        return actionTicks;
    }

    /** Runs each tick of an action, with the ticks left (counting down to 1). */
    protected void actionTick(ServerLevel level, int id, int left) {}

    /** Name of the animation for an action id (animation "action.&lt;name&gt;"). */
    protected abstract String actionName(int id);

    /** Each Scourge's own decision-making, called when it is not in an action. */
    protected abstract void scourgeTick(ServerLevel level, LivingEntity target);

    @Override
    protected final void formTick(ServerLevel level) {
        if (acting()) {
            int id = action();
            int left = actionTicks--;
            actionTick(level, id, left);
            if (actionTicks <= 0 && action() == id) endAction();
            return;
        }
        LivingEntity target = getTarget();
        if (target != null && (!target.isAlive() || (target instanceof Player p && (p.isCreative() || p.isSpectator())))) target = null;
        scourgeTick(level, target);
        if (!acting() && target != null) {
            pushThrough(target);
            breakThrough(level);
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (acting()) return false;
        return super.doHurtTarget(target);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    // ---- damage -------------------------------------------------------------------------------------

    /** Base damage times the config multiplier. */
    protected float dmg(float base) {
        return (float) (base * DangerConfig.SCOURGE_DAMAGE.get());
    }

    /** Things a Scourge's blows land on: anything alive that isn't the plague's own. */
    protected Predicate<LivingEntity> victims() {
        return e -> e != this && e.isAlive() && !SpawnBudget.isPlagueMob(e) && !(e instanceof Player p && (p.isCreative() || p.isSpectator()));
    }

    /**
     * Hits everything in reach: within {@code radius} of {@code centre}, and (if {@code arcDeg} &lt; 360)
     * inside that arc in front of it. Shields are knocked aside by the heavy blows.
     */
    protected int strike(ServerLevel level, Vec3 centre, double radius, double arcDeg, float damage, double knock, double lift, boolean breaksShields) {
        int hits = 0;
        Vec3 facing = Vec3.directionFromRotation(0, getYRot());
        double cosHalf = Math.cos(Math.toRadians(arcDeg / 2));
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(centre, centre).inflate(radius, radius + 1, radius), victims())) {
            Vec3 to = e.position().subtract(centre);
            Vec3 flat = new Vec3(to.x, 0, to.z);
            if (flat.lengthSqr() > radius * radius) continue;
            if (arcDeg < 360 && flat.lengthSqr() > 0.25 && flat.normalize().dot(facing) < cosHalf) continue;
            if (breaksShields && e instanceof Player p && p.isBlocking()) p.disableShield();
            if (e.hurt(damageSources().mobAttack(this), damage)) {
                hits++;
                Vec3 push = flat.lengthSqr() < 0.01 ? facing : flat.normalize();
                e.knockback(knock, -push.x, -push.z);
                if (lift > 0) e.setDeltaMovement(e.getDeltaMovement().add(0, lift, 0));
                e.hurtMarked = true;
                com.bromax.pestilence.Dangers.attrition(this, e);
            }
        }
        return hits;
    }

    /** A ring of particles on the ground: where something is about to land. */
    protected static void ring(ServerLevel level, Vec3 at, double radius, net.minecraft.core.particles.ParticleOptions particle) {
        int n = (int) (radius * 10);
        for (int i = 0; i < n; i++) {
            double a = i * Mth.TWO_PI / n;
            level.sendParticles(particle, at.x + Math.cos(a) * radius, at.y + 0.1, at.z + Math.sin(a) * radius, 1, 0, 0.02, 0, 0);
        }
    }

    // ---- breaking through -----------------------------------------------------------------------

    /** What its plain bulk breaks when something blocks its way to its target. */
    protected abstract Breaks bulk();

    /**
     * No path to its target (walled in, sealed up)? It doesn't stand and wait: it walks straight at
     * the target, so it meets the wall and {@link #breakThrough} goes to work on it.
     */
    private void pushThrough(LivingEntity target) {
        if (!wantsMelee() || !getNavigation().isDone()) return;
        double reach = getBbWidth() * 0.5 + target.getBbWidth() * 0.5 + 1.5;
        if (distanceToSqr(target) <= reach * reach) return;
        getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(), chaseSpeed());
        getLookControl().setLookAt(target, 30, 30);
    }

    /** Stuck against something on the way to its target: break through what it can. */
    private void breakThrough(ServerLevel level) {
        if (smashCooldown > 0) {
            smashCooldown--;
            return;
        }
        if (!horizontalCollision && !getNavigation().isStuck()) return;
        smashCooldown = 10;
        Vec3 dir = Vec3.directionFromRotation(0, getYRot());
        AABB ahead = getBoundingBox().move(dir.x * 0.9, 0, dir.z * 0.9).inflate(0.1, -0.05, 0.1).setMinY(getY() + 0.05);
        if (smash(level, ahead, bulk(), true) > 0) {
            swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        }
    }

    /** Breaks what it may in a box; returns how many blocks broke. */
    protected int smash(ServerLevel level, AABB box, Breaks breaks, boolean drop) {
        int broken = 0;
        for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(box.minX), Mth.floor(box.minY), Mth.floor(box.minZ),
                Mth.floor(box.maxX - 1e-4), Mth.floor(box.maxY - 1e-4), Mth.floor(box.maxZ - 1e-4))) {
            if (broken >= 24) break;
            if (Scourges.breakable(level, this, pos, breaks)) {
                level.destroyBlock(pos, drop, this);
                broken++;
            }
        }
        if (broken > 0) level.playSound(null, blockPosition(), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 1.2f, 0.6f);
        return broken;
    }

    /**
     * One tick of a charge along {@code dir}: breaks what it may ahead, then runs on, hitting each
     * thing it runs into once. Returns false (with a crash) if it hit something it cannot break.
     */
    protected boolean rush(ServerLevel level, Vec3 dir, double speed, float damage, double knock, java.util.Set<Integer> hit) {
        AABB ahead = getBoundingBox().move(dir.x * (speed + 0.3), 0, dir.z * (speed + 0.3)).setMinY(getY() + 0.05);
        for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(ahead.minX), Mth.floor(ahead.minY), Mth.floor(ahead.minZ),
                Mth.floor(ahead.maxX - 1e-4), Mth.floor(ahead.maxY - 1e-4), Mth.floor(ahead.maxZ - 1e-4))) {
            var state = level.getBlockState(pos);
            if (!state.getCollisionShape(level, pos).isEmpty() && !getBoundingBox().intersects(new AABB(pos))
                    && !Scourges.breakable(level, this, pos, Breaks.HEAVY)) {
                // ran into something it can't break: the impact rocks it
                level.playSound(null, blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 2f, 0.5f);
                level.sendParticles(ParticleTypes.CRIT, getX(), getY() + getBbHeight() * 0.6, getZ(), 30, getBbWidth() * 0.5, 0.4, getBbWidth() * 0.5, 0.2);
                setDeltaMovement(getDeltaMovement().multiply(-0.3, 1, -0.3));
                return false;
            }
        }
        smash(level, ahead, Breaks.HEAVY, true);
        setDeltaMovement(dir.x * speed, getDeltaMovement().y, dir.z * speed);
        hasImpulse = true;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.6), victims())) {
            if (!hit.add(e.getId())) continue;
            if (e instanceof Player p && p.isBlocking()) p.disableShield();
            if (e.hurt(damageSources().mobAttack(this), damage)) {
                e.knockback(knock, -dir.x, -dir.z);
                e.setDeltaMovement(e.getDeltaMovement().add(0, 0.45, 0));
                e.hurtMarked = true;
                com.bromax.pestilence.Dangers.attrition(this, e);
                level.playSound(null, e.blockPosition(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.HOSTILE, 2f, 0.4f);
            }
        }
        if (tickCount % 2 == 0) {
            var under = getBlockStateOn();
            if (!under.isAir()) level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, under),
                    getX(), getY() + 0.1, getZ(), 8, getBbWidth() * 0.5, 0.1, getBbWidth() * 0.5, 0.1);
        }
        return true;
    }

    /** A bomb's crater: soft ground only. */
    public void craterAt(ServerLevel level, BlockPos c) {
        smash(level, new AABB(c).inflate(1.5, 1, 1.5), Breaks.SOIL, true);
    }

    // ---- save ---------------------------------------------------------------------------------------

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setTier(PESTILENT);
        endAction();
    }

    // ---- animation ----------------------------------------------------------------------------------

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(DefaultAnimations.genericWalkIdleController(this));
        controllers.add(DefaultAnimations.genericAttackAnimation(this, DefaultAnimations.ATTACK_BITE));
        controllers.add(new AnimationController<>(this, "action", 2, state -> {
            int id = action();
            if (id == 0) {
                lastSeq = -1;
                return PlayState.STOP;
            }
            int seq = entityData.get(ACTION_SEQ);
            if (seq != lastSeq) {
                lastSeq = seq;
                state.getController().forceAnimationReset();
            }
            return state.setAndContinue(actionAnims.computeIfAbsent(id, i -> RawAnimation.begin().thenPlayAndHold("action." + actionName(i))));
        }));
    }
}
