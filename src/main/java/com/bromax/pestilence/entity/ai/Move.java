package com.bromax.pestilence.entity.ai;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;

import java.util.function.Predicate;

/**
 * A special move with a tell: the mob stops, plays "action.&lt;name&gt;" and its cue for
 * {@code windup} ticks, then {@code strike} runs. Picked when the target is between
 * {@code minRange} and {@code maxRange} blocks (in sight if {@code sight}) and {@code when} holds;
 * then it rests {@code cooldown} ticks. A heavy blow during the wind-up staggers it and cancels it.
 */
public record Move(String name, int windup, int cooldown, double minRange, double maxRange, boolean sight,
                   SoundEvent cue, Predicate<LivingEntity> when, Strike strike) {

    @FunctionalInterface
    public interface Strike {
        void hit(ServerLevel level, LivingEntity target);
    }

    public static Move of(String name, int windup, int cooldown, double minRange, double maxRange, SoundEvent cue, Strike strike) {
        return new Move(name, windup, cooldown, minRange, maxRange, true, cue, t -> true, strike);
    }

    public Move when(Predicate<LivingEntity> condition) {
        return new Move(name, windup, cooldown, minRange, maxRange, sight, cue, when.and(condition), strike);
    }

    public Move blind() {
        return new Move(name, windup, cooldown, minRange, maxRange, false, cue, when, strike);
    }
}
