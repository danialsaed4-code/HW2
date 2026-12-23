package com.cipher.triggerbot.hud;

import com.cipher.triggerbot.TriggerLogic;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class TriggerHud implements HudRenderCallback {
    private final TriggerLogic logic;
    private final MinecraftClient client;

    public TriggerHud(TriggerLogic logic) {
        this.logic = logic;
        this.client = MinecraftClient.getInstance();
    }

    @Override
    public void onHudRender(DrawContext context, RenderTickCounter tickCounter) {
        if (client.options.debugEnabled) return;
        String status = logic.isEnabled() ? "[CRIT BOT: ON]" : "[CRIT BOT: OFF]";
        Formatting color = logic.isEnabled() ? Formatting.GREEN : Formatting.RED;
        Text text = Text.literal(status).formatted(color, Formatting.BOLD);
        context.drawTextWithShadow(client.textRenderer, text, 4, 4, 0xFFFFFF);
    }
}
