package com.bromax.pestilence.client;

import com.bromax.pestilence.ModRegistry;
import com.bromax.pestilence.Pestilence;
import com.bromax.pestilence.item.GarbItem;
import com.bromax.pestilence.item.PlagueMaskItem;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.model.DefaultedItemGeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

import net.minecraft.world.entity.Entity;

@EventBusSubscriber(modid = Pestilence.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    private ClientSetup() {}

    private static <T extends com.bromax.pestilence.entity.scourge.ScourgeMob> void scourge(EntityRenderersEvent.RegisterRenderers event,
            net.minecraft.world.entity.EntityType<T> type, String model, float scale) {
        event.registerEntityRenderer(type, ctx -> new PlagueRenderers.Scourge<>(ctx, model, scale));
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        geo(event, ModRegistry.PLAGUE_RAT.get(), "plague_rat", 1f);
        // Humanoids are authored at 1px = 1/16 block; 0.9375 is the vanilla humanoid render scale.
        geo(event, ModRegistry.PLAGUE_DOCTOR.get(), "plague_doctor", 0.9375f);
        geo(event, ModRegistry.AFFLICTED_COW.get(), "afflicted_cow", 1f);
        geo(event, ModRegistry.AFFLICTED_PIG.get(), "afflicted_pig", 1f);
        geo(event, ModRegistry.AFFLICTED_SHEEP.get(), "afflicted_sheep", 1f);
        geo(event, ModRegistry.AFFLICTED_CHICKEN.get(), "afflicted_chicken", 1f);
        geo(event, ModRegistry.AFFLICTED_HORSE.get(), "afflicted_horse", 1f);
        geo(event, ModRegistry.AFFLICTED_WOLF.get(), "afflicted_wolf", 1f);
        geo(event, ModRegistry.AFFLICTED_VILLAGER.get(), "afflicted_villager", 0.9375f);
        geo(event, ModRegistry.PLAGUE_BEARER.get(), "plague_bearer", 1.05f);
        geo(event, ModRegistry.GRAVEDIGGER.get(), "gravedigger", 0.9375f);
        geo(event, ModRegistry.FLAGELLANT.get(), "flagellant", 0.9375f);
        geo(event, ModRegistry.CENSER_MONK.get(), "censer_monk", 0.9375f);
        geo(event, ModRegistry.RATCATCHER.get(), "ratcatcher", 0.9375f);
        geo(event, ModRegistry.MOURNER.get(), "mourner", 0.9375f);
        geo(event, ModRegistry.BONE_COLLECTOR.get(), "bone_collector", 0.9375f);
        geo(event, ModRegistry.PUSTULE.get(), "pustule", 1f);
        geo(event, ModRegistry.SEWER_RAT.get(), "sewer_rat", 1.5f);
        geo(event, ModRegistry.BLOATED_RAT.get(), "bloated_rat", 1f);
        geo(event, ModRegistry.RAT_SWARM.get(), "rat_swarm", 1f);
        geo(event, ModRegistry.CARRION_CROW.get(), "carrion_crow", 1f);
        geo(event, ModRegistry.RAT_KING.get(), "rat_king", 1f);
        geo(event, ModRegistry.GRAVEWARDEN.get(), "gravewarden", 1.3f);
        geo(event, ModRegistry.PALE_RIDER.get(), "pale_rider", 1.1f);
        geo(event, ModRegistry.BLACK_BLOOM.get(), "black_bloom", 1.8f);
        event.registerEntityRenderer(com.bromax.pestilence.DangerRegistry.DEATH_KNELL.get(), PlagueRenderers.Knell::new);
        geo(event, com.bromax.pestilence.RosterRegistry.AFFLICTED_FOX.get(), "afflicted_fox", 1f);
        geo(event, com.bromax.pestilence.RosterRegistry.AFFLICTED_GOAT.get(), "afflicted_goat", 1f);
        geo(event, com.bromax.pestilence.RosterRegistry.AFFLICTED_LLAMA.get(), "afflicted_llama", 1f);
        geo(event, com.bromax.pestilence.RosterRegistry.HERALD_CAPTAIN.get(), "herald_captain", 0.9375f);
        geo(event, com.bromax.pestilence.RosterRegistry.PENITENT.get(), "penitent", 0.9375f);
        geo(event, com.bromax.pestilence.RosterRegistry.PLAGUE_ALCHEMIST.get(), "plague_alchemist", 0.9375f);
        geo(event, com.bromax.pestilence.RosterRegistry.BODY_SNATCHER.get(), "body_snatcher", 0.9375f);
        geo(event, com.bromax.pestilence.RosterRegistry.BLOATED_CARP.get(), "bloated_carp", 1f);
        geo(event, com.bromax.pestilence.RosterRegistry.CARRION_KITE.get(), "carrion_kite", 1f);
        event.registerEntityRenderer(ModRegistry.MIASMA_WRAITH.get(), PlagueRenderers.Wraith::new);
        event.registerEntityRenderer(ModRegistry.MIASMA_CLOT.get(), PlagueRenderers.Clot::new);
        event.registerEntityRenderer(ModRegistry.GNAWING_MASS.get(), ctx -> new PlagueRenderers.Form<>(ctx, "gnawing_mass", 1f));
        event.registerEntityRenderer(ModRegistry.CHOKING_SHADE.get(), ctx -> new PlagueRenderers.Form<>(ctx, "choking_shade", 1f));
        event.registerEntityRenderer(ModRegistry.BLACKENED.get(), ctx -> new PlagueRenderers.Form<>(ctx, "blackened", 1f));
        event.registerEntityRenderer(ModRegistry.MOULDHUSK.get(), ctx -> new PlagueRenderers.Form<>(ctx, "mouldhusk", 1f));
        event.registerEntityRenderer(ModRegistry.BURROWER_RAT.get(), PlagueRenderers.Burrower::new);
        event.registerEntityRenderer(ModRegistry.FLEA_CLOUD.get(), NoopRenderer::new);
        event.registerEntityRenderer(ModRegistry.FUMIGATION_CLOUD.get(), NoopRenderer::new);
        event.registerEntityRenderer(ModRegistry.PLAGUE_BOMB.get(), net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
        scourge(event, com.bromax.pestilence.ScourgeRegistry.STILTSHADE.get(), "stiltshade", 1f);
        scourge(event, com.bromax.pestilence.ScourgeRegistry.CARRION_SHROUD.get(), "carrion_shroud", 1f);
        scourge(event, com.bromax.pestilence.ScourgeRegistry.CINDERHOUND.get(), "cinderhound", 1f);
        scourge(event, com.bromax.pestilence.ScourgeRegistry.ASH_SOWER.get(), "ash_sower", 1f);
        scourge(event, com.bromax.pestilence.ScourgeRegistry.MOULD_COLOSSUS.get(), "mould_colossus", 1f);
        scourge(event, com.bromax.pestilence.ScourgeRegistry.ROTBELL.get(), "rotbell", 1f);
        scourge(event, com.bromax.pestilence.ScourgeRegistry.WARREN_TITAN.get(), "warren_titan", 1f);
        scourge(event, com.bromax.pestilence.ScourgeRegistry.GNAWING_RAM.get(), "gnawing_ram", 1f);
        scourge(event, com.bromax.pestilence.ScourgeRegistry.SUNKEN_HULK.get(), "sunken_hulk", 1f);
        geo(event, com.bromax.pestilence.AllyRegistry.WATCHMAN.get(), "watchman", 1f);
        geo(event, com.bromax.pestilence.AllyRegistry.RATTER.get(), "ratter", 1f);
        geo(event, com.bromax.pestilence.AllyRegistry.SEARCHER.get(), "searcher", 1f);
        geo(event, com.bromax.pestilence.AllyRegistry.HERBWIFE.get(), "herbwife", 1f);
        geo(event, com.bromax.pestilence.AllyRegistry.MENDICANT_FRIAR.get(), "mendicant_friar", 1f);
        geo(event, com.bromax.pestilence.AllyRegistry.LAZARETTO_NURSE.get(), "lazaretto_nurse", 1f);
        geo(event, com.bromax.pestilence.AllyRegistry.HALLOWED_KNIGHT.get(), "hallowed_knight", 1f);
        geo(event, com.bromax.pestilence.ScourgeRegistry.PLAGUE_CART.get(), "plague_cart", 1f);
        event.registerEntityRenderer(com.bromax.pestilence.ScourgeRegistry.SOOT_BOMB.get(), ctx -> new net.minecraft.client.renderer.entity.ThrownItemRenderer<>(ctx, 1.6f, true));
        event.registerEntityRenderer(com.bromax.pestilence.ScourgeRegistry.HURLED_EARTH.get(), ctx -> new net.minecraft.client.renderer.entity.ThrownItemRenderer<>(ctx, 3.0f, false));
        event.registerEntityRenderer(ModRegistry.FLY_SWARM.get(), NoopRenderer::new);
        event.registerEntityRenderer(ModRegistry.CORPSE.get(), CorpseRenderer::new);
        event.registerEntityRenderer(ModRegistry.MIASMA_CLOUD.get(), NoopRenderer::new);
        event.registerBlockEntityRenderer(ModRegistry.APOTHECARY_TABLE_BE.get(), ItemHolderRenderer::new);
        event.registerBlockEntityRenderer(ModRegistry.DRYING_RACK_BE.get(), ItemHolderRenderer::new);
    }

    private static <T extends Entity & GeoEntity> void geo(EntityRenderersEvent.RegisterRenderers event, EntityType<T> type, String model, float scale) {
        EntityRendererProvider<T> provider = ctx -> new GeoEntityRenderer<>(ctx, new DefaultedEntityGeoModel<T>(Pestilence.id(model), true)).withScale(scale);
        event.registerEntityRenderer(type, provider);
    }

    @SubscribeEvent
    public static void clientSetup(net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) {
        if (com.bromax.pestilence.compat.Compat.curios()) event.enqueueWork(CurioRenderers::register);
        DevPreview.enableIfRequested();
    }

    @SubscribeEvent
    public static void registerParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModRegistry.FLY.get(), FlyParticle.Provider::new);
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            private GeoArmorRenderer<PlagueMaskItem> renderer;

            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
                if (renderer == null) renderer = new GeoArmorRenderer<>(new DefaultedItemGeoModel<>(Pestilence.id("armor/plague_mask")));
                renderer.prepForRender(entity, stack, slot, original);
                return renderer;
            }
        }, ModRegistry.PLAGUE_MASK.get());
        event.registerItem(new IClientItemExtensions() {
            private GeoArmorRenderer<com.bromax.pestilence.item.RatCrownItem> renderer;

            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
                if (renderer == null) renderer = new GeoArmorRenderer<>(new DefaultedItemGeoModel<>(Pestilence.id("armor/rat_crown")));
                renderer.prepForRender(entity, stack, slot, original);
                return renderer;
            }
        }, ModRegistry.RAT_CROWN.get());
        // The coat, trousers and boots share one model; GeckoLib shows the bones for the slot being drawn.
        for (var garb : java.util.List.of(ModRegistry.DOCTORS_COAT, ModRegistry.DOCTORS_TROUSERS, ModRegistry.DOCTORS_BOOTS)) {
            event.registerItem(new IClientItemExtensions() {
                private GeoArmorRenderer<GarbItem> renderer;

                @Override
                public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
                    if (renderer == null) renderer = new GeoArmorRenderer<>(new DefaultedItemGeoModel<>(Pestilence.id("armor/doctors_garb")));
                    renderer.prepForRender(entity, stack, slot, original);
                    return renderer;
                }
            }, garb.get());
        }
        // Hallowed plate and Blightborn: one model per set, as with the garb.
        armourSet(event, "armor/hallowed", com.bromax.pestilence.GearRegistry.HALLOWED_SALLET, com.bromax.pestilence.GearRegistry.HALLOWED_BRIGANDINE,
                com.bromax.pestilence.GearRegistry.HALLOWED_CUISSES, com.bromax.pestilence.GearRegistry.HALLOWED_SABATONS);
        armourSet(event, "armor/blightborn", com.bromax.pestilence.GearRegistry.BLIGHTBORN_COWL, com.bromax.pestilence.GearRegistry.BLIGHTBORN_HUSK,
                com.bromax.pestilence.GearRegistry.BLIGHTBORN_GREAVES, com.bromax.pestilence.GearRegistry.BLIGHTBORN_TREADS);
    }

    @SafeVarargs
    private static void armourSet(RegisterClientExtensionsEvent event, String model, java.util.function.Supplier<? extends net.minecraft.world.item.Item>... pieces) {
        for (var piece : pieces) {
            event.registerItem(new IClientItemExtensions() {
                private GeoArmorRenderer<?> renderer;

                @Override
                @SuppressWarnings({"unchecked", "rawtypes"})
                public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
                    if (renderer == null) renderer = new GeoArmorRenderer(new DefaultedItemGeoModel(Pestilence.id(model)));
                    renderer.prepForRender(entity, stack, slot, original);
                    return renderer;
                }
            }, piece.get());
        }
    }
}
