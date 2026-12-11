package com.bromax.pestilence.entity.ai;

import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

/**
 * Melee chase for the plague's pack creatures, smarter than vanilla's straight line:
 * <ul>
 * <li>Flanking: everything after the same target takes its own slot around it, so a pack spreads
 *     into a ring instead of queuing up in a doorway.</li>
 * <li>Shields: facing a raised shield, it goes round to the side.</li>
 * <li>Archers: against a drawn bow or crossbow it closes in a zig-zag.</li>
 * <li>It holds off while its owner is winding up a special move or {@link Pause pausing} (rats darting back).</li>
 * </ul>
 * Every one of these is visible from the player's side: nothing teleports or cheats.
 */
public class PackChaseGoal extends Goal {
    /** A mob that sometimes stops chasing (winding up a move, darting back after a bite). */
    public interface Pause {
        boolean pauseChase();
    }

    private final PathfinderMob mob;
    private final double speed;
    private int repath;
    private int attackCooldown;

    public PackChaseGoal(PathfinderMob mob, double speed) {
        this.mob = mob;
        this.speed = speed;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private boolean paused() {
        return mob instanceof Pause p && p.pauseChase();
    }

    @Override
    public boolean canUse() {
        LivingEntity t = mob.getTarget();
        return t != null && t.isAlive() && !paused();
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity t = mob.getTarget();
        return t != null && t.isAlive() && !paused() && !(t instanceof Player p && (p.isCreative() || p.isSpectator()));
    }

    @Override
    public void start() {
        repath = 0;
        mob.setAggressive(true);
    }

    @Override
    public void stop() {
        mob.setAggressive(false);
        mob.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity target = mob.getTarget();
        if (target == null) return;
        mob.getLookControl().setLookAt(target, 30f, 30f);
        if (--repath <= 0) {
            repath = 6 + mob.getRandom().nextInt(5);
            Vec3 goal = approach(target);
            if (!mob.getNavigation().moveTo(goal.x, goal.y, goal.z, speed)) mob.getNavigation().moveTo(target, speed);
        }
        if (attackCooldown > 0) attackCooldown--;
        if (attackCooldown <= 0 && mob.isWithinMeleeAttackRange(target) && mob.getSensing().hasLineOfSight(target)) {
            attackCooldown = adjustedTickDelay(20);
            mob.swing(InteractionHand.MAIN_HAND);
            mob.doHurtTarget(target);
        }
    }

    /** Where to head: the target itself when close, otherwise this mob's slot in the ring around it. */
    private Vec3 approach(LivingEntity target) {
        Vec3 t = target.position();
        double dist = Math.sqrt(mob.distanceToSqr(target));
        if (dist < 2.8) return t;
        List<Mob> pack = mob.level().getEntitiesOfClass(Mob.class, target.getBoundingBox().inflate(16), m -> m.getTarget() == target && m.isAlive());
        pack.sort(Comparator.comparingInt(Mob::getId));
        int n = Math.max(1, pack.size()), i = Math.max(0, pack.indexOf(mob));
        // the ring is centred on the side the pack comes from
        double cx = 0, cz = 0;
        for (Mob m : pack) { cx += m.getX(); cz += m.getZ(); }
        double base = Math.atan2(cz / n - t.z, cx / n - t.x);
        double spread = Math.min(Math.toRadians(70), Math.toRadians(300) / n);
        double angle = base + (i - (n - 1) / 2.0) * spread;
        if (target instanceof Player p && p.isBlocking()) {
            Vec3 look = p.getLookAngle().multiply(1, 0, 1).normalize();
            Vec3 toMob = mob.position().subtract(t).multiply(1, 0, 1).normalize();
            if (look.dot(toMob) > 0.2) angle += Math.toRadians(i % 2 == 0 ? 105 : -105);
        }
        double r = Math.min(dist - 0.5, 2.2);
        Vec3 slot = t.add(Math.cos(angle) * r, 0, Math.sin(angle) * r);
        if (dist > 5 && target.isUsingItem() && target.getUseItem().getItem() instanceof ProjectileWeaponItem) {
            Vec3 dir = slot.subtract(mob.position()).multiply(1, 0, 1).normalize();
            double side = ((mob.tickCount / 20 + mob.getId()) % 2 == 0 ? 3 : -3);
            slot = mob.position().add(dir.scale(Math.min(4, dist))).add(-dir.z * side, 0, dir.x * side);
        }
        return new Vec3(slot.x, Mth.floor(t.y), slot.z);
    }
}
