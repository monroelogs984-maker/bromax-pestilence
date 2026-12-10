package com.bromax.pestilence;

import com.bromax.pestilence.disease.Disease;
import com.bromax.pestilence.entity.DeathKnell;
import com.bromax.pestilence.entity.PhaseGated;
import com.bromax.pestilence.entity.afflicted.AfflictedMob;
import com.bromax.pestilence.entity.boss.PlagueBoss;
import com.bromax.pestilence.entity.form.FormMob;
import com.bromax.pestilence.entity.herald.HeraldMob;
import com.bromax.pestilence.gear.BlightbornArmorItem;
import com.bromax.pestilence.gear.BlightbornWeaponItem;
import com.bromax.pestilence.gear.Gear;
import com.bromax.pestilence.gear.HallowedArmorItem;
import com.bromax.pestilence.gear.HallowedQuarrelItem;
import com.bromax.pestilence.gear.HallowedWeaponItem;
import com.bromax.pestilence.gear.Living;
import com.bromax.pestilence.phase.Phase;
import com.bromax.pestilence.phase.PestilenceData;
import com.bromax.pestilence.world.Hunts;
import com.bromax.pestilence.world.Omens;
import com.bromax.pestilence.world.PlagueMemory;
import com.bromax.pestilence.world.SpawnBudget;
import com.bromax.pestilence.world.Tracker;
import com.bromax.pestilence.world.VillageOutbreaks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.ItemFishedEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.block.CropGrowEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Event hooks for the 0.11 dangers and gear: the spawn budget, the world-denial ladder, contagion
 * among herds, Death-Knells, the plague's memory, Hunts, Omens, Maturity, Plague Zones, fallen
 * villages' dread, attrition, and what the Hallowed and Blightborn gear and the trinkets do.
 */
public final class Dangers {
    private static final ResourceLocation MATURE_SPEED = Pestilence.id("mature_speed");
    private static final ResourceLocation MATURE_RANGE = Pestilence.id("mature_range");
    private static final ResourceLocation DREAD_HEALTH = Pestilence.id("dread_health");
    private static final ResourceLocation DREAD_DAMAGE = Pestilence.id("dread_damage");
    private static final ResourceLocation LIVING_ARMOR = Pestilence.id("living_armor");
    private static final ResourceLocation LIVING_TOUGHNESS = Pestilence.id("living_toughness");
    private static final ResourceLocation LIVING_DAMAGE = Pestilence.id("living_damage");
    private static final Map<UUID, Boolean> IN_ZONE = new HashMap<>();
    private static final Map<UUID, Integer> FOG = new HashMap<>();

    private Dangers() {}

    /** Anything that belongs to the plague: its creatures, Forms, Knells and bosses. */
    public static boolean isPlague(LivingEntity e) {
        return SpawnBudget.isPlagueMob(e);
    }

    // =============================================================================================
    // Spawning: the budget, swapping ordinary monsters, sick herds, empty fields near nests
    // =============================================================================================

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onFinalizeSpawn(FinalizeSpawnEvent event) {
        MobSpawnType type = event.getSpawnType();
        if (type != MobSpawnType.NATURAL && type != MobSpawnType.CHUNK_GENERATION) return;
        Mob mob = event.getEntity();
        ServerLevel level = event.getLevel().getLevel();
        int phase = PestilenceData.phase(level);
        BlockPos pos = BlockPos.containing(event.getX(), event.getY(), event.getZ());
        if (SpawnBudget.isPlagueMob(mob)) {
            if (mob instanceof PhaseGated gated && phase < gated.minPhase()) {
                event.setSpawnCancelled(true);
            } else if (mob.getType() == ModRegistry.PLAGUE_RAT.get() && phase < Phase.FULL_RATS && mob.getRandom().nextBoolean()) {
                event.setSpawnCancelled(true);
            } else if (type == MobSpawnType.NATURAL && !SpawnBudget.allow(level, pos)) {
                event.setSpawnCancelled(true);
            }
            return;
        }
        if (type != MobSpawnType.NATURAL || level.dimension() != Level.OVERWORLD) return;
        if (mob instanceof Animal animal) {
            if (DangerConfig.denial() && phase >= DangerConfig.ANIMAL_STOP_PHASE.get()
                    && Tracker.nestWithin(level, pos, DangerConfig.ANIMAL_STOP_RADIUS.get()) && !Tracker.inBrazier(level, pos)) {
                event.setSpawnCancelled(true);
                return;
            }
            if (DangerConfig.MOB_CONTAGION.get() && Plague.isHostAnimal(animal)
                    && mob.getRandom().nextDouble() < DangerConfig.perPhase(DangerConfig.SICK_SPAWNS.get(), phase)) {
                Plague.force(animal, Disease.BUBONIC, 0);
            }
            return;
        }
        if (DangerConfig.REPLACE_VANILLA.get() && SpawnBudget.replaceable(mob) && SpawnBudget.underBudget(level, pos)) {
            double r = SpawnBudget.ratio(level, pos);
            if (mob.getRandom().nextDouble() >= Math.min(0.9, 1.5 * r / (1 + r))) return;
            Mob sub = SpawnBudget.replacement(level, pos);
            if (sub == null || !SpawnBudget.allow(level, pos)) {
                if (sub != null) sub.discard();
                return;
            }
            sub.moveTo(event.getX(), event.getY(), event.getZ(), mob.getYRot(), 0f);
            sub.finalizeSpawn(level, event.getDifficulty(), MobSpawnType.NATURAL, null);
            level.addFreshEntity(sub);
            event.setSpawnCancelled(true);
        }
    }

    // =============================================================================================
    // World denial
    // =============================================================================================

    /** Late phases: the catch comes up rotten (but not beside a lit brazier). */
    @SubscribeEvent
    public static void onFished(ItemFishedEvent event) {
        Player player = event.getEntity();
        if (!DangerConfig.denial() || !(player.level() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) return;
        FishingHook hook = event.getHookEntity();
        if (Tracker.inBrazier(level, hook.blockPosition())) return;
        double chance = DangerConfig.perPhase(DangerConfig.FISHING_ROT.get(), PestilenceData.phase(level));
        if (chance <= 0 || level.random.nextDouble() >= chance) return;
        event.setCanceled(true);
        ItemEntity item = new ItemEntity(level, hook.getX(), hook.getY(), hook.getZ(), new ItemStack(DangerRegistry.TAINTED_FISH.get()));
        double dx = player.getX() - hook.getX(), dy = player.getY() - hook.getY(), dz = player.getZ() - hook.getZ();
        item.setDeltaMovement(dx * 0.1, dy * 0.1 + Math.sqrt(Math.sqrt(dx * dx + dy * dy + dz * dz)) * 0.08, dz * 0.1);
        level.addFreshEntity(item);
        player.displayClientMessage(Component.translatable("message." + Pestilence.MODID + ".fishing_rot").withStyle(ChatFormatting.DARK_GREEN), true);
    }

    /** Late phases: crops falter (not within a brazier's circle). */
    @SubscribeEvent
    public static void onCropGrow(CropGrowEvent.Pre event) {
        if (!DangerConfig.denial() || !(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) return;
        double chance = DangerConfig.perPhase(DangerConfig.CROP_STUNT.get(), PestilenceData.phase(level));
        if (chance > 0 && level.random.nextDouble() < chance && !Tracker.inBrazier(level, event.getPos())) {
            event.setResult(CropGrowEvent.Pre.Result.DO_NOT_GROW);
        }
    }

    /** Late phases: sick beasts and the Afflicted yield no food. */
    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        LivingEntity e = event.getEntity();
        if (!DangerConfig.denial() || !(e.level() instanceof ServerLevel level)) return;
        if (PestilenceData.phase(level) < DangerConfig.NO_LOOT_PHASE.get()) return;
        boolean sickBeast = Plague.isSick(e) && !Plague.isPerson(e);
        if (!sickBeast && !(e instanceof AfflictedMob && !(e instanceof HeraldMob))) return;
        event.getDrops().removeIf(item -> item.getItem().has(DataComponents.FOOD));
    }

    /** Healing suffers: everywhere at the last phase, and at the core of a Plague Zone; the festering Omen halves it. */
    @SubscribeEvent
    public static void onHeal(LivingHealEvent event) {
        if (!(event.getEntity() instanceof Player player) || !(player.level() instanceof ServerLevel level)) return;
        float factor = 1f;
        if (DangerConfig.denial() && level.dimension() == Level.OVERWORLD && !Gear.healingWarded(player)) {
            int phase = PestilenceData.phase(level);
            boolean world = phase >= DangerConfig.HEAL_PENALTY_PHASE.get() && !Tracker.inBrazier(level, player.blockPosition());
            boolean core = DangerConfig.ZONES.get() && phase >= DangerConfig.ZONE_PENALTY_PHASE.get() && Tracker.inZoneCore(level, player.blockPosition());
            if (world || core) factor *= (float) (1 - DangerConfig.HEAL_PENALTY.get());
        }
        if (Omens.active(level.getServer()) == Omens.Omen.WOUNDS_FESTER && !Gear.omenWarded(player)) factor *= 0.5f;
        if (factor < 1f) event.setAmount(event.getAmount() * factor);
    }

    // =============================================================================================
    // Deaths: Knells, Hunt marks, living gear feeding, the brooch
    // =============================================================================================

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        LivingEntity dead = event.getEntity();
        if (!(dead.level() instanceof ServerLevel level)) return;
        if (isPlague(dead) && !(dead instanceof DeathKnell) && !(dead instanceof PlagueBoss)
                && !(dead instanceof com.bromax.pestilence.entity.PlagueRat) && !(dead instanceof com.bromax.pestilence.entity.vermin.VerminCloud)) {
            DeathKnell.maybeRaise(level, dead);
        }
        if (!(event.getSource().getEntity() instanceof ServerPlayer killer)) return;
        if (isPlague(dead)) {
            int mark = dead instanceof PlagueBoss ? 5 : dead instanceof FormMob || dead instanceof DeathKnell ? 3 : 1;
            Hunts.add(killer, mark);
            if (Gear.wearing(killer, GearRegistry.MOURNING_BROOCH.get()) && !killer.getCooldowns().isOnCooldown(GearRegistry.MOURNING_BROOCH.get())) {
                killer.heal(2f);
                killer.getCooldowns().addCooldown(GearRegistry.MOURNING_BROOCH.get(), 40);
            }
        }
        // Living gear eats what its bearer kills: anything living, twice over for the reaper's harvest.
        int meal = dead instanceof Animal ? 1 : 2;
        if (killer.getMainHandItem().getItem() instanceof BlightbornWeaponItem w && w.kind() == BlightbornWeaponItem.Kind.REAPER) meal *= 2;
        if (!Living.carried(killer).isEmpty()) Living.feed(killer, meal);
    }

    // =============================================================================================
    // Damage: gear bonuses, the plague's memory, Omens, the Blightborn's thirst
    // =============================================================================================

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        var source = event.getSource();
        // Hallowed quarrels: a third more against the plague, and they set it burning.
        if (source.getDirectEntity() != null && source.getDirectEntity().getPersistentData().getBoolean(HallowedQuarrelItem.TAG) && isPlague(target)) {
            event.setAmount(event.getAmount() * 1.35f);
            target.igniteForSeconds(3);
        }
        // An Afflicted llama's spit: it stings, sours the stomach, and may carry the sickness.
        if (source.getDirectEntity() != null && source.getDirectEntity().getPersistentData().getBoolean(com.bromax.pestilence.entity.afflicted.AfflictedLlama.SPIT_TAG)) {
            event.setAmount(Math.max(event.getAmount(), 3f));
            target.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0));
            target.addEffect(new MobEffectInstance(MobEffects.HUNGER, 200, 0));
            Plague.tryContactInfect(target, PestConfig.AFFLICTED_BITE_CHANCE.get(), Disease.SEPTICEMIC);
        }
        if (source.getEntity() instanceof Player player && source.getDirectEntity() == player) {
            ItemStack weapon = player.getMainHandItem();
            if (weapon.getItem() instanceof HallowedWeaponItem hw && isPlague(target)) {
                event.setAmount(event.getAmount() * 1.5f);
                if (hw.kind() == HallowedWeaponItem.Kind.MORNING_STAR && target instanceof FormMob) {
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2));
                }
                if (hw.kind() == HallowedWeaponItem.Kind.BILL && player.fallDistance > 0 && !player.onGround()) target.igniteForSeconds(4);
            }
            if (Omens.active(player.getServer()) == Omens.Omen.BLADES_DULL && !Gear.omenWarded(player) && weapon.isDamageableItem()) {
                weapon.hurtAndBreak(2, player, EquipmentSlot.MAINHAND);
            }
        }
        // Heralds shrug off a share of the harm the plague has learned.
        if (target instanceof HeraldMob && !(target instanceof PlagueBoss) && target.level() instanceof ServerLevel level) {
            FormMob.Harm learned = PlagueMemory.learned(level.getServer());
            if (learned != null && learned == FormMob.harmOf(source)) event.setAmount(event.getAmount() * 0.85f);
        }
        // Hallowed plate turns the plague's blows; Blightborn burns.
        if (source.getEntity() instanceof LivingEntity attacker && isPlague(attacker)) {
            int pieces = Gear.hallowedPieces(target);
            if (pieces > 0) event.setAmount(event.getAmount() * (1 - HallowedArmorItem.PER_PIECE * pieces));
        }
        if (source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE) && Gear.blightbornSet(target)) event.setAmount(event.getAmount() * 1.5f);
    }

    @SubscribeEvent
    public static void onDamaged(LivingDamageEvent.Post event) {
        LivingEntity target = event.getEntity();
        if (!(target.level() instanceof ServerLevel level)) return;
        var source = event.getSource();
        float dealt = event.getNewDamage();
        if (source.getEntity() instanceof Player player) {
            if (isPlague(target) && !(target instanceof DeathKnell)) {
                FormMob.Harm harm = FormMob.harmOf(source);
                if (harm != null) PlagueMemory.get(level.getServer()).record(level.getServer(), harm);
            }
            if (source.getDirectEntity() == player) {
                ItemStack weapon = player.getMainHandItem();
                if (weapon.getItem() instanceof BlightbornWeaponItem bw) {
                    int stage = Living.stage(weapon);
                    float drink = dealt * (bw.kind() == BlightbornWeaponItem.Kind.GNAWBLADE ? 0.06f : 0.03f) * (1 + stage);
                    if (drink > 0) player.heal(drink);
                    if (bw.kind() == BlightbornWeaponItem.Kind.THRESHER) {
                        target.addEffect(new MobEffectInstance(ModRegistry.ROTTING, 100, 1));
                        for (LivingEntity near : level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(2),
                                e -> e != player && e != target && e instanceof net.minecraft.world.entity.monster.Enemy)) {
                            near.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
                        }
                        level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, target.getX(), target.getY(0.6), target.getZ(), 12, 0.6, 0.4, 0.6, 0.01);
                    }
                }
                if (Gear.wearing(player, GearRegistry.GNAWING_RING.get()) && dealt > 0) {
                    player.heal(dealt * 0.08f);
                    player.causeFoodExhaustion(0.5f);
                }
            }
        }
        // The Mould Garland bursts when its wearer is near death.
        if (target instanceof Player player && player.isAlive() && player.getHealth() < player.getMaxHealth() * 0.3f
                && Gear.wearing(player, GearRegistry.MOULD_GARLAND.get()) && !player.getCooldowns().isOnCooldown(GearRegistry.MOULD_GARLAND.get())) {
            player.heal(6f);
            player.getCooldowns().addCooldown(GearRegistry.MOULD_GARLAND.get(), 1800);
            for (LivingEntity near : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(4),
                    e -> e != player && e instanceof net.minecraft.world.entity.monster.Enemy)) {
                near.addEffect(new MobEffectInstance(ModRegistry.ROTTING, 120, 0));
            }
            level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, player.getX(), player.getY(0.5), player.getZ(), 60, 1.5, 0.8, 1.5, 0.02);
            level.playSound(null, player.blockPosition(), SoundEvents.MOSS_BREAK, SoundSource.PLAYERS, 1.5f, 0.6f);
        }
    }

    /** Called from the plague's creatures when a blow lands: spoiled food, worn armour, weariness. */
    public static void attrition(LivingEntity attacker, LivingEntity target) {
        if (!(target instanceof Player player) || player.isCreative()) return;
        if (attacker instanceof FormMob form && (attacker instanceof com.bromax.pestilence.entity.form.Blackened || attacker instanceof com.bromax.pestilence.entity.form.Mouldhusk)
                && !Gear.hallowedSet(player)) {
            int wear = DangerConfig.CORROSION.get() * form.tier();
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack armour = player.getItemBySlot(slot);
                if (!armour.isEmpty() && armour.isDamageableItem()) armour.hurtAndBreak(wear, player, slot);
            }
        }
        if (attacker instanceof HeraldMob) player.causeFoodExhaustion(DangerConfig.HERALD_EXHAUSTION.get().floatValue());
        if (attacker instanceof AfflictedMob && !(attacker instanceof PlagueBoss) && !Gear.wearing(player, GearRegistry.PHYSICIANS_SATCHEL.get())
                && player.getRandom().nextDouble() < DangerConfig.TAINT_CHANCE.get()) {
            taint(player, 1 + player.getRandom().nextInt(3));
        }
    }

    private static void taint(Player player, int count) {
        var inv = player.getInventory();
        int spoiled = 0;
        for (int tries = 0; tries < 12 && spoiled < count; tries++) {
            int slot = player.getRandom().nextInt(inv.items.size());
            ItemStack s = inv.items.get(slot);
            if (s.isEmpty() || !s.has(DataComponents.FOOD) || s.is(DangerRegistry.TAINTED_RATIONS.get()) || s.is(DangerRegistry.TAINTED_FISH.get())) continue;
            s.shrink(1);
            ItemStack bad = new ItemStack(DangerRegistry.TAINTED_RATIONS.get());
            if (!inv.add(bad)) player.drop(bad, false);
            spoiled++;
        }
        if (spoiled > 0) {
            player.displayClientMessage(Component.translatable("message." + Pestilence.MODID + ".food_tainted", spoiled).withStyle(ChatFormatting.DARK_GREEN), true);
        }
    }

    /** Remedies heal more with the Physician's Satchel worn. */
    @SubscribeEvent
    public static void onFinishUsing(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity() instanceof Player p && !p.level().isClientSide && event.getItem().getItem() instanceof com.bromax.pestilence.item.RemedyItem
                && Gear.wearing(p, GearRegistry.PHYSICIANS_SATCHEL.get())) {
            p.heal(4f);
        }
    }

    // =============================================================================================
    // Living gear: growth shows as armour, toughness and damage
    // =============================================================================================

    @SubscribeEvent
    public static void onItemAttributes(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.getItem() instanceof BlightbornArmorItem armour) {
            int stage = Living.stage(stack);
            if (stage <= 0) return;
            EquipmentSlotGroup group = EquipmentSlotGroup.bySlot(armour.getEquipmentSlot());
            int extra = (stage >= 2 ? 1 : 0) + (stage >= 3 ? 1 : 0);
            if (extra > 0) event.addModifier(Attributes.ARMOR, new AttributeModifier(LIVING_ARMOR.withSuffix("_" + armour.getType().getName()), extra, AttributeModifier.Operation.ADD_VALUE), group);
            event.addModifier(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(LIVING_TOUGHNESS.withSuffix("_" + armour.getType().getName()), 0.5 * stage, AttributeModifier.Operation.ADD_VALUE), group);
        } else if (stack.getItem() instanceof BlightbornWeaponItem) {
            int stage = Living.stage(stack);
            if (stage > 0) event.addModifier(Attributes.ATTACK_DAMAGE, new AttributeModifier(LIVING_DAMAGE, stage, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        }
    }

    // =============================================================================================
    // Afflictions the gear and trinkets keep off
    // =============================================================================================

    @SubscribeEvent
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        var effect = event.getEffectInstance().getEffect();
        LivingEntity e = event.getEntity();
        boolean ward = false;
        if (effect.is(ModRegistry.DREAD) || effect.is(ModRegistry.DELIRIUM)) {
            ward = Gear.hallowedSet(e) || Gear.wearing(e, GearRegistry.ABRACADABRA_AMULET.get());
        } else if (effect.is(ModRegistry.ROTTING)) {
            ward = Gear.hallowedSet(e) || Gear.wearing(e, GearRegistry.TOADSTONE_RING.get());
        } else if (effect.is(MobEffects.POISON)) {
            ward = Gear.wearing(e, GearRegistry.TOADSTONE_RING.get());
        }
        if (ward) event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    /** The Blightborn set's lesser kin leave you be until struck; the Ratcatcher's Bell keeps vermin off. */
    @SubscribeEvent
    public static void onChangeTarget(LivingChangeTargetEvent event) {
        if (!(event.getNewAboutToBeSetTarget() instanceof Player player) || !(event.getEntity() instanceof Mob mob)) return;
        boolean vermin = mob instanceof com.bromax.pestilence.entity.PlagueRat || mob instanceof com.bromax.pestilence.entity.vermin.RatSwarm;
        if (vermin && Gear.wearing(player, GearRegistry.RATCATCHERS_BELL.get())) {
            event.setCanceled(true);
            return;
        }
        if ((mob instanceof AfflictedMob && !(mob instanceof PlagueBoss) || vermin) && Gear.blightbornSet(player) && mob.getLastHurtByMob() != player) {
            event.setCanceled(true);
        }
    }

    // =============================================================================================
    // Entities joining: Maturity, fallen villages' dread
    // =============================================================================================

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof Mob mob)) return;
        if (!(mob instanceof AfflictedMob) && !(mob instanceof FormMob)) return;
        if (mob instanceof PlagueBoss) return;
        int step = DangerConfig.MATURITY.get() ? PestilenceData.get(level.getServer()).maturity() : 0;
        if (step >= 1) addModifier(mob, Attributes.MOVEMENT_SPEED, MATURE_SPEED, 0.12, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        if (step >= 4) addModifier(mob, Attributes.FOLLOW_RANGE, MATURE_RANGE, 0.5, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        if (mob instanceof AfflictedMob a) a.mature(step);
        if (mob instanceof FormMob f) f.mature(step);
        if (!event.loadedFromDisk() && mob instanceof AfflictedMob && DangerConfig.FALLEN_GROWTH.get()) {
            int dread = VillageOutbreaks.get(level.getServer()).dreadNear(mob.blockPosition(), 64);
            if (dread > 0) {
                double buff = dread * DangerConfig.FALLEN_BUFF_PER_POINT.get();
                addModifier(mob, Attributes.MAX_HEALTH, DREAD_HEALTH, buff, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
                addModifier(mob, Attributes.ATTACK_DAMAGE, DREAD_DAMAGE, buff, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
                mob.setHealth(mob.getMaxHealth());
            }
        }
    }

    private static void addModifier(Mob mob, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute,
                                    ResourceLocation id, double amount, AttributeModifier.Operation op) {
        var inst = mob.getAttribute(attribute);
        if (inst != null && !inst.hasModifier(id)) inst.addPermanentModifier(new AttributeModifier(id, amount, op));
    }

    // =============================================================================================
    // Burning Form Remains on a pyre
    // =============================================================================================

    @SubscribeEvent
    public static void onUseOnBlock(PlayerInteractEvent.RightClickBlock event) {
        ItemStack stack = event.getItemStack();
        if (!stack.is(DangerRegistry.FORM_REMAINS.get())) return;
        var state = event.getLevel().getBlockState(event.getPos());
        if (!(state.getBlock() instanceof com.bromax.pestilence.block.PyreBlock) || !state.getValue(com.bromax.pestilence.block.PyreBlock.LIT)) return;
        event.setCanceled(true);
        event.setCancellationResult(net.minecraft.world.InteractionResult.sidedSuccess(event.getLevel().isClientSide));
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        int n = stack.getCount();
        Plague.addPoints(level, DangerConfig.POINTS_REMAINS_BURNED.get() * n);
        com.bromax.pestilence.disease.Consecration.deed(event.getEntity(), com.bromax.pestilence.disease.Consecration.BURN * n);
        stack.shrink(n);
        BlockPos p = event.getPos();
        level.sendParticles(ParticleTypes.LARGE_SMOKE, p.getX() + 0.5, p.getY() + 1, p.getZ() + 0.5, 20 + 5 * n, 0.4, 0.6, 0.4, 0.02);
        level.sendParticles(ParticleTypes.FLAME, p.getX() + 0.5, p.getY() + 0.8, p.getZ() + 0.5, 10 + 2 * n, 0.3, 0.3, 0.3, 0.02);
        level.playSound(null, p, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 1f, 0.6f);
        event.getEntity().displayClientMessage(Component.translatable("message." + Pestilence.MODID + ".remains_burned", n).withStyle(ChatFormatting.DARK_GREEN), true);
    }

    // =============================================================================================
    // Ticking
    // =============================================================================================

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        var server = event.getServer();
        if (server.getTickCount() % 20 != 0) return;
        Omens.get(server).tick(server);
        PlagueMemory.get(server).tick(server);
        if (server.getTickCount() % 100 == 0 && Omens.active(server) == Omens.Omen.DEAD_WALK_FASTER) {
            ServerLevel overworld = server.overworld();
            for (ServerPlayer p : overworld.players()) {
                for (LivingEntity e : overworld.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(48), Dangers::isPlague)) {
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 0, true, true));
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator()) return;
        ServerLevel level = player.serverLevel();
        int t = player.tickCount;
        if (t % 600 == 0 && !Living.carried(player).isEmpty()) Living.tick(player, Tracker.inBrazier(level, player.blockPosition()));
        if (t % 100 == 0) tickTrinkets(level, player);
        if (level.dimension() != Level.OVERWORLD) {
            if (t % 40 == 0 && FOG.getOrDefault(player.getUUID(), 0) != 0) {
                FOG.put(player.getUUID(), 0);
                IN_ZONE.put(player.getUUID(), false);
                com.bromax.pestilence.world.ZoneFog.send(player, 0);
            }
            return;
        }
        if (t % 20 == 0) Hunts.tick(level, player);
        com.bromax.pestilence.world.Scourges.tick(level, player);
        com.bromax.pestilence.world.Carts.tick(level, player);
        com.bromax.pestilence.world.Allies.tick(level, player);
        if (t % 40 == 0 && DangerConfig.ZONES.get()) tickZone(level, player);
        if (t % 10 == 0 && Gear.wearing(player, GearRegistry.PILGRIMS_LANTERN.get())) reveal(level, player);
        if (t % 100 == 0 && Omens.active(level.getServer()) == Omens.Omen.FOOD_SOURS && !Gear.omenWarded(player)) {
            player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 120, 0, true, true));
        }
        if (t % 600 == 0 && Gear.blightbornSet(player)) carry(level, player);
    }

    private static void tickTrinkets(ServerLevel level, ServerPlayer player) {
        // the Bezoar Stone draws out poisons: they wear off twice as fast
        if (Gear.wearing(player, GearRegistry.BEZOAR_STONE.get())) {
            for (var effect : java.util.List.of(MobEffects.POISON, MobEffects.WITHER, ModRegistry.ROTTING, ModRegistry.DELIRIUM)) {
                MobEffectInstance had = player.getEffect(effect);
                if (had == null || had.isInfiniteDuration()) continue;
                player.removeEffect(effect);
                if (had.getDuration() > 100) player.addEffect(new MobEffectInstance(effect, had.getDuration() - 100, had.getAmplifier(), had.isAmbient(), had.isVisible(), had.showIcon()));
            }
        }
        ItemStack seed = com.bromax.pestilence.compat.Compat.worn(player, s -> s.is(GearRegistry.BLIGHT_SEED.get()));
        if (seed.isEmpty() && player.getOffhandItem().is(GearRegistry.BLIGHT_SEED.get())) seed = player.getOffhandItem();
        if (!seed.isEmpty() && Living.stage(seed) > 0 && player.getHealth() < player.getMaxHealth()) {
            player.heal(Living.stage(seed) >= 3 ? 2f : 1f);
        }
    }

    /** Entering and leaving a Plague Zone is announced; its edge shows as drifting ash. */
    private static void tickZone(ServerLevel level, ServerPlayer player) {
        BlockPos pos = player.blockPosition();
        var zone = Tracker.zoneAt(level, pos);
        boolean inside = zone.isPresent() && !Tracker.inBrazier(level, pos);
        int depth = !inside ? 0 : Tracker.inZoneCore(level, pos) ? 2 : 1;
        Integer was = FOG.put(player.getUUID(), depth);
        if (was == null || was != depth) com.bromax.pestilence.world.ZoneFog.send(player, depth);
        Boolean before = IN_ZONE.put(player.getUUID(), inside);
        if (before != null && before != inside) {
            player.displayClientMessage(Component.translatable("message." + Pestilence.MODID + (inside ? ".zone_enter" : ".zone_leave"))
                    .withStyle(inside ? ChatFormatting.DARK_RED : ChatFormatting.DARK_GREEN), true);
            if (inside) player.playNotifySound(SoundEvents.AMBIENT_CAVE.value(), SoundSource.AMBIENT, 0.6f, 0.6f);
        }
        double range = Gear.wearing(player, GearRegistry.PILGRIMS_LANTERN.get()) ? 64 : 32;
        for (Tracker.Zone z : Tracker.zonesNear(level, pos, range)) {
            double angle = Math.atan2(pos.getZ() - z.centre().getZ(), pos.getX() - z.centre().getX());
            for (int i = -6; i <= 6; i++) {
                double a = angle + i * (6.0 / z.radius());
                int x = Mth.floor(z.centre().getX() + Math.cos(a) * z.radius()), zz = Mth.floor(z.centre().getZ() + Math.sin(a) * z.radius());
                int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, zz);
                level.sendParticles(player, ParticleTypes.ASH, true, x + 0.5, y + 1.2, zz + 0.5, 6, 0.6, 0.8, 0.6, 0);
            }
        }
        if (inside && Tracker.inZoneCore(level, pos) && level.random.nextInt(3) == 0) {
            level.sendParticles(player, ParticleTypes.MYCELIUM, true, player.getX(), player.getY() + 1, player.getZ(), 20, 4, 2, 4, 0);
        }
    }

    /** The Pilgrim's Lantern: pale flames over every plague creature within 20 blocks, seen by the wearer alone. */
    private static void reveal(ServerLevel level, ServerPlayer player) {
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(20), Dangers::isPlague)) {
            level.sendParticles(player, ParticleTypes.SOUL_FIRE_FLAME, true, e.getX(), e.getY() + e.getBbHeight() + 0.3, e.getZ(), 1, 0.1, 0.05, 0.1, 0);
        }
    }

    /** A full Blightborn set carries the plague: now and then a beast near you sickens. */
    private static void carry(ServerLevel level, ServerPlayer player) {
        var hosts = level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(8), e -> Plague.isHostAnimal(e) && Plague.canCatch(e));
        if (hosts.isEmpty() || level.random.nextInt(3) != 0) return;
        Plague.infect(hosts.get(level.random.nextInt(hosts.size())), Disease.BUBONIC);
    }

    @SubscribeEvent
    public static void onLogout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        FOG.remove(event.getEntity().getUUID());
        IN_ZONE.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        SpawnBudget.clear();
        Hunts.clear();
        IN_ZONE.clear();
        FOG.clear();
    }

    /** The Physician's Satchel and other remedies-related trinkets keep this for tooltips. */
    public static boolean isArmour(ItemStack stack) {
        return stack.getItem() instanceof ArmorItem;
    }

    @SuppressWarnings("unused")
    private static AABB box(BlockPos pos, double r) {
        return new AABB(pos).inflate(r);
    }
}
