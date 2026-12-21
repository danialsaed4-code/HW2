package com.cipher.triggerbot;

import com.cipher.triggerbot.hud.TriggerHud;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class TriggerBotMod implements ClientModInitializer {
    private static TriggerLogic triggerLogic;
    
    private static KeyBinding toggleKey;

    @Override
    public void onInitializeClient() {
        triggerLogic = new TriggerLogic(net.minecraft.client.MinecraftClient.getInstance());
        
        // Регистрация HUD
        HudRenderCallback.EVENT.register(new TriggerHud(triggerLogic));
        
        // Регистрация кнопки включения (по умолчанию R)
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.triggerbot.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                "category.triggerbot"
        ));

        // Обработка нажатий и тиков
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                triggerLogic.toggle();
            }
            triggerLogic.onTick();
        });
    }
}
