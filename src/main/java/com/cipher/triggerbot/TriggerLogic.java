package com.cipher.triggerbot;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

public class TriggerLogic {
    private final MinecraftClient client;
    private final Humanizer humanizer;
    
    private boolean enabled = false;
    private int cooldownTicks = 0;

    public TriggerLogic(MinecraftClient client) {
        this.client = client;
        this.humanizer = new Humanizer();
    }

    public void toggle() {
        this.enabled = !this.enabled;
        this.cooldownTicks = 0;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void onTick() {
        if (!enabled || client.player == null || client.world == null) return;

        // Обработка кулдауна (имитация задержки реакции)
        if (cooldownTicks > 0) {
            cooldownTicks--;
            return;
        }

        // 1. Проверка условия КРИТА (строго: fallDistance > 0)
        // Если мы на земле, крит невозможен. Бот ждет прыжка/падения.
        if (!canCrit()) return;

        // 2. Проверка цели под прицелом
        Entity target = getTargetEntity();
        if (target == null || !isValidTarget(target)) return;

        // 3. Выполнение атаки
        client.interactionManager.attackEntity(client.player, target);
        client.player.swingHand(net.minecraft.util.Hand.MAIN_HAND);
        
        // 4. Установка нового человекоподобного кулдауна
        cooldownTicks = humanizer.getNextDelayTicks();
    }

    private boolean canCrit() {
        PlayerEntity p = client.player;
        // Ванильная логика крита: падение > 0, не на лестнице, не в воде, не спешится
        return p.fallDistance > 0.0f 
            && !p.isOnGround() 
            && !p.isClimbing() 
            && !p.isTouchingWater() 
            && !p.hasVehicle();
    }

    private Entity getTargetEntity() {
        HitResult hit = client.crosshairTarget;
        if (hit != null && hit.getType() == HitResult.Type.ENTITY) {
            return ((EntityHitResult) hit).getEntity();
        }
        return null;
    }

    private boolean isValidTarget(Entity e) {
        // Не бить себя, мертвых, игроков в креативе/невидимок (базовая фильтрация)
        if (e == client.player) return false;
        if (!(e instanceof LivingEntity le)) return false;
        if (le.isDead() || le.getHealth() <= 0) return false;
        // Можно добавить проверку дистанции (обычно крит требует близкого контакта)
        return client.player.squaredDistanceTo(e) < 16.0; // 4 блока
    }
}
