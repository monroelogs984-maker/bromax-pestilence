package com.bromax.pestilence.entity.ally;

import com.bromax.pestilence.ModRegistry;
import com.bromax.pestilence.entity.PlagueRat;
import com.bromax.pestilence.entity.afflicted.AfflictedMob;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.InteractGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.LookAtTradingPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.TradeWithPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.constant.DefaultAnimations;
import software.bernie.geckolib.util.GeckoLibUtil;

/** A wandering ally who trades (the Herbwife, the Mendicant Friar): like the Plague Doctor, never catches the plague. */
public abstract class AllyTrader extends WanderingTrader implements GeoEntity, Ally {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    protected AllyTrader(EntityType<? extends WanderingTrader> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new TradeWithPlayerGoal(this));
        goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Zombie.class, 8f, 0.5, 0.5));
        goalSelector.addGoal(1, new AvoidEntityGoal<>(this, AbstractIllager.class, 12f, 0.5, 0.5));
        goalSelector.addGoal(1, new AvoidEntityGoal<>(this, PlagueRat.class, 6f, 0.5, 0.5));
        goalSelector.addGoal(1, new AvoidEntityGoal<>(this, AfflictedMob.class, 10f, 0.5, 0.5));
        goalSelector.addGoal(1, new PanicGoal(this, 0.5));
        goalSelector.addGoal(1, new LookAtTradingPlayerGoal(this));
        goalSelector.addGoal(4, new MoveTowardsRestrictionGoal(this, 0.35));
        goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 0.35));
        goalSelector.addGoal(9, new InteractGoal(this, Player.class, 3f, 1f));
        goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8f));
    }

    protected static MerchantOffer sell(int emeralds, ItemStack what, int uses) {
        return new MerchantOffer(new ItemCost(net.minecraft.world.item.Items.EMERALD, emeralds), what, uses, 1, 0.05f);
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return !effect.is(ModRegistry.PLAGUE) && super.canBeAffected(effect);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(DefaultAnimations.genericWalkIdleController(this));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
