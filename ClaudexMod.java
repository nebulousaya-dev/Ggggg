package com.claudex;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.*;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.EnumSet;

public class ClaudexMod implements ClientModInitializer {
    private static KeyBinding openKey;
    private static int tick = 0;
    private static final String[] ARROWS = {"↑", "↗", "→", "↘", "↓", "↙", "←", "↖"};

    @Override
    public void onInitializeClient() {
        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.claudex.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, "category.claudex"));

        // Команда /claudex — удобно на телефоне (Pojav), где нет клавиши K
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registry) ->
                dispatcher.register(ClientCommandManager.literal("claudex").executes(ctx -> {
                    Config.openRequested = true;
                    return 1;
                })));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (openKey.wasPressed()) mc.setScreen(new ClaudexScreen());
            if (Config.openRequested) { Config.openRequested = false; mc.setScreen(new ClaudexScreen()); }
            if (mc.world != null && mc.player != null && ++tick % 20 == 0) Scanner.scan(mc);
        });

        WorldRenderEvents.LAST.register(ctx -> {
            var hits = Scanner.hits;
            if (!Config.esp || hits.isEmpty()) return;
            MatrixStack ms = ctx.matrixStack();
            Vec3d cam = ctx.camera().getPos();
            RenderSystem.disableDepthTest();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShader(GameRenderer::getRenderTypeLinesProgram);
            RenderSystem.lineWidth(2.0f);
            BufferBuilder buf = Tessellator.getInstance().begin(VertexFormat.DrawMode.LINES, VertexFormats.LINES);
            ms.push();
            ms.translate(-cam.x, -cam.y, -cam.z);
            for (Scanner.Hit h : hits) {
                WorldRenderer.drawBox(ms, buf, h.box(), h.target().r, h.target().g, h.target().b, 1.0f);
            }
            ms.pop();
            BufferRenderer.drawWithGlobalProgram(buf.end());
            RenderSystem.enableDepthTest();
        });

        HudRenderCallback.EVENT.register((ctx, tc) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (!Config.hud || mc.player == null || mc.options.hudHidden || mc.currentScreen != null) return;
            int y = 6;
            ctx.drawTextWithShadow(mc.textRenderer, "Claudex (/claudex или K)", 6, y, 0xAAAAAA);
            y += 11;
            EnumSet<Target> shown = EnumSet.noneOf(Target.class);
            for (Scanner.Hit h : Scanner.hits) {
                if (!shown.add(h.target())) continue; // только ближайший каждого типа
                Vec3d d = h.center().subtract(mc.player.getPos());
                float targetYaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
                float diff = MathHelper.wrapDegrees(targetYaw - mc.player.getYaw());
                String arrow = ARROWS[Math.floorMod(Math.round(diff / 45f), 8)];
                String vert = d.y > 3 ? " ▲" : (d.y < -3 ? " ▼" : "");
                String line = h.target().title + "  " + Math.round(h.dist()) + " м  " + arrow + vert;
                int color = 0xFF000000 | ((int) (h.target().r * 255) << 16) | ((int) (h.target().g * 255) << 8) | (int) (h.target().b * 255);
                ctx.drawTextWithShadow(mc.textRenderer, line, 6, y, color);
                y += 10;
            }
        });
    }
}
