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
 * Hallowed arms, forged to fight the plague: half again as much harm to its creatures, every blow
 * strips what a Form has hardened against, and each has its own trick. The falchion is quick; the
 * morning star is slow and crushing, staggers Forms and rings Death-Knells to pieces; the bill
 * reaches far and sets the plague alight on a critical blow.
 */
public class HallowedWeaponItem extends SwordItem {
    public static final SimpleTier TIER = new SimpleTier(BlockTags.INCORRECT_FOR_IRON_TOOL, 900, 7f, 2.5f, 16,
            () -> Ingredient.of(GearRegistry.HALLOWED_STEEL.get()));

    public enum Kind { FALCHION, MORNING_STAR, BILL }

    private final Kind kind;

    public HallowedWeaponItem(Kind kind, Properties properties) {
        super(TIER, properties.attributes(attributes(kind)));
        this.kind = kind;
    }

    private static ItemAttributeModifiers attributes(Kind kind) {
        ItemAttributeModifiers base = switch (kind) {
            case FALCHION -> SwordItem.createAttributes(TIER, 3, -2.4f);
            case MORNING_STAR -> SwordItem.createAttributes(TIER, 6, -3.1f);
            case BILL -> SwordItem.createAttributes(TIER, 5, -2.9f);
        };
        if (kind != Kind.BILL) return base;
        return base.withModifierAdded(Attributes.ENTITY_INTERACTION_RANGE,
                new AttributeModifier(ResourceLocation.fromNamespaceAndPath("bromaxpestilence", "bill_reach"), 1.5, AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.MAINHAND);
    }

    public Kind kind() {
        return kind;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.bromaxpestilence.hallowed_weapon.desc").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable(getDescriptionId() + ".desc").withStyle(ChatFormatting.GRAY));
    }
}
