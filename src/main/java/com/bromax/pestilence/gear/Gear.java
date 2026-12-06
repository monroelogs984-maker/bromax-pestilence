package com.bromax.pestilence.gear;

import com.bromax.pestilence.GearRegistry;
import com.bromax.pestilence.compat.Compat;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Set and trinket checks for the 0.11 gear, in one place. */
public final class Gear {
    private static final EquipmentSlot[] ARMOUR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private Gear() {}

    /** Worn as a curio (or, without Curios, in the offhand). */
    public static boolean wearing(LivingEntity entity, Item item) {
        return Compat.wearing(entity, item, false);
    }

    public static int hallowedPieces(LivingEntity entity) {
        int n = 0;
        for (EquipmentSlot slot : ARMOUR) if (entity.getItemBySlot(slot).getItem() instanceof HallowedArmorItem) n++;
        return n;
    }

    public static boolean hallowedSet(LivingEntity entity) {
        return hallowedPieces(entity) == 4;
    }

    public static int blightbornPieces(LivingEntity entity) {
        int n = 0;
        for (EquipmentSlot slot : ARMOUR) if (entity.getItemBySlot(slot).getItem() instanceof BlightbornArmorItem) n++;
        return n;
    }

    public static boolean blightbornSet(LivingEntity entity) {
        return blightbornPieces(entity) == 4;
    }

    public static boolean isHallowedWeapon(ItemStack stack) {
        return stack.getItem() instanceof HallowedWeaponItem;
    }

    /** Hits that hurt Death-Knells half as much again: the Ratcatcher's Bell worn, or a Hallowed Morning Star. */
    public static boolean ringsTheBell(Player player) {
        return wearing(player, GearRegistry.RATCATCHERS_BELL.get())
                || player.getMainHandItem().getItem() instanceof HallowedWeaponItem w && w.kind() == HallowedWeaponItem.Kind.MORNING_STAR;
    }

    /** Omens pass the wearer by. */
    public static boolean omenWarded(LivingEntity entity) {
        return wearing(entity, GearRegistry.RELIQUARY.get());
    }

    /** No world penalty to healing: the full Hallowed set. */
    public static boolean healingWarded(LivingEntity entity) {
        return hallowedSet(entity);
    }
}
