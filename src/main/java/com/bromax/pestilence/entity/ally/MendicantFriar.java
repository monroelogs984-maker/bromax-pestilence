package com.bromax.pestilence.entity.ally;

import com.bromax.pestilence.DangerRegistry;
import com.bromax.pestilence.GearRegistry;
import com.bromax.pestilence.ModRegistry;
import com.bromax.pestilence.block.VotiveShrineBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * A begging friar who walks the plague roads (from the Heralds phase, rarely). The first time each
 * player speaks with him on a visit, he blesses them: Dread and Delirium are lifted. He sells
 * Hallowed Water, quarrels and votives, and if he passes an unlit Votive Shrine he lights it.
 */
public class MendicantFriar extends AllyTrader {
    private final Set<UUID> blessed = new HashSet<>();
    private boolean litShrine;

    public MendicantFriar(EntityType<? extends WanderingTrader> type, Level level) {
        super(type, level);
    }

    @Override
    protected void updateTrades() {
        MerchantOffers offers = getOffers();
        offers.add(sell(4, new ItemStack(GearRegistry.HALLOWED_WATER.get(), 2), 6));
        offers.add(sell(3, new ItemStack(GearRegistry.HALLOWED_QUARREL.get(), 8), 6));
        offers.add(sell(3, new ItemStack(DangerRegistry.HERBAL_VOTIVE.get()), 4));
        offers.add(sell(8, new ItemStack(DangerRegistry.HALLOWED_VOTIVE.get()), 2));
        offers.add(sell(2, new ItemStack(ModRegistry.QUICKLIME.get(), 6), 8));
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!level().isClientSide && isAlive() && blessed.add(player.getUUID())) {
            player.removeEffect(ModRegistry.DREAD);
            player.removeEffect(ModRegistry.DELIRIUM);
            ((ServerLevel) level()).sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.8, player.getZ(), 12, 0.3, 0.2, 0.3, 0.02);
            playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1f, 0.8f);
            player.displayClientMessage(Component.translatable("message.bromaxpestilence.friar_blesses").withStyle(ChatFormatting.GOLD), true);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (litShrine || tickCount % 100 != 0 || !(level() instanceof ServerLevel level)) return;
        for (BlockPos p : BlockPos.betweenClosed(blockPosition().offset(-8, -3, -8), blockPosition().offset(8, 3, 8))) {
            var state = level.getBlockState(p);
            if (state.getBlock() instanceof VotiveShrineBlock shrine && !state.getValue(VotiveShrineBlock.LIT)) {
                shrine.light(level, p.immutable(), state, 0);
                litShrine = true;
                break;
            }
        }
    }
}
