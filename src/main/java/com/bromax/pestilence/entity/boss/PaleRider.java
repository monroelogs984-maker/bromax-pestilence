package com.bromax.pestilence.entity.boss;

import com.bromax.pestilence.ModRegistry;
import com.bromax.pestilence.Pestilence;
import com.bromax.pestilence.disease.Disease;
import com.bromax.pestilence.entity.MiasmaCloud;
import com.bromax.pestilence.entity.afflicted.AfflictedMob;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Pestilence itself, on a pale horse. Shoots Rot-tipped arrows at those who keep away and rides
 * down those who don't; its bell fills everyone within 32 blocks with Dread; at three-quarters,
 * half and a quarter health it calls up its Heralds; below half, miasma rains around its quarry.
 * Killing it breaks the Pestilence entirely.
 */
public class PaleRider extends PlagueBoss {
    public static final String ROT_ARROW = Pestilence.MODID + ":rot_arrow";
    private static final List<EntityType<? extends Mob>> HOST = List.of(ModRegistry.FLAGELLANT.get(), ModRegistry.PLAGUE_BEARER.get(),
            ModRegistry.CENSER_MONK.get(), ModRegistry.MOURNER.get(), ModRegistry.AFFLICTED_HORSE.get(), ModRegistry.AFFLICTED_WOLF.get());
    private int calls;

    public PaleRider(EntityType<? extends AfflictedMob> type, Level level) {
        super(type, level, BossEvent.BossBarColor.GREEN);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return base(600, 0.32, 8).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.ARMOR, 10)
                .add(Attributes.ATTACK_KNOCKBACK, 1.5).add(Attributes.FOLLOW_RANGE, 48).add(Attributes.STEP_HEIGHT, 1.5);
    }

    @Override
    protected int phasesBroken() {
        return 99;
    }

    @Override
    protected Disease contactDisease() {
        return Disease.ROT;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!(level() instanceof ServerLevel level)) return;
        LivingEntity target = getTarget();
        if (target == null) return;
        float hp = getHealth() / getMaxHealth();
        if (calls == 0 && hp < 0.75f || calls == 1 && hp < 0.5f || calls == 2 && hp < 0.25f) {
            calls++;
            callTheHost(level, target);
        }
    }

    private void toll(ServerLevel level) {
        level.playSound(null, blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 4f, 0.4f);
        for (Player p : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(32), p -> !p.isCreative() && !p.isSpectator())) {
            p.addEffect(new MobEffectInstance(ModRegistry.DREAD, 200, 0));
        }
    }

    private void shoot(ServerLevel level, LivingEntity target, float yawOffset) {
        Arrow arrow = new Arrow(level, this, new ItemStack(Items.ARROW), null);
        arrow.getPersistentData().putBoolean(ROT_ARROW, true);
        arrow.setBaseDamage(5);
        double dx0 = target.getX() - getX(), dz0 = target.getZ() - getZ();
        double r = Math.toRadians(yawOffset), dx = dx0 * Math.cos(r) - dz0 * Math.sin(r), dz = dx0 * Math.sin(r) + dz0 * Math.cos(r);
        double dy = target.getY(0.33) - arrow.getY() + Math.sqrt(dx * dx + dz * dz) * 0.2;
        arrow.shoot(dx, dy, dz, 2.0f, 4f);
        level.addFreshEntity(arrow);
        playSound(SoundEvents.SKELETON_SHOOT, 1.5f, 0.6f);
        swing(net.minecraft.world.InteractionHand.MAIN_HAND);
    }

    private void callTheHost(ServerLevel level, LivingEntity target) {
        level.playSound(null, blockPosition(), SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 4f, 0.8f);
        for (int i = 0; i < 2 + calls; i++) {
            Mob mob = HOST.get(random.nextInt(HOST.size())).create(level);
            if (mob == null) continue;
            mob.moveTo(getX() + random.nextGaussian() * 4, getY(), getZ() + random.nextGaussian() * 4, random.nextFloat() * 360f, 0f);
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(blockPosition()), MobSpawnType.MOB_SUMMONED, null);
            mob.setTarget(target);
            level.addFreshEntity(mob);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("calls", calls);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        calls = tag.getInt("calls");
    }

    @Override protected SoundEvent ambient() { return SoundEvents.HORSE_BREATHE; }
    @Override protected SoundEvent hurt() { return SoundEvents.SKELETON_HORSE_HURT; }
    @Override protected SoundEvent death() { return SoundEvents.SKELETON_HORSE_DEATH; }
    @Override protected SoundEvent step() { return SoundEvents.HORSE_GALLOP; }

    // ---- special moves (see ai/Move): every attack has a tell ----

    @Override
    protected java.util.List<com.bromax.pestilence.entity.ai.Move> moves() {
        return java.util.List.of(
                com.bromax.pestilence.entity.ai.Move.of("toll", 30, 300, 0, 32, SoundEvents.BELL_RESONATE, (l, t) -> toll(l)).blind(),
                com.bromax.pestilence.entity.ai.Move.of("volley", 20, 70, 8, 40, SoundEvents.CROSSBOW_LOADING_MIDDLE.value(), (l, t) -> {
                    for (int i = -1; i <= 1; i++) shoot(l, t, i * 6f);
                }),
                com.bromax.pestilence.entity.ai.Move.of("ride_down", 20, 160, 4, 24, SoundEvents.HORSE_ANGRY, (l, t) -> dash(t, 24, 9f, 2f)),
                com.bromax.pestilence.entity.ai.Move.of("miasma_rain", 30, 240, 0, 32, SoundEvents.WITHER_AMBIENT, (l, t) -> {
                    for (int i = 0; i < 3; i++) {
                        double a = random.nextDouble() * Math.PI * 2, d = 3 + random.nextDouble() * 3;
                        MiasmaCloud.spawn(l, t.getX() + Math.cos(a) * d, t.getY(), t.getZ() + Math.sin(a) * d, 2.5f, 200);
                    }
                }).when(t -> getHealth() < getMaxHealth() / 2).blind());
    }
}
