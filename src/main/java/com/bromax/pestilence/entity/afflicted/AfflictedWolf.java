package com.bromax.pestilence.entity.afflicted;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Hunts in packs. When it finds prey it howls (the warning), and every Afflicted within 16 blocks
 * gets Speed and joins the hunt. The howl has a 20 second cooldown.
 */
public class AfflictedWolf extends AfflictedMob {
    private int howlCooldown;

    public AfflictedWolf(EntityType<? extends AfflictedMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return base(18, 0.32, 4);
    }

    @Override protected SoundEvent ambient() { return SoundEvents.WOLF_GROWL; }
    @Override protected SoundEvent hurt() { return SoundEvents.WOLF_HURT; }
    @Override protected SoundEvent death() { return SoundEvents.WOLF_DEATH; }
    @Override protected SoundEvent step() { return SoundEvents.WOLF_STEP; }

    // ---- special moves (see ai/Move); each has an "action.<name>" wind-up animation ----

    @Override
    protected java.util.List<com.bromax.pestilence.entity.ai.Move> moves() {
        return java.util.List.of(
                com.bromax.pestilence.entity.ai.Move.of("howl", 20, 400, 0, 16, net.minecraft.sounds.SoundEvents.WOLF_HOWL, (l, t) -> {
                    for (AfflictedMob pack : l.getEntitiesOfClass(AfflictedMob.class, getBoundingBox().inflate(16))) {
                        pack.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, 120, 0));
                        if (pack.getTarget() == null) pack.setTarget(t);
                    }
                }).when(t -> !level().getEntitiesOfClass(AfflictedMob.class, getBoundingBox().inflate(16), w -> w != this).isEmpty()),
                com.bromax.pestilence.entity.ai.Move.of("lunge", 6, 70, 3, 7, net.minecraft.sounds.SoundEvents.WOLF_GROWL, (l, t) -> {
                    setDeltaMovement(getDeltaMovement().add(0, 0.35, 0));
                    dash(t, 8, 4f, 0.5f);
                }));
    }
}
