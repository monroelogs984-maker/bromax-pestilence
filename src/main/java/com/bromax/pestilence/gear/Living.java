package com.bromax.pestilence.gear;

import com.bromax.pestilence.Pestilence;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Blightborn gear is alive. Each piece remembers how much it has fed (kills while it is worn or
 * held) and how sated it is. Feeding grows it through four stages (Dormant, Stirring, Hungering,
 * Ascendant) and mends it; worn, it slowly goes hungry, faster in herb smoke, which it hates. A
 * starving piece gives nothing but its base protection and gnaws at its wearer's own hunger.
 */
public final class Living {
    public static final int MAX_SATIETY = 100;
    private static final int[] STAGES = {0, 60, 200, 500};

    private Living() {}

    public interface Alive {}

    public static boolean isAlive(ItemStack stack) {
        return stack.getItem() instanceof Alive;
    }

    private static CompoundTag tag(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    public static int fed(ItemStack stack) {
        return tag(stack).getInt("fed");
    }

    /** New pieces start half sated. */
    public static int satiety(ItemStack stack) {
        CompoundTag t = tag(stack);
        return t.contains("satiety") ? t.getInt("satiety") : MAX_SATIETY / 2;
    }

    /** Growth stage 0 to 3 from what it has eaten, whatever its hunger. */
    public static int growth(ItemStack stack) {
        int f = fed(stack), s = 0;
        for (int i = 0; i < STAGES.length; i++) if (f >= STAGES[i]) s = i;
        return s;
    }

    /** The stage it is acting at: a starving piece acts Dormant. */
    public static int stage(ItemStack stack) {
        return satiety(stack) <= 0 ? 0 : growth(stack);
    }

    public static int nextStage(ItemStack stack) {
        int g = growth(stack);
        return g + 1 < STAGES.length ? STAGES[g + 1] : -1;
    }

    private static void edit(ItemStack stack, Consumer<CompoundTag> change) {
        CompoundTag t = tag(stack);
        if (!t.contains("satiety")) t.putInt("satiety", MAX_SATIETY / 2);
        change.accept(t);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(t));
    }

    /** Every living piece the player wears or holds (armour, main hand, worn trinkets). */
    public static List<ItemStack> carried(Player player) {
        List<ItemStack> out = new ArrayList<>();
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot == EquipmentSlot.OFFHAND || slot == EquipmentSlot.BODY) continue;
            ItemStack s = player.getItemBySlot(slot);
            if (isAlive(s)) out.add(s);
        }
        ItemStack trinket = com.bromax.pestilence.compat.Compat.worn(player, Living::isAlive);
        if (!trinket.isEmpty()) out.add(trinket);
        ItemStack off = player.getOffhandItem();
        if (isAlive(off) && !out.contains(off)) out.add(off);
        return out;
    }

    /** A kill: every living piece carried eats, grows and mends. */
    public static void feed(Player player, int amount) {
        for (ItemStack stack : carried(player)) {
            int before = growth(stack);
            edit(stack, t -> {
                t.putInt("fed", t.getInt("fed") + amount);
                t.putInt("satiety", Math.min(MAX_SATIETY, t.getInt("satiety") + 8 * amount));
            });
            if (stack.isDamaged()) stack.setDamageValue(Math.max(0, stack.getDamageValue() - 3 * amount));
            if (growth(stack) > before) {
                player.displayClientMessage(Component.translatable("message." + Pestilence.MODID + ".living_grows", stack.getHoverName(),
                        Component.translatable("living." + Pestilence.MODID + "." + growth(stack))).withStyle(ChatFormatting.DARK_GREEN), true);
                player.level().playSound(null, player.blockPosition(), SoundEvents.SCULK_BLOCK_SPREAD, SoundSource.PLAYERS, 1f, 0.7f);
            }
        }
    }

    /** Every 30 seconds: hunger sets in; starving pieces gnaw at their wearer. */
    public static void tick(Player player, boolean smoke) {
        int starving = 0;
        for (ItemStack stack : carried(player)) {
            int loss = smoke ? 5 : 1;
            int before = satiety(stack);
            edit(stack, t -> t.putInt("satiety", Math.max(0, t.getInt("satiety") - loss)));
            if (satiety(stack) <= 0) starving++;
            if (before > 0 && satiety(stack) <= 0) {
                player.displayClientMessage(Component.translatable("message." + Pestilence.MODID + ".living_starving", stack.getHoverName())
                        .withStyle(ChatFormatting.RED), true);
            }
        }
        if (starving > 0) player.causeFoodExhaustion(1.5f * starving);
    }

    public static void tooltip(ItemStack stack, List<Component> tooltip) {
        int sat = satiety(stack);
        int g = growth(stack), next = nextStage(stack);
        tooltip.add(Component.translatable("tooltip." + Pestilence.MODID + ".living_stage", Component.translatable("living." + Pestilence.MODID + "." + g))
                .withStyle(ChatFormatting.DARK_GREEN));
        tooltip.add(next < 0 ? Component.translatable("tooltip." + Pestilence.MODID + ".living_fed_max", fed(stack)).withStyle(ChatFormatting.GRAY)
                : Component.translatable("tooltip." + Pestilence.MODID + ".living_fed", fed(stack), next).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip." + Pestilence.MODID + ".living_satiety", sat, MAX_SATIETY)
                .withStyle(sat <= 0 ? ChatFormatting.RED : sat < 25 ? ChatFormatting.GOLD : ChatFormatting.GRAY));
    }
}
