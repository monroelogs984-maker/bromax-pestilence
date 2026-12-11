package com.bromax.pestilence.entity.herald;

import com.bromax.pestilence.entity.afflicted.AfflictedMob;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Bears a great board of penance before it. Blows and arrows from the front glance off the board
 * (a dull knock tells you so); get round to its side or back, or burn it. Slow and stubborn.
 */
public class Penitent extends HeraldMob {
    public Penitent(EntityType<? extends AfflictedMob> type, Level level) {
        super(type, level);
        this.xpReward = 12;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return base(40, 0.2, 6).add(Attributes.KNOCKBACK_RESISTANCE, 0.8);
    }

    @Override
    protected double chaseSpeed() {
        return 1.0;
    }

    /** True if the blow came from in front of it (within 60 degrees either side). */
    private boolean fromFront(DamageSource source) {
        Vec3 from = source.getSourcePosition();
        if (from == null) return false;
        Vec3 to = from.subtract(position()).multiply(1, 0, 1).normalize();
        Vec3 facing = Vec3.directionFromRotation(0, yBodyRot);
        return to.dot(facing) > 0.5;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!source.is(DamageTypeTags.IS_FIRE) && !source.is(DamageTypeTags.BYPASSES_ARMOR) && fromFront(source)) {
            amount *= 0.25f;
            playSound(SoundEvents.SHIELD_BLOCK, 1f, 0.6f);
        }
        return super.hurt(source, amount);
    }

    // ---- special moves (see ai/Move); each has an "action.<name>" wind-up animation ----

    @Override
    protected java.util.List<com.bromax.pestilence.entity.ai.Move> moves() {
        return java.util.List.of(
                com.bromax.pestilence.entity.ai.Move.of("shove", 14, 140, 0, 3, net.minecraft.sounds.SoundEvents.SHIELD_BLOCK, (l, t) -> {
                    if (distanceTo(t) < 3.6 && t.hurt(damageSources().mobAttack(this), 4f)) {
                        t.knockback(2.4, getX() - t.getX(), getZ() - t.getZ());
                        if (t instanceof net.minecraft.world.entity.player.Player p && p.isBlocking()) p.disableShield();
                    }
                    playSound(net.minecraft.sounds.SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 1f, 0.7f);
                }));
    }
}
