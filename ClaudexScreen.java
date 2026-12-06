package com.claudex;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class ClaudexScreen extends Screen {
    public ClaudexScreen() { super(Text.literal("Claudex — помощник")); }

    private static Text label(Target t) {
        return Text.literal((Config.enabled.contains(t) ? "[x] " : "[  ] ") + t.title);
    }

    @Override
    protected void init() {
        Target[] all = Target.values();
        int left = width / 2 - 155, right = width / 2 + 5, y0 = 40;
        for (int i = 0; i < all.length; i++) {
            Target t = all[i];
            int x = (i % 2 == 0) ? left : right;
            int y = y0 + (i / 2) * 24;
            addDrawableChild(ButtonWidget.builder(label(t), b -> {
                if (!Config.enabled.remove(t)) Config.enabled.add(t);
                b.setMessage(label(t));
                Scanner.scan(MinecraftClient.getInstance());
            }).dimensions(x, y, 150, 20).build());
        }
        int y = y0 + 5 * 24 + 8;
        addDrawableChild(ButtonWidget.builder(Text.literal("Подсветка: " + (Config.esp ? "ВКЛ" : "выкл")), b -> {
            Config.esp = !Config.esp;
            b.setMessage(Text.literal("Подсветка: " + (Config.esp ? "ВКЛ" : "выкл")));
        }).dimensions(left, y, 150, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Компас (HUD): " + (Config.hud ? "ВКЛ" : "выкл")), b -> {
            Config.hud = !Config.hud;
            b.setMessage(Text.literal("Компас (HUD): " + (Config.hud ? "ВКЛ" : "выкл")));
        }).dimensions(right, y, 150, 20).build());
        y += 24;
        addDrawableChild(ButtonWidget.builder(Text.literal("Радиус: " + Config.radius), b -> {
            Config.cycleRadius();
            b.setMessage(Text.literal("Радиус: " + Config.radius));
            Scanner.scan(MinecraftClient.getInstance());
        }).dimensions(left, y, 150, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), b -> close())
                .dimensions(right, y, 150, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 15, 0xFFFFFF);
    }
}
