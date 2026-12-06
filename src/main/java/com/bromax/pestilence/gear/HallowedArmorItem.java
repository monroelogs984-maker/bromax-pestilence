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
 * Hallowed plate: a plague knight's harness of quicklimed steel. Every piece turns a share of the
 * plague's blows and counts as Doctor's Garb against contact; the Sallet's beak is a plague mask.
 * The full set keeps off Dread, Delirium, Rotting and corrosion and ignores the world's penalties to
 * healing. One GeckoLib model for all four (see ClientSetup).
 */
public class HallowedArmorItem extends ArmorItem implements GeoItem {
    /** Damage from plague creatures turned per piece worn. */
    public static final float PER_PIECE = 0.06f;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public HallowedArmorItem(Holder<ArmorMaterial> material, Type type, Properties properties) {
        super(material, type, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.bromaxpestilence.hallowed_armor.desc").withStyle(ChatFormatting.GRAY));
        if (getType() == Type.HELMET) tooltip.add(Component.translatable("item.bromaxpestilence.hallowed_sallet.mask").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.bromaxpestilence.hallowed_armor.set").withStyle(ChatFormatting.GOLD));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {}

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
