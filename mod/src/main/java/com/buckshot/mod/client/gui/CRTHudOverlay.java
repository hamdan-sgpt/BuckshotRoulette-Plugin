package com.buckshot.mod.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public class CRTHudOverlay implements IGuiOverlay {
    private static boolean active = false;
    private static int myHp = 3;
    private static int myMaxHp = 3;
    private static int liveShells = 0;
    private static int blankShells = 0;
    private static boolean isMyTurn = false;
    private static boolean isSawedOff = false;
    private static int round = 1;
    private static String currentTurnName = "";
    private static int alivePlayers = 1;

    public static boolean isMatchActive() {
        return active;
    }

    public static void setMatchActive(boolean a) {
        active = a;
    }

    public static void reset() {
        active = false;
        myHp = 3;
        myMaxHp = 3;
        liveShells = 0;
        blankShells = 0;
        isMyTurn = false;
        isSawedOff = false;
        round = 0;
        currentTurnName = "";
        alivePlayers = 0;
    }

    public static void updateMultiplayerState(int hp, int maxHp, int live, int blank,
                                              boolean turn, boolean sawed, int r,
                                              String turnName, int aliveCount) {
        if (r <= 0 || aliveCount <= 0 || hp <= 0) {
            active = false;
        } else {
            active = true;
        }
        myHp = hp;
        myMaxHp = maxHp;
        liveShells = live;
        blankShells = blank;
        isMyTurn = turn;
        isSawedOff = sawed;
        round = r;
        currentTurnName = turnName;
        alivePlayers = aliveCount;
    }

    @Override
    public void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int screenWidth, int screenHeight) {
        if (!active) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null) return;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        int panelWidth = 240;
        int panelHeight = 88;
        int startX = 10;
        int startY = 10;

        // Dark CRT Glass Background
        graphics.fill(startX, startY, startX + panelWidth, startY + panelHeight, 0xCC111612);
        // Green Phosphor Border
        graphics.renderOutline(startX, startY, panelWidth, panelHeight, 0xFF22AA44);

        // Header: Clean non-overlapping layout
        graphics.drawString(mc.font, "◆ ROUND " + round + " ◆", startX + 8, startY + 6, 0x55FF55, true);
        String aliveStr = "ALIVE: §e" + alivePlayers;
        graphics.drawString(mc.font, aliveStr, startX + panelWidth - 10 - mc.font.width("ALIVE: " + alivePlayers), startY + 6, 0xFFFF55, false);

        // Player Defibrillator Charges
        StringBuilder pCharges = new StringBuilder();
        for (int i = 0; i < myMaxHp; i++) {
            pCharges.append(i < myHp ? "⚡ " : "◇ ");
        }
        graphics.drawString(mc.font, "YOUR CHARGES: " + pCharges, startX + 8, startY + 22, 0x33DDFF, false);

        // Shell Status
        graphics.drawString(mc.font, "CHAMBER:  §c" + liveShells + " LIVE   §9" + blankShells + " BLANK", startX + 8, startY + 38, 0xEEEEEE, false);

        // Turn Indicator
        if (isMyTurn) {
            graphics.drawString(mc.font, "►► YOUR TURN! ◄◄", startX + 8, startY + 54, 0x55FF55, true);
            graphics.drawString(mc.font, "§7[Click = Shoot Target | Shift+Click = Self]", startX + 8, startY + 68, 0xAAAAAA, false);
        } else {
            graphics.drawString(mc.font, "►► " + currentTurnName.toUpperCase() + "'S TURN... ◄◄", startX + 8, startY + 54, 0xFFAA00, true);
            graphics.drawString(mc.font, "§7Waiting for player action...", startX + 8, startY + 68, 0x888888, false);
        }

        // Sawed-off indicator
        if (isSawedOff) {
            graphics.drawString(mc.font, "§c[2X DAMAGE]", startX + panelWidth - 75, startY + 38, 0xFF2222, true);
        }

        RenderSystem.disableBlend();
    }
}
