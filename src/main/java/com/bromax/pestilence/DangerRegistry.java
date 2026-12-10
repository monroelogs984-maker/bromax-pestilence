package com.bromax.pestilence;

import com.bromax.pestilence.block.VotiveShrineBlock;
import com.bromax.pestilence.block.WatchLedgerBlock;
import com.bromax.pestilence.entity.DeathKnell;
import com.mojang.serialization.Codec;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

import static com.bromax.pestilence.ModRegistry.*;

/** Everything the 0.11 dangers add that is not gear (see GearRegistry): Knells, votives, the ledger, spoiled food. */
public final class DangerRegistry {
    private DangerRegistry() {}

    /** Forces class loading before the registers are handed to the bus. */
    static void init() {}

    // Hunt mark on players: how much the plague has noticed you (see world/Hunts).
    public static final DeferredHolder<net.neoforged.neoforge.attachment.AttachmentType<?>, AttachmentType<Integer>> HUNT_MARK = ATTACHMENTS.register("hunt_mark",
            () -> AttachmentType.builder(() -> 0).serialize(Codec.INT).copyOnDeath().build());
    public static final DeferredHolder<net.neoforged.neoforge.attachment.AttachmentType<?>, AttachmentType<Long>> HUNT_DAY = ATTACHMENTS.register("hunt_day",
            () -> AttachmentType.builder(() -> 0L).serialize(Codec.LONG).copyOnDeath().build());

    public static final DeferredHolder<MobEffect, MobEffect> MARKED = EFFECTS.register("marked",
            () -> new MobEffect(MobEffectCategory.HARMFUL, 0x3a2a30) {});

    public static final DeferredHolder<EntityType<?>, EntityType<DeathKnell>> DEATH_KNELL = ENTITIES.register("death_knell",
            () -> EntityType.Builder.of(DeathKnell::new, MobCategory.MONSTER).sized(0.9f, 2.2f).clientTrackingRange(10)
                    .build(Pestilence.MODID + ":death_knell"));

    public static final DeferredBlock<WatchLedgerBlock> WATCH_LEDGER = BLOCKS.register("watch_ledger", () -> new WatchLedgerBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5f).sound(SoundType.WOOD).noOcclusion().ignitedByLava()));
    public static final DeferredBlock<VotiveShrineBlock> VOTIVE_SHRINE = BLOCKS.register("votive_shrine", () -> new VotiveShrineBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(2.5f).sound(SoundType.STONE).noOcclusion()
                    .lightLevel(state -> state.getValue(VotiveShrineBlock.LIT) ? 12 : 0)));

    // What a Plague Zone does to a place (see world/ZoneDecay).
    public static final DeferredBlock<com.bromax.pestilence.block.ZoneGrowthBlock> PLAGUE_MOULD = BLOCKS.register("plague_mould",
            () -> new com.bromax.pestilence.block.ZoneGrowthBlock(com.bromax.pestilence.block.ZoneGrowthBlock.Kind.MOULD,
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(0.1f).sound(SoundType.MOSS_CARPET).ignitedByLava()
                            .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));
    public static final DeferredBlock<com.bromax.pestilence.block.ZoneGrowthBlock> PLAGUE_ASH = BLOCKS.register("plague_ash",
            () -> new com.bromax.pestilence.block.ZoneGrowthBlock(com.bromax.pestilence.block.ZoneGrowthBlock.Kind.ASH,
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(0.1f).sound(SoundType.SAND)
                            .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));
    public static final DeferredBlock<com.bromax.pestilence.block.PlagueScumBlock> PLAGUE_SCUM = BLOCKS.register("plague_scum",
            () -> new com.bromax.pestilence.block.PlagueScumBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).instabreak()
                    .sound(SoundType.SLIME_BLOCK).noOcclusion().noCollission().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));
    public static final DeferredBlock<net.minecraft.world.level.block.Block> ROTTEN_PLANKS = BLOCKS.register("rotten_planks",
            () -> new net.minecraft.world.level.block.Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BROWN).strength(0.8f, 1f)
                    .sound(SoundType.NETHER_WOOD).ignitedByLava()));
    public static final DeferredBlock<net.minecraft.world.level.block.Block> ROTTEN_HAY = BLOCKS.register("rotten_hay",
            () -> new net.minecraft.world.level.block.Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_GREEN).strength(0.5f)
                    .sound(SoundType.WET_GRASS).ignitedByLava()));
    public static final DeferredBlock<com.bromax.pestilence.block.RatBurrowBlock> RAT_BURROW = BLOCKS.register("rat_burrow",
            () -> new com.bromax.pestilence.block.RatBurrowBlock(BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(0.6f)
                    .sound(SoundType.ROOTED_DIRT)));
    // Infestation: the plague in the ground (see world/Infestation).
    public static final DeferredBlock<com.bromax.pestilence.block.InfestedBlock> INFESTED_DIRT = infested("infested_dirt", () -> net.minecraft.world.level.block.Blocks.DIRT, MapColor.TERRACOTTA_GRAY);
    public static final DeferredBlock<com.bromax.pestilence.block.InfestedBlock> INFESTED_STONE = infested("infested_stone", () -> net.minecraft.world.level.block.Blocks.STONE, MapColor.TERRACOTTA_GRAY);
    public static final DeferredBlock<com.bromax.pestilence.block.InfestedBlock> INFESTED_COBBLESTONE = infested("infested_cobblestone", () -> net.minecraft.world.level.block.Blocks.COBBLESTONE, MapColor.TERRACOTTA_GRAY);
    public static final DeferredBlock<com.bromax.pestilence.block.InfestedBlock> INFESTED_SAND = infested("infested_sand", () -> net.minecraft.world.level.block.Blocks.SAND, MapColor.TERRACOTTA_GRAY);
    public static final DeferredBlock<com.bromax.pestilence.block.InfestedBlock> INFESTED_GRAVEL = infested("infested_gravel", () -> net.minecraft.world.level.block.Blocks.GRAVEL, MapColor.TERRACOTTA_GRAY);
    public static final DeferredBlock<com.bromax.pestilence.block.InfestedBlock> INFESTED_MUD = infested("infested_mud", () -> net.minecraft.world.level.block.Blocks.MUD, MapColor.TERRACOTTA_GRAY);
    public static final DeferredBlock<com.bromax.pestilence.block.InfestedLogBlock> INFESTED_LOG = BLOCKS.register("infested_log",
            () -> new com.bromax.pestilence.block.InfestedLogBlock(BlockBehaviour.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.OAK_LOG).mapColor(MapColor.TERRACOTTA_GRAY)));
    public static final DeferredBlock<com.bromax.pestilence.block.PlagueFungusBlock> PLAGUE_FUNGUS = BLOCKS.register("plague_fungus",
            () -> new com.bromax.pestilence.block.PlagueFungusBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).noCollission().instabreak()
                    .sound(SoundType.FUNGUS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));
    public static final DeferredItem<?> INFESTED_DIRT_ITEM = ITEMS.registerSimpleBlockItem(INFESTED_DIRT);
    public static final DeferredItem<?> INFESTED_STONE_ITEM = ITEMS.registerSimpleBlockItem(INFESTED_STONE);
    public static final DeferredItem<?> INFESTED_COBBLESTONE_ITEM = ITEMS.registerSimpleBlockItem(INFESTED_COBBLESTONE);
    public static final DeferredItem<?> INFESTED_SAND_ITEM = ITEMS.registerSimpleBlockItem(INFESTED_SAND);
    public static final DeferredItem<?> INFESTED_GRAVEL_ITEM = ITEMS.registerSimpleBlockItem(INFESTED_GRAVEL);
    public static final DeferredItem<?> INFESTED_MUD_ITEM = ITEMS.registerSimpleBlockItem(INFESTED_MUD);
    public static final DeferredItem<?> INFESTED_LOG_ITEM = ITEMS.registerSimpleBlockItem(INFESTED_LOG);
    public static final DeferredItem<?> PLAGUE_FUNGUS_ITEM = ITEMS.registerSimpleBlockItem(PLAGUE_FUNGUS);

    private static DeferredBlock<com.bromax.pestilence.block.InfestedBlock> infested(String name, java.util.function.Supplier<net.minecraft.world.level.block.Block> original, MapColor colour) {
        return BLOCKS.register(name, () -> new com.bromax.pestilence.block.InfestedBlock(original,
                BlockBehaviour.Properties.ofFullCopy(original.get()).mapColor(colour)));
    }

    public static final DeferredItem<?> PLAGUE_MOULD_ITEM = ITEMS.registerSimpleBlockItem(PLAGUE_MOULD);
    public static final DeferredItem<?> PLAGUE_ASH_ITEM = ITEMS.registerSimpleBlockItem(PLAGUE_ASH);
    public static final DeferredItem<?> PLAGUE_SCUM_ITEM = ITEMS.register("plague_scum",
            () -> new net.minecraft.world.item.PlaceOnWaterBlockItem(PLAGUE_SCUM.get(), new Item.Properties()));
    public static final DeferredItem<?> ROTTEN_PLANKS_ITEM = ITEMS.registerSimpleBlockItem(ROTTEN_PLANKS);
    public static final DeferredItem<?> ROTTEN_HAY_ITEM = ITEMS.registerSimpleBlockItem(ROTTEN_HAY);
    public static final DeferredItem<?> RAT_BURROW_ITEM = ITEMS.registerSimpleBlockItem(RAT_BURROW);

    public static final DeferredItem<?> WATCH_LEDGER_ITEM = ITEMS.registerSimpleBlockItem(WATCH_LEDGER);
    public static final DeferredItem<?> VOTIVE_SHRINE_ITEM = ITEMS.registerSimpleBlockItem(VOTIVE_SHRINE);
    public static final DeferredItem<Item> TALLOW_VOTIVE = ITEMS.register("tallow_votive", () -> new com.bromax.pestilence.item.VotiveItem(new Item.Properties().stacksTo(16), 0));
    public static final DeferredItem<Item> HERBAL_VOTIVE = ITEMS.register("herbal_votive", () -> new com.bromax.pestilence.item.VotiveItem(new Item.Properties().stacksTo(16), 1));
    public static final DeferredItem<Item> HALLOWED_VOTIVE = ITEMS.register("hallowed_votive", () -> new com.bromax.pestilence.item.VotiveItem(new Item.Properties().stacksTo(16)
            .rarity(net.minecraft.world.item.Rarity.UNCOMMON), 2));

    /** Dropped by Forms; burned on a pyre it lowers the Pestilence, or it feeds Blightborn gear. */
    public static final DeferredItem<Item> FORM_REMAINS = ITEMS.register("form_remains", () -> new com.bromax.pestilence.item.FormRemainsItem(new Item.Properties()));

    // Spoiled food: what fishing brings up late on, and what an Afflicted blow turns your food into.
    public static final DeferredItem<Item> TAINTED_FISH = ITEMS.register("tainted_fish", () -> new com.bromax.pestilence.item.TaintedFoodItem(new Item.Properties()
            .food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.1f).build())));
    public static final DeferredItem<Item> TAINTED_RATIONS = ITEMS.register("tainted_rations", () -> new com.bromax.pestilence.item.TaintedFoodItem(new Item.Properties()
            .food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.1f).build())));

    public static final DeferredItem<Item> DEATH_KNELL_SPAWN_EGG = ITEMS.register("death_knell_spawn_egg",
            () -> new DeferredSpawnEggItem(DEATH_KNELL, 0x3a2e24, 0x8a7a5a, new Item.Properties()));
}
