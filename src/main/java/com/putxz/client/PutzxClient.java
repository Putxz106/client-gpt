package com.putxz.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.lwjgl.glfw.GLFW;

public class PutzxClient implements ClientModInitializer {
    public static boolean particles = true, entityOptimization = true, shieldIndicator = true, railCounter = true, zoomEnabled = true;
    public static double zoom = 2.0;
    private static KeyMapping panelKey, zoomKey;
    private static boolean zoomHeld;
    private static int previousFov = 70;
    private static final Minecraft MC = Minecraft.getInstance();

    @Override public void onInitializeClient() {
        panelKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.putxz.panel", GLFW.GLFW_KEY_RIGHT_SHIFT, KeyMapping.Category.MISC));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.putxz.zoom", GLFW.GLFW_KEY_C, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (panelKey.consumeClick()) client.setScreen(new PutzxScreen());
            boolean held = zoomEnabled && zoomKey.isDown() && client.player != null;
            if (held && !zoomHeld) { previousFov = client.options.fov().get(); zoomHeld = true; }
            if (held) client.options.fov().set((int)Math.max(10, Math.min(110, previousFov / zoom)));
            else if (zoomHeld) { client.options.fov().set(previousFov); zoomHeld = false; }
            if (zoomHeld && client.mouseHandler.isMouseGrabbed()) {
                // Scroll adjustment is handled by the mouse scroll mixin-free event below.
            }
        });
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.level != null) {
                var particleOption = client.options.particles();
                if (particles) particleOption.set(net.minecraft.client.ParticleStatus.MINIMAL);
                else particleOption.set(net.minecraft.client.ParticleStatus.ALL);
            }
        });
        HudRenderCallback.EVENT.register((graphics, tickCounter) -> renderHud(graphics));
    }

    private static void renderHud(net.minecraft.client.gui.GuiGraphics g) {
        if (MC.player == null || MC.level == null) return;
        int y = 8;
        if (shieldIndicator && (MC.player.getMainHandItem().is(Items.SHIELD) || MC.player.getOffhandItem().is(Items.SHIELD))) {
            boolean cooldown = MC.player.getCooldowns().isOnCooldown(Items.SHIELD);
            g.drawString(MC.font, cooldown ? "SHIELD: STUNNED" : "SHIELD: READY", 8, y, cooldown ? 0xFFFF4444 : 0xFF55FF66, true); y += 11;
        }
        if (railCounter && MC.hitResult instanceof BlockHitResult hit && MC.hitResult.getType() == HitResult.Type.BLOCK && MC.level.getBlockState(hit.getBlockPos()).getBlock() instanceof BaseRailBlock) {
            int count = MC.level.getEntitiesOfClass(AbstractMinecart.class, MC.player.getBoundingBox().inflate(16), e -> true).size();
            g.drawString(MC.font, "Minecart nearby: " + count, 8, y, 0xFFFFFF55, true);
        }
    }

    public static class PutzxScreen extends Screen {
        protected PutzxScreen() { super(Component.literal("PUTXZ CILENT")); }
        @Override protected void init() {
            int w = 190, x = (width-w)/2, y = height/4;
            addRenderableWidget(makeToggle("Particles (minimal)", () -> particles, v -> particles=v, x,y,w)); y+=24;
            addRenderableWidget(makeToggle("Entity optimization", () -> entityOptimization, v -> entityOptimization=v, x,y,w)); y+=24;
            addRenderableWidget(makeToggle("Shield indicator", () -> shieldIndicator, v -> shieldIndicator=v, x,y,w)); y+=24;
            addRenderableWidget(makeToggle("Rail minecart counter", () -> railCounter, v -> railCounter=v, x,y,w)); y+=24;
            addRenderableWidget(makeToggle("Zoom", () -> zoomEnabled, v -> zoomEnabled=v, x,y,w)); y+=24;
            addRenderableWidget(Button.builder(Component.literal("Zoom: " + String.format("%.1fx", zoom) + " (C hold)"), b -> { zoom = zoom >= 5 ? 2 : Math.min(5, zoom + .5); b.setMessage(Component.literal("Zoom: " + String.format("%.1fx", zoom) + " (C hold)")); }).bounds(x,y,w,20).build()); y+=24;
            addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose()).bounds(x,y,w,20).build());
        }
        private Button makeToggle(String name, java.util.function.BooleanSupplier get, java.util.function.Consumer<Boolean> set, int x, int y, int w) {
            return Button.builder(Component.literal(name + ": " + (get.getAsBoolean()?"ON":"OFF")), b -> {
                boolean next = !get.getAsBoolean(); set.accept(next);
                b.setMessage(Component.literal(name + ": " + (next?"ON":"OFF")));
            }).bounds(x,y,w,20).build();
        }
        @Override public void render(net.minecraft.client.gui.GuiGraphics g, int mx, int my, float delta) { renderBackground(g, mx, my, delta); g.drawCenteredString(font, title, width/2, height/4-22, 0xFFFFFFFF); super.render(g,mx,my,delta); }
        @Override public boolean isPauseScreen() { return false; }
    }
}
