package com.bromax.pestilence.entity.afflicted;

import com.bromax.pestilence.entity.MiasmaCloud;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;

/** Its rotten fleece sheds a puff of miasma when struck (at most every 3 seconds). Use reach, or a mask. */
public class AfflictedSheep extends AfflictedMob {
    private int puffCooldown;

    public AfflictedSheep(EntityType<? extends AfflictedMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return base(16, 0.23, 3);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && puffCooldown <= 0 && isAlive() && level() instanceof ServerLevel level) {
            MiasmaCloud.spawn(level, getX(), getY(), getZ(), 1.5f, 60);
            puffCooldown = 60;
        }
        return hurt;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (puffCooldown > 0) puffCooldown--;
    }

    @Override protected SoundEvent ambient() { return SoundEvents.SHEEP_AMBIENT; }
    @Override protected SoundEvent hurt() { return SoundEvents.SHEEP_HURT; }
    @Override protected SoundEvent death() { return SoundEvents.SHEEP_DEATH; }
    @Override protected SoundEvent step() { return SoundEvents.SHEEP_STEP; }

    // ---- special moves (see ai/Move); each has an "action.<name>" wind-up animation ----

    @Override
    protected java.util.List<com.bromax.pestilence.entity.ai.Move> moves() {
        return java.util.List.of(
                com.bromax.pestilence.entity.ai.Move.of("shake", 16, 320, 0, 5, net.minecraft.sounds.SoundEvents.SHEEP_SHEAR, (l, t) -> {
                    var fleas = com.bromax.pestilence.ModRegistry.FLEA_CLOUD.get().create(l);
                    if (fleas != null) {
                        fleas.moveTo(getX(), getY() + 0.6, getZ(), 0, 0);
                        l.addFreshEntity(fleas);
                    }
                    l.sendParticles(net.minecraft.core.particles.ParticleTypes.WHITE_ASH, getX(), getY() + 0.8, getZ(), 30, 0.6, 0.4, 0.6, 0.02);
                }).when(t -> getHealth() < getMaxHealth()));
    }
}
