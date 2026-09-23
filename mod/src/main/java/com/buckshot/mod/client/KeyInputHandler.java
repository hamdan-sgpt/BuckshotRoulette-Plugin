package com.buckshot.mod.client;

import com.buckshot.mod.BuckshotMod;
import com.buckshot.mod.network.BuckshotNetwork;
import com.buckshot.mod.network.packet.RequestAdminPanelPacket;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

/**
 * KeyInputHandler — Registers Key 'C' (like in Don't Lie corazon mod) to open the Buckshot Admin Control Panel.
 */
@Mod.EventBusSubscriber(modid = BuckshotMod.MOD_ID, value = Dist.CLIENT)
public class KeyInputHandler {

    public static final KeyMapping ADMIN_MENU_KEY = new KeyMapping(
            "key.buckshot.admin_menu",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_C,
            "key.categories.buckshot"
    );

    @Mod.EventBusSubscriber(modid = BuckshotMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ModClientEvents {
        @SubscribeEvent
        public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
            event.register(ADMIN_MENU_KEY);
        }
    }

    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        if (ADMIN_MENU_KEY.consumeClick()) {
            if (Minecraft.getInstance().player != null) {
                BuckshotNetwork.sendToServer(new RequestAdminPanelPacket());
            }
        }
    }

    @SubscribeEvent
    public static void onMovementInput(net.minecraftforge.client.event.MovementInputUpdateEvent event) {
        if (com.buckshot.mod.client.gui.CRTHudOverlay.isMatchActive()) {
            var input = event.getInput();
            input.forwardImpulse = 0.0F;
            input.leftImpulse = 0.0F;
            input.up = false;
            input.down = false;
            input.left = false;
            input.right = false;
            input.jumping = false;
            // Note: Keep input.shiftKeyDown as-is so player can sneak/shift-click
        }
    }

    @SubscribeEvent
    public static void onComputeFov(net.minecraftforge.client.event.ComputeFovModifierEvent event) {
        if (com.buckshot.mod.client.gui.CRTHudOverlay.isMatchActive()) {
            // Keep normal camera FOV - absolutely no zooming during the match
            event.setNewFovModifier(1.0F);
        }
    }

    @SubscribeEvent
    public static void onClientLoggingOut(net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut event) {
        // Reset all match state when disconnecting/leaving world so player can move freely in next world
        com.buckshot.mod.client.gui.CRTHudOverlay.reset();
        com.buckshot.mod.client.camera.CinematicCameraController.reset();
    }

    @SubscribeEvent
    public static void onClientLoggingIn(net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingIn event) {
        // Ensure state is clean upon connecting
        com.buckshot.mod.client.gui.CRTHudOverlay.reset();
        com.buckshot.mod.client.camera.CinematicCameraController.reset();
    }
}
