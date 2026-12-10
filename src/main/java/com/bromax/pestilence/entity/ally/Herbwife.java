package com.bromax.pestilence.entity.ally;

import com.bromax.pestilence.DangerRegistry;
import com.bromax.pestilence.ModRegistry;
import com.bromax.pestilence.block.BrazierBlockEntity;
import com.bromax.pestilence.block.HerbBrazierBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/**
 * A wandering herbalist. Trades herbs (fresh and dried), seeds for the plague herbs, and votives.
 * When night falls she makes camp: she sets down a lit herb brazier beside her, a small safe
 * circle, and takes it up again in the morning or when she moves on.
 */
public class Herbwife extends AllyTrader {
    private BlockPos camp;

    public Herbwife(EntityType<? extends WanderingTrader> type, Level level) {
        super(type, level);
    }

    @Override
    protected void updateTrades() {
        MerchantOffers offers = getOffers();
        for (String herb : ModRegistry.HERBS) {
            offers.add(sell(1, new ItemStack(ModRegistry.HERB_ITEMS.get(herb).get(), 4), 8));
            offers.add(sell(1, new ItemStack(ModRegistry.DRIED_HERBS.get(herb).get(), 2), 8));
        }
        offers.add(sell(2, new ItemStack(DangerRegistry.TALLOW_VOTIVE.get(), 2), 6));
        offers.add(sell(4, new ItemStack(DangerRegistry.HERBAL_VOTIVE.get()), 4));
        offers.add(sell(3, new ItemStack(ModRegistry.POMANDER.get()), 2));
        offers.add(sell(5, new ItemStack(ModRegistry.HERB_BRAZIER_ITEM.get()), 1));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (tickCount % 100 != 0 || !(level() instanceof ServerLevel level)) return;
        long time = level.getDayTime() % 24000;
        boolean night = time >= 13000 && time < 23000;
        if (night && camp == null && onGround()) {
            BlockPos at = blockPosition().relative(getDirection());
            if (level.getBlockState(at).isAir() && level.getBlockState(at.below()).isFaceSturdy(level, at.below(), net.minecraft.core.Direction.UP)) {
                level.setBlock(at, ModRegistry.HERB_BRAZIER.get().defaultBlockState(), Block.UPDATE_ALL);
                if (level.getBlockEntity(at) instanceof BrazierBlockEntity b) for (int i = 0; i < 4 && b.canTakeFuel(); i++) b.addFuel();
                camp = at;
                restrictTo(camp, 4);
                getNavigation().stop();
            }
        } else if (!night && camp != null) {
            breakCamp(level);
        }
    }

    private void breakCamp(ServerLevel level) {
        if (camp != null && level.getBlockState(camp).getBlock() instanceof HerbBrazierBlock) level.removeBlock(camp, false);
        camp = null;
        clearRestriction();
    }

    @Override
    public void remove(RemovalReason reason) {
        if (reason.shouldDestroy() && level() instanceof ServerLevel level) breakCamp(level);
        super.remove(reason);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (camp != null) tag.put("Camp", NbtUtils.writeBlockPos(camp));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        NbtUtils.readBlockPos(tag, "Camp").ifPresent(p -> camp = p);
    }
}
