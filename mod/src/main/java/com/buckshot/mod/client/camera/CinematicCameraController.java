package com.buckshot.mod.client.camera;

import com.buckshot.mod.network.packet.CameraEffectPacket;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class CinematicCameraController {
    private static int blackoutTimer = 0;
    private static int maxBlackout = 50;
    private static float shakeIntensity = 0.0f;
    private static boolean isGameOver = false;

    public static void triggerEffect(CameraEffectPacket.EffectType type) {
        Minecraft mc = Minecraft.getInstance();
        switch (type) {
            case SHOT_LIVE_SELF -> {
                blackoutTimer = 60; // 3 seconds blackout
                maxBlackout = 60;
                shakeIntensity = 8.0f;
            }
            case SHOT_LIVE_OPPONENT -> {
                shakeIntensity = 4.0f;
            }
            case SHOT_BLANK_SELF -> {
                shakeIntensity = 1.0f;
            }
            case RECOIL -> {
                shakeIntensity = 2.5f;
            }
            case GAME_OVER -> {
                isGameOver = true;
                blackoutTimer = 999999;
            }
        }
    }

    public static void reset() {
        blackoutTimer = 0;
        maxBlackout = 50;
        shakeIntensity = 0.0f;
        isGameOver = false;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        if (blackoutTimer > 0 && !isGameOver) {
            blackoutTimer--;
        }
        if (shakeIntensity > 0.1f) {
            shakeIntensity *= 0.85f;
        } else {
            shakeIntensity = 0.0f;
        }

        // Apply slight camera shake to player look
        Minecraft mc = Minecraft.getInstance();
        if (shakeIntensity > 0.2f && mc.player != null) {
            float pitchOffset = (float) ((Math.random() - 0.5) * shakeIntensity);
            float yawOffset = (float) ((Math.random() - 0.5) * shakeIntensity);
            mc.player.setXRot(mc.player.getXRot() + pitchOffset);
            mc.player.setYRot(mc.player.getYRot() + yawOffset);
        }
    }

    @SubscribeEvent
    public static void onRenderOverlay(RenderGuiOverlayEvent.Post event) {
        if (event.getOverlay() != VanillaGuiOverlay.HOTBAR.type()) return;

        Minecraft mc = Minecraft.getInstance();
        if (blackoutTimer > 0) {
            GuiGraphics graphics = event.getGuiGraphics();
            int width = mc.getWindow().getGuiScaledWidth();
            int height = mc.getWindow().getGuiScaledHeight();

            float alpha;
            if (isGameOver) {
                alpha = 1.0f;
            } else if (blackoutTimer > 20) {
                alpha = 1.0f; // Pitch black
            } else {
                alpha = (float) blackoutTimer / 20.0f; // Fade in after shock
            }

            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            int color = ((int) (alpha * 255) << 24) | 0x050505; // Deep vignette black
            graphics.fill(0, 0, width, height, color);

            // Draw dramatic text
            if (blackoutTimer > 25 && !isGameOver) {
                graphics.drawCenteredString(mc.font, "§4[CRITICAL SHOCK - DEFIBRILLATOR CHARGING...]", width / 2, height / 2, 0xFF5555);
            } else if (isGameOver) {
                graphics.drawCenteredString(mc.font, "§c[FLATLINE - GAME OVER]", width / 2, height / 2, 0xFF0000);
            }
            RenderSystem.disableBlend();
        }
    }
}
