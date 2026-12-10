package com.bromax.pestilence.entity.ally;

import com.bromax.pestilence.DangerRegistry;
import com.bromax.pestilence.ModRegistry;
import com.bromax.pestilence.block.NestBlock;
import com.bromax.pestilence.block.NestKind;
import com.bromax.pestilence.entity.PlagueRat;
import com.bromax.pestilence.entity.vermin.RatSwarm;
import com.bromax.pestilence.world.Allies;
import com.bromax.pestilence.world.Tracker;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.constant.DefaultAnimations;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * A ratter: a small, wiry terrier bred to kill rats. Strays turn up around villages; tame one with
 * rat tails. It hunts rats and rat swarms on its own (tame or not), digs out rat burrows near it,
 * and, fed a rat tail once tame, growls toward the nearest Rat Warren within 96 blocks.
 */
public class Ratter extends TamableAnimal implements GeoEntity, Ally {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public Ratter(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level);
        Allies.strengthen(this);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 16).add(Attributes.MOVEMENT_SPEED, 0.34).add(Attributes.ATTACK_DAMAGE, 3)
                .add(Attributes.FOLLOW_RANGE, 20);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new FloatGoal(this));
        goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        goalSelector.addGoal(3, new LeapAtTargetGoal(this, 0.35f));
        goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.2, true));
        goalSelector.addGoal(5, new FollowOwnerGoal(this, 1.0, 8f, 2f));
        goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8f));
        goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        targetSelector.addGoal(2, new HurtByTargetGoal(this));
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Mob.class, 5, true, false, e -> e instanceof PlagueRat || e instanceof RatSwarm));
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        return !(target instanceof Player) && !(target instanceof Ally) && super.canAttack(target);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ModRegistry.RAT_TAIL.get());
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) {
        return null;
    }

    @Override
    public boolean canMate(net.minecraft.world.entity.animal.Animal other) {
        return false;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level().isClientSide) return isFood(stack) || isOwnedBy(player) ? InteractionResult.CONSUME : InteractionResult.PASS;
        if (!isTame() && isFood(stack)) {
            stack.consume(1, player);
            if (random.nextInt(3) == 0) {
                tame(player);
                navigation.stop();
                setTarget(null);
                setOrderedToSit(true);
                level().broadcastEntityEvent(this, (byte) 7);
            } else {
                level().broadcastEntityEvent(this, (byte) 6);
            }
            return InteractionResult.SUCCESS;
        }
        if (isTame() && isOwnedBy(player)) {
            if (isFood(stack)) {
                stack.consume(1, player);
                heal(4f);
                sniff(player);
                return InteractionResult.SUCCESS;
            }
            setOrderedToSit(!isOrderedToSit());
            navigation.stop();
            setTarget(null);
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    /** Points its owner toward the nearest Rat Warren. */
    private void sniff(Player player) {
        BlockPos best = null;
        for (BlockPos n : Tracker.nestsNear(level(), blockPosition(), 96)) {
            BlockState s = level().getBlockState(n);
            if (s.getBlock() instanceof NestBlock nb && nb.kind() == NestKind.WARREN && (best == null || n.distSqr(blockPosition()) < best.distSqr(blockPosition()))) best = n;
        }
        if (best == null) {
            player.displayClientMessage(Component.translatable("message.bromaxpestilence.ratter_nothing").withStyle(ChatFormatting.GRAY), true);
            return;
        }
        getLookControl().setLookAt(best.getX() + 0.5, best.getY(), best.getZ() + 0.5);
        playSound(SoundEvents.WOLF_GROWL, 1f, 1.3f);
        double dx = best.getX() - getX(), dz = best.getZ() - getZ();
        int octant = Math.floorMod((int) Math.round(Math.atan2(dx, -dz) / (Math.PI / 4)), 8);
        player.displayClientMessage(Component.translatable("message.bromaxpestilence.ratter_growls",
                Component.translatable("message.bromaxpestilence.dir." + octant), (int) Math.sqrt(best.distSqr(blockPosition()))).withStyle(ChatFormatting.GOLD), true);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (tickCount % 60 != 0 || isOrderedToSit()) return;
        for (BlockPos p : BlockPos.betweenClosed(blockPosition().offset(-6, -2, -6), blockPosition().offset(6, 2, 6))) {
            if (level().getBlockState(p).is(DangerRegistry.RAT_BURROW.get())) {
                if (p.distSqr(blockPosition()) <= 4) {
                    level().destroyBlock(p, true, this);
                    playSound(SoundEvents.ROOTED_DIRT_BREAK, 1f, 1f);
                } else {
                    navigation.moveTo(p.getX() + 0.5, p.getY() + 1, p.getZ() + 0.5, 1.1);
                }
                break;
            }
        }
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return !isTame() && distance > 128 * 128;
    }

    @Override protected net.minecraft.sounds.SoundEvent getAmbientSound() { return isTame() ? SoundEvents.WOLF_PANT : SoundEvents.WOLF_AMBIENT; }
    @Override protected net.minecraft.sounds.SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource s) { return SoundEvents.WOLF_HURT; }
    @Override protected net.minecraft.sounds.SoundEvent getDeathSound() { return SoundEvents.WOLF_DEATH; }
    @Override public float getVoicePitch() { return 1.4f; }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(DefaultAnimations.genericWalkIdleController(this));
        controllers.add(DefaultAnimations.genericAttackAnimation(this, DefaultAnimations.ATTACK_BITE));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
