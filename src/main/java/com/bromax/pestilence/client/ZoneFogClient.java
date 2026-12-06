package com.bromax.pestilence.client;

import com.bromax.pestilence.Pestilence;
import com.bromax.pestilence.world.ZoneFog;
import com.mojang.blaze3d.shaders.FogShape;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.level.material.FogType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;

/**
 * Inside a Plague Zone the air thickens: a grey-green fog closes in (to about 64 blocks inside, 28
 * at the core), easing in and out as you cross the edge. Leaves water, lava and blindness fog alone.
 */
@EventBusSubscriber(modid = Pestilence.MODID, value = Dist.CLIENT)
public final class ZoneFogClient {
    private static float amount;

    private ZoneFogClient() {}

    private static float target() {
        return switch (ZoneFog.depth) { case 1 -> 0.6f; case 2 -> 1f; default -> 0f; };
    }

    @SubscribeEvent
    public static void onFog(ViewportEvent.RenderFog event) {
        amount += (target() - amount) * 0.02f;
        if (amount < 0.01f || event.getType() != FogType.NONE || event.getMode() != FogRenderer.FogMode.FOG_TERRAIN) return;
        float far = event.getFarPlaneDistance();
        float thick = 28f + (1f - amount) * Math.max(0f, far - 28f);
        event.setFarPlaneDistance(Math.min(far, thick));
        event.setNearPlaneDistance(Math.min(event.getNearPlaneDistance(), thick * 0.1f));
        event.setFogShape(FogShape.SPHERE);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onLeave(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut event) {
        ZoneFog.depth = 0;
        amount = 0;
    }

    @SubscribeEvent
    public static void onFogColour(ViewportEvent.ComputeFogColor event) {
        if (amount < 0.01f) return;
        float k = amount * 0.7f;
        event.setRed(event.getRed() * (1 - k) + 0.36f * k);
        event.setGreen(event.getGreen() * (1 - k) + 0.40f * k);
        event.setBlue(event.getBlue() * (1 - k) + 0.30f * k);
    }
}
