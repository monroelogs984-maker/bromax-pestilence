package com.bromax.pestilence.entity.afflicted;

import com.bromax.pestilence.ModRegistry;
import com.bromax.pestilence.PestConfig;
import com.bromax.pestilence.Plague;
import com.bromax.pestilence.disease.Disease;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.constant.DefaultAnimations;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.Map;

/**
 * A plague-risen animal: hostile, immune to the plague, and its blows can pass it on. Flies follow
 * it, so it is readable from a distance. Each form adds its own trick on top.
 */
public abstract class AfflictedMob extends Monster implements GeoEntity, com.bromax.pestilence.entity.PhaseGated, com.bromax.pestilence.entity.ai.PackChaseGoal.Pause {
    private static Map<EntityType<?>, EntityType<? extends AfflictedMob>> forms;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int kills;
    private int coalesceTicks;
    @Nullable private java.util.UUID coalesceLeader;

    protected AfflictedMob(EntityType<? extends AfflictedMob> type, Level level) {
        super(type, level);
        this.xpReward = 6;
    }

    /** The Afflicted form a plague-killed animal rises as, or null if it has none. */
    @Nullable
    public static EntityType<? extends AfflictedMob> formOf(@Nullable EntityType<?> type) {
        if (forms == null) {
            forms = Map.ofEntries(java.util.Map.entry(EntityType.FOX, com.bromax.pestilence.RosterRegistry.AFFLICTED_FOX.get()),
                    java.util.Map.entry(EntityType.GOAT, com.bromax.pestilence.RosterRegistry.AFFLICTED_GOAT.get()),
                    java.util.Map.entry(EntityType.LLAMA, com.bromax.pestilence.RosterRegistry.AFFLICTED_LLAMA.get()),
                    java.util.Map.entry(EntityType.TRADER_LLAMA, com.bromax.pestilence.RosterRegistry.AFFLICTED_LLAMA.get()));
            java.util.Map<EntityType<?>, EntityType<? extends AfflictedMob>> base = Map.of(
                    EntityType.COW, ModRegistry.AFFLICTED_COW.get(),
                    EntityType.MOOSHROOM, ModRegistry.AFFLICTED_COW.get(),
                    EntityType.PIG, ModRegistry.AFFLICTED_PIG.get(),
                    EntityType.SHEEP, ModRegistry.AFFLICTED_SHEEP.get(),
                    EntityType.CHICKEN, ModRegistry.AFFLICTED_CHICKEN.get(),
                    EntityType.HORSE, ModRegistry.AFFLICTED_HORSE.get(),
                    EntityType.DONKEY, ModRegistry.AFFLICTED_HORSE.get(),
                    EntityType.MULE, ModRegistry.AFFLICTED_HORSE.get(),
                    EntityType.WOLF, ModRegistry.AFFLICTED_WOLF.get(),
                    EntityType.VILLAGER, ModRegistry.AFFLICTED_VILLAGER.get());
            java.util.Map<EntityType<?>, EntityType<? extends AfflictedMob>> all = new java.util.HashMap<>(base);
            all.putAll(forms);
            forms = all;
        }
        return type == null ? null : forms.get(type);
    }

    protected static AttributeSupplier.Builder base(double health, double speed, double damage) {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, health)
                .add(Attributes.MOVEMENT_SPEED, speed)
                .add(Attributes.ATTACK_DAMAGE, damage)
                .add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new com.bromax.pestilence.entity.ai.PackChaseGoal(this, chaseSpeed()));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8f));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false));
        // Herds: from the Outbreak on, the Afflicted go after healthy beasts that could catch it (low priority).
        targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, net.minecraft.world.entity.animal.Animal.class, 10, true, false,
                e -> com.bromax.pestilence.DangerConfig.MOB_CONTAGION.get() && com.bromax.pestilence.Plague.isHostAnimal(e) && com.bromax.pestilence.Plague.canCatch(e)
                        && com.bromax.pestilence.phase.PestilenceData.phase(level()) >= 2));
    }

    // ---- Maturity (see Dangers.onJoin) -------------------------------------------------------

    private int maturity;

    /** The older the plague, the sharper its creatures: doors, leaps, a nose for prey behind walls, healing. */
    public void mature(int step) {
        if (step <= maturity) return;
        if (maturity < 2 && step >= 2 && getNavigation() instanceof net.minecraft.world.entity.ai.navigation.GroundPathNavigation nav) {
            nav.setCanOpenDoors(true);
            goalSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.BreakDoorGoal(this, d -> d == net.minecraft.world.Difficulty.HARD || d == net.minecraft.world.Difficulty.NORMAL));
        }
        if (maturity < 3 && step >= 3 && getBbHeight() < 1.6f) goalSelector.addGoal(3, new net.minecraft.world.entity.ai.goal.LeapAtTargetGoal(this, 0.4f));
        maturity = step;
    }

    public int maturity() {
        return maturity;
    }

    /** What a blow passes on: septicemic plague, or the Rot from the Danse Macabre on. */
    protected Disease contactDisease() {
        return com.bromax.pestilence.phase.PestilenceData.phase(level()) >= com.bromax.pestilence.phase.Phase.DANSE_MACABRE ? Disease.ROT : Disease.SEPTICEMIC;
    }

    @Override
    public int minPhase() {
        return com.bromax.pestilence.phase.Phase.RAT_SEASON;
    }

    /** Whether flies follow it around. */
    protected boolean hasFlies() {
        return true;
    }

    protected double chaseSpeed() {
        return 1.1;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (isCoalescing()) return false;
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity living) {
            Plague.tryContactInfect(living, PestConfig.AFFLICTED_BITE_CHANCE.get(), contactDisease());
            com.bromax.pestilence.Dangers.attrition(this, living);
            // In the Blackblight every bite may carry it
            if (com.bromax.pestilence.phase.PestilenceData.phase(level()) >= com.bromax.pestilence.phase.Phase.BLACKBLIGHT && random.nextFloat() < 0.08f) {
                com.bromax.pestilence.disease.Blackblight.infect(living);
            }
        }
        return hit;
    }

    // ---- coalescence (see world/Coalescence) ------------------------------------------------

    public int kills() {
        return kills;
    }

    public void noteKill() {
        kills++;
    }

    public boolean isCoalescing() {
        return coalesceTicks > 0;
    }

    @Nullable
    public java.util.UUID coalesceLeader() {
        return coalesceLeader;
    }

    public void startCoalescing(java.util.UUID leader) {
        coalesceLeader = leader;
        coalesceTicks = com.bromax.pestilence.world.Coalescence.TELEGRAPH;
    }

    public void stopCoalescing() {
        coalesceTicks = 0;
        coalesceLeader = null;
    }

    // ---- special moves (see ai/Move) --------------------------------------------------------

    private java.util.List<com.bromax.pestilence.entity.ai.Move> moveList;
    private final java.util.Map<String, Integer> cooldowns = new java.util.HashMap<>();
    @Nullable private com.bromax.pestilence.entity.ai.Move current;
    private int windupLeft;
    private int dashTicks;
    private net.minecraft.world.phys.Vec3 dashDir = net.minecraft.world.phys.Vec3.ZERO;
    private float dashDamage, dashKnock;
    private final java.util.Set<Integer> dashHit = new java.util.HashSet<>();

    /** This creature's special moves. Override and list them; each needs an "action.&lt;name&gt;" animation. */
    protected java.util.List<com.bromax.pestilence.entity.ai.Move> moves() {
        return java.util.List.of();
    }

    private java.util.List<com.bromax.pestilence.entity.ai.Move> moveList() {
        if (moveList == null) moveList = moves();
        return moveList;
    }

    /** The names of this creature's special moves (each needs an "action.<name>" animation). */
    public java.util.List<String> moveNames() {
        return moveList().stream().map(com.bromax.pestilence.entity.ai.Move::name).toList();
    }

    public boolean isWindingUp() {
        return current != null || dashTicks > 0;
    }

    @Override
    public boolean pauseChase() {
        return isWindingUp() || isCoalescing();
    }

    /** A straight rush (after a wind-up): hits everything in its way once, stops at a wall. */
    protected void dash(LivingEntity target, int ticks, float damage, float knock) {
        dashDir = target.position().subtract(position()).multiply(1, 0, 1).normalize();
        dashTicks = ticks;
        dashDamage = damage;
        dashKnock = knock;
        dashHit.clear();
    }

    /** Hits every one of its victims within {@code radius} of {@code centre}; returns how many it hit. */
    protected int burst(net.minecraft.server.level.ServerLevel level, net.minecraft.world.phys.Vec3 centre, double radius, float damage, double knock) {
        int n = 0;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(centre, centre).inflate(radius, 2, radius),
                e -> e != this && e.isAlive() && !com.bromax.pestilence.Dangers.isPlague(e) && !(e instanceof Player p && (p.isCreative() || p.isSpectator())))) {
            if (e.distanceToSqr(centre) > radius * radius + 2) continue;
            if (e.hurt(damageSources().mobAttack(this), damage)) {
                n++;
                if (knock > 0) e.knockback(knock, centre.x - e.getX(), centre.z - e.getZ());
                com.bromax.pestilence.Dangers.attrition(this, e);
            }
        }
        return n;
    }

    /** A ring of particles on the ground: where a move will land. */
    protected void ring(net.minecraft.server.level.ServerLevel level, net.minecraft.world.phys.Vec3 at, double radius, net.minecraft.core.particles.ParticleOptions particle) {
        for (int i = 0; i < 24; i++) {
            double a = i * Math.PI * 2 / 24;
            level.sendParticles(particle, at.x + Math.cos(a) * radius, at.y + 0.1, at.z + Math.sin(a) * radius, 1, 0, 0, 0, 0);
        }
    }

    private void tickMoves(net.minecraft.server.level.ServerLevel level) {
        LivingEntity target = getTarget();
        if (dashTicks > 0) {
            dashTicks--;
            setDeltaMovement(dashDir.x * 0.75, getDeltaMovement().y, dashDir.z * 0.75);
            hasImpulse = true;
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.4),
                    e -> e != this && !com.bromax.pestilence.Dangers.isPlague(e) && dashHit.add(e.getId()))) {
                if (e.hurt(damageSources().mobAttack(this), dashDamage)) {
                    e.knockback(dashKnock, -dashDir.x, -dashDir.z);
                    com.bromax.pestilence.Dangers.attrition(this, e);
                }
            }
            if (horizontalCollision) dashTicks = 0;
            return;
        }
        if (current != null) {
            getNavigation().stop();
            if (target != null) getLookControl().setLookAt(target, 30f, 30f);
            if (windupLeft % 5 == 0) level.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF, getX(), getY() + 0.1, getZ(), 2, getBbWidth() * 0.4, 0, getBbWidth() * 0.4, 0.01);
            if (--windupLeft > 0) return;
            com.bromax.pestilence.entity.ai.Move m = current;
            current = null;
            cooldowns.put(m.name(), tickCount + m.cooldown());
            if (target != null && target.isAlive() && distanceTo(target) <= m.maxRange() + 3) m.strike().hit(level, target);
            return;
        }
        if (target == null || tickCount % 10 != 0 || isCoalescing() || moveList().isEmpty()) return;
        java.util.List<com.bromax.pestilence.entity.ai.Move> ready = new java.util.ArrayList<>(moveList());
        java.util.Collections.shuffle(ready, new java.util.Random(random.nextLong()));
        double d = distanceTo(target);
        for (com.bromax.pestilence.entity.ai.Move m : ready) {
            if (cooldowns.getOrDefault(m.name(), 20) > tickCount || d < m.minRange() || d > m.maxRange()) continue;
            if (m.sight() && !hasLineOfSight(target) || !m.when().test(target)) continue;
            current = m;
            windupLeft = m.windup();
            triggerAnim("moves", m.name());
            if (m.cue() != null) playSound(m.cue(), 1.5f, getVoicePitch());
            return;
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!(level() instanceof net.minecraft.server.level.ServerLevel level)) return;
        tickMoves(level);
        if (coalesceTicks > 0) {
            // The telegraph: it stops, shudders and smokes. Fire breaks it up (see hurt).
            getNavigation().stop();
            setTarget(null);
            if (coalesceTicks % 6 == 0) {
                level.sendParticles(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE, getX(), getY() + getBbHeight() * 0.6, getZ(),
                        3, getBbWidth() * 0.4, getBbHeight() * 0.3, getBbWidth() * 0.4, 0.01);
            }
            if (--coalesceTicks == 0 && getUUID().equals(coalesceLeader)) com.bromax.pestilence.world.Coalescence.finish(level, this);
        } else if (tickCount % 40 == 0) {
            com.bromax.pestilence.world.Coalescence.tick(level, this);
        }
        if (tickCount % 20 == 0 && maturity >= 4) {
            if (getTarget() == null) {
                // A nose for the living: prey within twelve blocks, seen or not.
                net.minecraft.world.entity.player.Player prey = level.getNearestPlayer(this, 12);
                if (prey != null && !prey.isCreative() && !prey.isSpectator()) setTarget(prey);
            }
            if (maturity >= 5 && !isOnFire() && getHealth() < getMaxHealth() && !com.bromax.pestilence.world.Tracker.inBrazier(level, blockPosition())) heal(0.5f);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isCoalescing() && source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE)) stopCoalescing();
        // a heavy blow in the middle of a wind-up staggers it: the move is lost
        if (current != null && !level().isClientSide && source.getEntity() instanceof Player && amount >= getMaxHealth() * 0.25f) {
            cooldowns.put(current.name(), tickCount + current.cooldown() / 2);
            current = null;
            playSound(net.minecraft.sounds.SoundEvents.SHIELD_BREAK, 0.6f, 1.4f);
            if (level() instanceof net.minecraft.server.level.ServerLevel sl)
                sl.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT, getX(), getY(0.8), getZ(), 10, 0.3, 0.3, 0.3, 0.2);
        }
        return super.hurt(source, amount);
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("PlagueKills", kills);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        kills = tag.getInt("PlagueKills");
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return !effect.is(ModRegistry.PLAGUE) && super.canBeAffected(effect);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide && hasFlies() && random.nextInt(8) == 0) {
            level().addParticle(ModRegistry.FLY.get(), getRandomX(0.8), getY() + getBbHeight() * (0.5 + random.nextDouble() * 0.7),
                    getRandomZ(0.8), 0, 0, 0);
        }
    }

    protected abstract SoundEvent ambient();

    protected abstract SoundEvent hurt();

    protected abstract SoundEvent death();

    protected abstract SoundEvent step();

    @Override
    protected SoundEvent getAmbientSound() {
        return ambient();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return hurt();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return death();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(step(), 0.15f, 0.8f);
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.7f;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(DefaultAnimations.genericWalkIdleController(this));
        controllers.add(DefaultAnimations.genericAttackAnimation(this, DefaultAnimations.ATTACK_BITE));
        controllers.add(new software.bernie.geckolib.animation.AnimationController<>(this, "special", 0,
                state -> software.bernie.geckolib.animation.PlayState.STOP).triggerableAnim("special", SPECIAL));
        var moves = new software.bernie.geckolib.animation.AnimationController<>(this, "moves", 2, state -> software.bernie.geckolib.animation.PlayState.STOP);
        for (var m : moveList()) moves.triggerableAnim(m.name(), software.bernie.geckolib.animation.RawAnimation.begin().thenPlay("action." + m.name()));
        controllers.add(moves);
    }

    private static final software.bernie.geckolib.animation.RawAnimation SPECIAL = software.bernie.geckolib.animation.RawAnimation.begin().thenPlay("misc.special");

    /** Plays the model's "misc.special" animation on every client: a mob's warning before a special move. */
    protected void telegraph() {
        triggerAnim("special", "special");
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
