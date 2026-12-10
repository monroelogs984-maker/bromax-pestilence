package com.bromax.pestilence.entity.ally;

import com.bromax.pestilence.GearRegistry;
import com.bromax.pestilence.ModRegistry;
import com.bromax.pestilence.Plague;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Keeps a lazaretto: she settles by a lit herb brazier with beds around it and tends whoever lies
 * sick within 8 blocks: sick villagers and pets slowly mend (she brings their sickness down a stage
 * now and then), and players resting near her get a little Regeneration. Each round of care uses
 * one of her supplies: give her dried herbs (1) or vinegar bandages (3). Without supplies she waits.
 */
public class LazarettoNurse extends AllyMob {
    public static final int MAX_SUPPLY = 32;
    private BlockPos ward;
    private int supply = 8;

    public LazarettoNurse(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, 0.28);
    }

    public void setWard(BlockPos pos) {
        ward = pos.immutable();
        restrictTo(ward, 8);
    }

    public int supply() {
        return supply;
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(1, new PanicGoal(this, 1.2));
        goalSelector.addGoal(4, new MoveTowardsRestrictionGoal(this, 0.7));
        goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.5));
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        int worth = stack.is(GearRegistry.VINEGAR_BANDAGE.get()) ? 3 : ModRegistry.DRIED_HERBS.values().stream().anyMatch(h -> stack.is(h.get())) ? 1 : 0;
        if (worth == 0) {
            if (!level().isClientSide) player.displayClientMessage(Component.translatable("message.bromaxpestilence.nurse_supply", supply, MAX_SUPPLY)
                    .withStyle(ChatFormatting.GRAY), true);
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (supply >= MAX_SUPPLY) return InteractionResult.FAIL;
        if (!level().isClientSide) {
            supply = Math.min(MAX_SUPPLY, supply + worth);
            stack.consume(1, player);
            playSound(SoundEvents.BUNDLE_INSERT, 1f, 1f);
            player.displayClientMessage(Component.translatable("message.bromaxpestilence.nurse_supply", supply, MAX_SUPPLY).withStyle(ChatFormatting.GREEN), true);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (tickCount % 200 != 0 || supply <= 0 || !(level() instanceof ServerLevel level)) return;
        boolean cared = false;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(8), e -> e != this && e.isAlive())) {
            if (e instanceof Player p) {
                if (p.getHealth() < p.getMaxHealth() || Plague.isSick(p)) {
                    p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 0));
                    cared = true;
                }
            } else if (Plague.isSick(e) && Plague.isPerson(e) && random.nextInt(3) == 0) {
                var effect = e.getEffect(ModRegistry.PLAGUE);
                int stage = effect == null ? 0 : effect.getAmplifier();
                Plague.setStage(e, stage - 1);
                cared = true;
            }
            if (cared) level.sendParticles(ParticleTypes.HAPPY_VILLAGER, e.getX(), e.getY() + e.getBbHeight(), e.getZ(), 4, 0.3, 0.2, 0.3, 0);
        }
        if (cared) {
            supply--;
            level.playSound(null, blockPosition(), SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.NEUTRAL, 0.6f, 1.2f);
        }
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (ward != null) tag.put("Ward", NbtUtils.writeBlockPos(ward));
        tag.putInt("Supply", supply);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        NbtUtils.readBlockPos(tag, "Ward").ifPresent(this::setWard);
        supply = tag.getInt("Supply");
    }
}
