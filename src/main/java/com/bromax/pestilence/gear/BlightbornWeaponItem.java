package com.bromax.pestilence.gear;

import com.bromax.pestilence.GearRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.SimpleTier;

import java.util.List;

/**
 * Blightborn arms: living weapons that grow with what they kill (one more damage per stage) and
 * drink a little of each blow back into their wielder. The gnawblade is quick and drinks deepest;
 * the thresher's spore-heavy head rots what it strikes and weakens what stands near; the reaper
 * reaches far and feeds twice on every kill.
 */
public class BlightbornWeaponItem extends SwordItem implements Living.Alive {
    public static final SimpleTier TIER = new SimpleTier(BlockTags.INCORRECT_FOR_IRON_TOOL, 700, 6f, 2.0f, 12,
            () -> Ingredient.of(GearRegistry.BLIGHTMASS.get()));

    public enum Kind { GNAWBLADE, THRESHER, REAPER }

    private final Kind kind;

    public BlightbornWeaponItem(Kind kind, Properties properties) {
        super(TIER, properties.attributes(attributes(kind)));
        this.kind = kind;
    }

    private static ItemAttributeModifiers attributes(Kind kind) {
        ItemAttributeModifiers base = switch (kind) {
            case GNAWBLADE -> SwordItem.createAttributes(TIER, 3, -2.3f);
            case THRESHER -> SwordItem.createAttributes(TIER, 6, -3.2f);
            case REAPER -> SwordItem.createAttributes(TIER, 5, -3.0f);
        };
        if (kind != Kind.REAPER) return base;
        return base.withModifierAdded(Attributes.ENTITY_INTERACTION_RANGE,
                new AttributeModifier(ResourceLocation.fromNamespaceAndPath("bromaxpestilence", "reaper_reach"), 1.0, AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.MAINHAND);
    }

    public Kind kind() {
        return kind;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Living.tooltip(stack, tooltip);
        tooltip.add(Component.translatable("item.bromaxpestilence.blightborn_weapon.desc").withStyle(ChatFormatting.DARK_GREEN));
        tooltip.add(Component.translatable(getDescriptionId() + ".desc").withStyle(ChatFormatting.GRAY));
    }
}
