package com.bromax.pestilence.gear;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;

/**
 * Blightborn: armour that grew out of the plague and is still growing. It feeds on what its wearer
 * kills, gaining armour and toughness as it grows (see Living and Dangers.onItemAttributes). The
 * full set: the plague's lesser creatures take you for their own and leave you be unless struck,
 * and contact cannot sicken you; but you carry the plague to herds around you, burn easily, and
 * herb smoke starves it.
 */
public class BlightbornArmorItem extends ArmorItem implements GeoItem, Living.Alive {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public BlightbornArmorItem(Holder<ArmorMaterial> material, Type type, Properties properties) {
        super(material, type, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Living.tooltip(stack, tooltip);
        tooltip.add(Component.translatable("item.bromaxpestilence.blightborn_armor.desc").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.bromaxpestilence.blightborn_armor.set").withStyle(ChatFormatting.DARK_GREEN));
        tooltip.add(Component.translatable("item.bromaxpestilence.blightborn_armor.cost").withStyle(ChatFormatting.RED));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return super.isBarVisible(stack);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {}

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
