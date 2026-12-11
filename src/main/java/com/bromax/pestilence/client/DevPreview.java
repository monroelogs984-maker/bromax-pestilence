package com.bromax.pestilence.client;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Dev-only screenshot driver for checking worn curios: with -Dpestilence.preview set, once in a
 * world it parks a camera in front of the player, turns the player through four views, shoots
 * each (run/screenshots/curios_<yaw>.png) and quits.
 */
final class DevPreview {
    private static final int[] YAWS = {0, 90, 180, 270};
    private static int ticks;
    private static ArmorStand camera;

    private DevPreview() {}

    static void enableIfRequested() {
        if (System.getProperty("pestilence.showcase") != null) NeoForge.EVENT_BUS.addListener(DevPreview::showcase);
        else if (System.getProperty("pestilence.preview") != null) NeoForge.EVENT_BUS.addListener(DevPreview::tick);
    }

    // ---- gallery mode: -Dpestilence.showcase=<file>, one line per shot: "name x y z yaw pitch" ----

    private static java.util.List<String[]> shots;

    private static void showcase(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        if (shots == null) {
            try {
                shots = java.nio.file.Files.readAllLines(java.nio.file.Path.of(System.getProperty("pestilence.showcase"))).stream()
                        .map(String::trim).filter(l -> !l.isEmpty() && !l.startsWith("#")).map(l -> l.split("\\s+")).toList();
            } catch (java.io.IOException e) {
                throw new RuntimeException(e);
            }
        }
        ticks++;
        if (ticks < 240) return;
        int i = (ticks - 240) / 80, t = (ticks - 240) % 80;
        if (i >= shots.size()) {
            mc.stop();
            return;
        }
        String[] s = shots.get(i);
        if (camera == null) {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            camera = new ArmorStand(EntityType.ARMOR_STAND, mc.level);
            camera.setInvisible(true);
            mc.options.fov().set(Integer.getInteger("pestilence.showcaseFov", 45));
            org.lwjgl.glfw.GLFW.glfwSetWindowSize(mc.getWindow().getWindow(), 1920, 1080);
        }
        float yaw = Float.parseFloat(s[4]), pitch = Float.parseFloat(s[5]);
        camera.moveTo(Double.parseDouble(s[1]), Double.parseDouble(s[2]) - camera.getEyeHeight(), Double.parseDouble(s[3]), yaw, pitch);
        camera.xo = camera.getX(); camera.yo = camera.getY(); camera.zo = camera.getZ();
        camera.yRotO = yaw; camera.xRotO = pitch;
        camera.setYHeadRot(yaw);
        camera.yHeadRotO = yaw;
        mc.setCameraEntity(camera);
        if (t == 0 && mc.getSingleplayerServer() != null) {
            // mobs are only sent to clients near them, so the (spectating) player hops above each scene
            var server = mc.getSingleplayerServer();
            var id = mc.player.getUUID();
            double x = camera.getX(), y = camera.getY() + 30, z = camera.getZ();
            server.execute(() -> {
                var sp = server.getPlayerList().getPlayer(id);
                if (sp != null) sp.teleportTo(sp.serverLevel(), x, y, z, 0f, 90f);
            });
        }
        if (t == 70) Screenshot.grab(mc.gameDirectory, "showcase_" + s[0] + ".png", mc.getMainRenderTarget(), msg -> {});
    }

    private static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        ticks++;
        if (ticks < 100) return;
        if (camera == null) {
            mc.options.hideGui = true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            camera = new ArmorStand(EntityType.ARMOR_STAND, mc.level);
            camera.moveTo(mc.player.getX(), mc.player.getY() + 1.15 - camera.getEyeHeight(), mc.player.getZ() + 2.2, 180f, 4f);
            camera.setYHeadRot(180f);
            mc.setCameraEntity(camera);
        }
        int shot = (ticks - 100) / 40;
        if (shot >= YAWS.length) {
            mc.stop();
            return;
        }
        float yaw = YAWS[shot];
        mc.player.setYRot(yaw);
        mc.player.setXRot(0);
        mc.player.setYHeadRot(yaw);
        mc.player.setYBodyRot(yaw);
        mc.player.yRotO = yaw;
        mc.player.yBodyRotO = yaw;
        mc.player.yHeadRotO = yaw;
        if ((ticks - 100) % 40 == 30) Screenshot.grab(mc.gameDirectory, "curios_" + (int) yaw + ".png", mc.getMainRenderTarget(), msg -> {});
    }
}
