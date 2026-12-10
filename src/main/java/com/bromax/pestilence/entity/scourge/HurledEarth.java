package com.bromax.pestilence.entity.scourge;

import com.bromax.pestilence.ScourgeRegistry;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** A chunk of ground the Mould Colossus tore up and threw. Drawn as the block it was. */
public class HurledEarth extends ThrowableItemProjectile {
    private BlockState state = Blocks.DIRT.defaultBlockState();
    private float damage = 18;

    public HurledEarth(EntityType<? extends HurledEarth> type, Level level) {
        super(type, level);
    }

    public HurledEarth(Level level, LivingEntity thrower, BlockState state) {
        super(ScourgeRegistry.HURLED_EARTH.get(), thrower, level);
        this.state = state;
        Item item = state.getBlock().asItem();
        setItem(new ItemStack(item == Items.AIR ? Items.DIRT : item));
    }

    @Override
    protected Item getDefaultItem() {
        return Items.DIRT;
    }

    /** A flat, fast arc: about a second in the air at range. */
    public void hurl(Vec3 at, float damage) {
        this.damage = damage;
        Vec3 to = at.subtract(position());
        double flat = Math.sqrt(to.x * to.x + to.z * to.z);
        double ticks = Math.max(6, flat / 1.1);
        double g = getDefaultGravity();
        double drag = 1 + ticks * 0.006;
        setDeltaMovement(to.x / ticks * drag, to.y / ticks + 0.5 * g * ticks, to.z / ticks * drag);
    }

    @Override
    protected double getDefaultGravity() {
        return 0.05;
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!(level() instanceof ServerLevel level)) return;
        Vec3 at = position();
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(1.6),
                e -> e != getOwner() && !com.bromax.pestilence.world.SpawnBudget.isPlagueMob(e))) {
            boolean direct = e.getBoundingBox().inflate(0.4).contains(at);
            if (e instanceof Player p && p.isBlocking() && direct) p.disableShield();
            if (e.hurt(damageSources().thrown(this, getOwner()), direct ? damage : damage * 0.5f)) {
                Vec3 push = getDeltaMovement().multiply(1, 0, 1);
                if (push.lengthSqr() > 0.01) e.knockback(1.2, -push.x, -push.z);
            }
        }
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), at.x, at.y + 0.3, at.z, 60, 0.8, 0.5, 0.8, 0.15);
        level.playSound(null, blockPosition(), state.getSoundType().getBreakSound(), SoundSource.HOSTILE, 2f, 0.6f);
        level.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 0.8f, 1.2f);
        discard();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.put("Block", NbtUtils.writeBlockState(state));
        tag.putFloat("Damage", damage);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        state = NbtUtils.readBlockState(level().holderLookup(Registries.BLOCK), tag.getCompound("Block"));
        damage = tag.getFloat("Damage");
    }
}
