package com.bromax.pestilence.entity.afflicted;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Bites and runs. After every bite it darts away for two seconds before coming back in, so it is
 * best met with a weapon already raised. Taigas and snowy forests.
 */
public class AfflictedFox extends AfflictedMob {
    private int fleeing;

    public AfflictedFox(EntityType<? extends AfflictedMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return base(10, 0.36, 3);
    }

    @Override
    protected double chaseSpeed() {
        return 1.25;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit) fleeing = 40;
        return hit;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (fleeing <= 0 || getTarget() == null) return;
        fleeing--;
        if (fleeing % 10 == 9) {
            Vec3 away = position().subtract(getTarget().position()).normalize().scale(6).add(position());
            getNavigation().moveTo(away.x, away.y, away.z, 1.4);
        }
    }

    @Override
    public boolean isWithinMeleeAttackRange(net.minecraft.world.entity.LivingEntity target) {
        return fleeing <= 0 && super.isWithinMeleeAttackRange(target);
    }

    @Override protected SoundEvent ambient() { return SoundEvents.FOX_AGGRO; }
    @Override protected SoundEvent hurt() { return SoundEvents.FOX_HURT; }
    @Override protected SoundEvent death() { return SoundEvents.FOX_DEATH; }
    @Override protected SoundEvent step() { return SoundEvents.FOX_SNIFF; }

    @Override
    public boolean pauseChase() {
        return super.pauseChase() || fleeing > 0;
    }
}
