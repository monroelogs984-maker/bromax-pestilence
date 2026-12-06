package com.bromax.pestilence.gear;

import com.bromax.pestilence.item.CharmItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** A worn trinket (Curios; without Curios, held in the offhand). Living trinkets also show their hunger. */
public class TrinketItem extends CharmItem {
    public TrinketItem(Properties properties, boolean foil) {
        super(properties, foil);
    }

    public static class Alive extends TrinketItem implements Living.Alive {
        public Alive(Properties properties) {
            super(properties, false);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            Living.tooltip(stack, tooltip);
            super.appendHoverText(stack, context, tooltip, flag);
        }
    }
}
