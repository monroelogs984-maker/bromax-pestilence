package com.bromax.pestilence.item;

import com.bromax.pestilence.Plague;
import com.bromax.pestilence.disease.Disease;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** Spoiled food: barely filling, and half the time it brings on dysentery. */
public class TaintedFoodItem extends Item {
    public TaintedFoodItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide && entity instanceof Player && level.random.nextBoolean()) Plague.infect(entity, Disease.DYSENTERY);
        return super.finishUsingItem(stack, level, entity);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.bromaxpestilence.tainted.desc").withStyle(ChatFormatting.DARK_GREEN));
    }
}
