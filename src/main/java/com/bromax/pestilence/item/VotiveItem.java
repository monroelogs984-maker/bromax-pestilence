package com.bromax.pestilence.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** A votive candle: set on a Votive Shrine, it stills the Pestilence's growth for a while (see VotiveShrineBlock). */
public class VotiveItem extends Item {
    private final int tier;

    public VotiveItem(Properties properties, int tier) {
        super(properties);
        this.tier = tier;
    }

    public int tier() {
        return tier;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int minutes = com.bromax.pestilence.DangerConfig.perPhaseInt(com.bromax.pestilence.DangerConfig.VOTIVE_MINUTES.get(), tier);
        tooltip.add(Component.translatable("item.bromaxpestilence.votive.desc", minutes).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.bromaxpestilence.votive.cost").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
    }
}
