package com.example.freecam;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class FreecamClient implements ClientModInitializer {
    public static KeyBinding toggleKey;

    public static boolean active = false;
    /** true only while this mod itself is polling the movement keys */
    public static boolean reading = false;

    public static Vec3d pos = Vec3d.ZERO;
    public static Vec3d prevPos = Vec3d.ZERO;
    public static float yaw, pitch;

    private static boolean savedCulling;

    private static final double SPEED = 0.6;      // blocks per tick
    private static final double SPRINT_MULT = 3.0;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.freecam.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_F4,
                KeyBinding.Category.create(Identifier.of("freecam", "main"))));

        ClientTickEvents.END_CLIENT_TICK.register(FreecamClient::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            if (active) disable(client);
        });
    }

    private static void enable(MinecraftClient mc) {
        pos = prevPos = mc.player.getEyePos();
        yaw = mc.player.getYaw();
        pitch = mc.player.getPitch();
        savedCulling = mc.chunkCullingEnabled;
        mc.chunkCullingEnabled = false;          // lets chunks render while camera is inside rock
        active = true;
        mc.worldRenderer.scheduleTerrainUpdate();
        mc.player.sendMessage(Text.literal("Freecam ON"), true);
    }

    private static void disable(MinecraftClient mc) {
        active = false;
        mc.chunkCullingEnabled = savedCulling;
        if (mc.worldRenderer != null) mc.worldRenderer.scheduleTerrainUpdate();
        if (mc.player != null) mc.player.sendMessage(Text.literal("Freecam OFF"), true);
    }

    private static void tick(MinecraftClient mc) {
        while (toggleKey.wasPressed()) {
            if (mc.player == null || mc.world == null) continue;
            if (active) disable(mc); else enable(mc);
        }
        if (!active) return;
        if (mc.player == null || mc.world == null) { active = false; return; }

        prevPos = pos;
        if (mc.currentScreen != null) return;

        GameOptions o = mc.options;
        reading = true;
        double fwd = (o.forwardKey.isPressed() ? 1 : 0) - (o.backKey.isPressed() ? 1 : 0);
        double side = (o.rightKey.isPressed() ? 1 : 0) - (o.leftKey.isPressed() ? 1 : 0);
        double up = (o.jumpKey.isPressed() ? 1 : 0) - (o.sneakKey.isPressed() ? 1 : 0);
        boolean fast = o.sprintKey.isPressed();
        reading = false;

        Vec3d move = Vec3d.fromPolar(pitch, yaw).multiply(fwd)
                .add(Vec3d.fromPolar(0, yaw + 90).multiply(side))
                .add(0, up, 0);
        if (move.lengthSquared() > 1.0E-6) {
            pos = pos.add(move.normalize().multiply(SPEED * (fast ? SPRINT_MULT : 1.0)));
        }
    }

    /** Called by KeyBindingMixin: should the game think this key is up? */
    public static boolean shouldBlock(KeyBinding key) {
        if (!active || reading) return false;
        GameOptions o = MinecraftClient.getInstance().options;
        return key == o.forwardKey || key == o.backKey || key == o.leftKey || key == o.rightKey
                || key == o.jumpKey || key == o.sneakKey || key == o.sprintKey
                || key == o.attackKey || key == o.useKey;
    }
}
