package com.bromax.pestilence.entity.ally;

import com.bromax.pestilence.entity.afflicted.AfflictedMob;
import com.bromax.pestilence.entity.herald.HeraldMob;
import com.bromax.pestilence.entity.herald.SeekCorpseGoal;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.level.Level;

/**
 * A Searcher of the dead: one of the women a plague town paid to find its dead. She walks to every
 * corpse she can find and sets it burning before it can rise. She never fights, and runs from the
 * plague's creatures.
 */
public class Searcher extends AllyMob {
    public Searcher(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FOLLOW_RANGE, 32);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(1, new PanicGoal(this, 1.2));
        goalSelector.addGoal(1, new AvoidEntityGoal<>(this, AfflictedMob.class, 8f, 0.9, 1.2));
        goalSelector.addGoal(1, new AvoidEntityGoal<>(this, HeraldMob.class, 10f, 0.9, 1.2));
        goalSelector.addGoal(3, new SeekCorpseGoal(this, 0.8, 32, corpse -> {
            corpse.ignite();
            playSound(net.minecraft.sounds.SoundEvents.FIRECHARGE_USE, 0.8f, 1.2f);
        }));
        goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.6));
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return distance > 128 * 128;
    }
}
