package com.nikarho.client.modules;

import com.nikarho.client.config.NikarhoConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Item;
import net.minecraft.item.SwordItem;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;

import java.util.concurrent.ThreadLocalRandom;

public final class TriggerBotModule {
    private static long nextAttackTimeMs = 0L;

    private TriggerBotModule() {}

    public static void tick(MinecraftClient client, NikarhoConfig config) {
        if (client.player == null || client.interactionManager == null || client.currentScreen != null) return;
        if (!(client.crosshairTarget instanceof EntityHitResult hit)) return;

        Entity target = hit.getEntity();
        if (!(target instanceof LivingEntity living) || !living.isAlive() || living == client.player) return;

        boolean isPlayer = living instanceof PlayerEntity;
        if (isPlayer && !config.triggerPlayers) return;
        if (!isPlayer && !config.triggerMobs) return;

        if (client.player.distanceTo(living) > config.triggerReach) return;

        if (config.triggerOnlyWeapons) {
            Item held = client.player.getMainHandStack().getItem();
            if (!(held instanceof SwordItem) && !(held instanceof AxeItem)) return;
        }

        if (config.triggerOnlyCrits) {
            if (client.player.isOnGround() || client.player.fallDistance <= 0.0f) return;
        }

        if (client.player.getAttackCooldownProgress(0.5f) < config.triggerCooldown) return;

        long now = System.currentTimeMillis();
        if (now < nextAttackTimeMs) return;

        client.interactionManager.attackEntity(client.player, living);
        client.player.swingHand(Hand.MAIN_HAND);

        int jitter = config.triggerRandomDelayMs > 0
                ? ThreadLocalRandom.current().nextInt(config.triggerRandomDelayMs + 1)
                : 0;
        nextAttackTimeMs = now + 45L + jitter;
    }
}
