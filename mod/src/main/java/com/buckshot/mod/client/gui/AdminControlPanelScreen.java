package com.buckshot.mod.client.gui;

import com.buckshot.mod.network.BuckshotNetwork;
import com.buckshot.mod.network.packet.AdminTableActionPacket;
import com.buckshot.mod.network.packet.OpenAdminPanelPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

import java.util.*;

public class AdminControlPanelScreen extends Screen {
    private final BlockPos tablePos;
    private final boolean isMatchActive;
    private final List<OpenAdminPanelPacket.PlayerEntry> nearbyPlayers;

    private int itemsPerRound;
    private int startingHp;
    private int maxRounds;
    private boolean allowSolo;

    private final Set<UUID> selectedPlayerUuids = new HashSet<>();

    private Button startMatchBtn;
    private Button stopMatchBtn;
    private Button soloToggleBtn;
    private Button itemsDecBtn, itemsIncBtn;
    private Button hpDecBtn, hpIncBtn;
    private Button roundsDecBtn, roundsIncBtn;

    public AdminControlPanelScreen(BlockPos tablePos, boolean isMatchActive, int itemsPerRound,
                                   int startingHp, int maxRounds, boolean allowSolo,
                                   List<OpenAdminPanelPacket.PlayerEntry> nearbyPlayers) {
        super(Component.literal("Buckshot Roulette - Table Control Panel"));
        this.tablePos = tablePos;
        this.isMatchActive = isMatchActive;
        this.itemsPerRound = Math.max(1, Math.min(4, itemsPerRound));
        this.startingHp = Math.max(1, Math.min(6, startingHp));
        this.maxRounds = Math.max(1, Math.min(5, maxRounds));
        this.allowSolo = allowSolo;
        this.nearbyPlayers = nearbyPlayers != null ? nearbyPlayers : new ArrayList<>();

        for (OpenAdminPanelPacket.PlayerEntry entry : this.nearbyPlayers) {
            if (entry.isEnlisted && selectedPlayerUuids.size() < 10) {
                selectedPlayerUuids.add(entry.uuid);
            }
        }
        // If empty and current player is in nearby list, select self
        if (selectedPlayerUuids.isEmpty() && !this.nearbyPlayers.isEmpty()) {
            selectedPlayerUuids.add(this.nearbyPlayers.get(0).uuid);
        }
    }

    public static void open(BlockPos tablePos, boolean isMatchActive, int itemsPerRound,
                            int startingHp, int maxRounds, boolean allowSolo,
                            List<OpenAdminPanelPacket.PlayerEntry> nearbyPlayers) {
        Minecraft.getInstance().setScreen(new AdminControlPanelScreen(
                tablePos, isMatchActive, itemsPerRound, startingHp, maxRounds, allowSolo, nearbyPlayers
        ));
    }

    @Override
    protected void init() {
        super.init();
        int dialogW = 340;
        int dialogH = 220;
        int left = (this.width - dialogW) / 2;
        int top = (this.height - dialogH) / 2;

        // Player Enlistment Buttons (Left side: left + 10 to left + 160)
        int playerListTop = top + 42;
        int maxVisible = Math.min(6, nearbyPlayers.size());
        for (int i = 0; i < maxVisible; i++) {
            OpenAdminPanelPacket.PlayerEntry p = nearbyPlayers.get(i);
            int rowY = playerListTop + (i * 22);
            boolean isSelected = selectedPlayerUuids.contains(p.uuid);

            this.addRenderableWidget(Button.builder(
                    Component.literal(isSelected ? "§a[✔ IN]" : "§7[+ ADD]"),
                    btn -> {
                        if (selectedPlayerUuids.contains(p.uuid)) {
                            selectedPlayerUuids.remove(p.uuid);
                        } else {
                            if (selectedPlayerUuids.size() < 10) {
                                selectedPlayerUuids.add(p.uuid);
                            }
                        }
                        this.rebuildWidgets();
                    }
            ).bounds(left + 115, rowY, 42, 18).build());
        }

        // Configuration Controls (Right side: left + 180 to left + 330)
        int configLeft = left + 180;
        int configTop = top + 42;

        // 1. Items per round
        itemsDecBtn = this.addRenderableWidget(Button.builder(Component.literal("-"), btn -> {
            if (itemsPerRound > 1) { itemsPerRound--; rebuildWidgets(); }
        }).bounds(configLeft + 90, configTop, 18, 18).build());

        itemsIncBtn = this.addRenderableWidget(Button.builder(Component.literal("+"), btn -> {
            if (itemsPerRound < 4) { itemsPerRound++; rebuildWidgets(); }
        }).bounds(configLeft + 130, configTop, 18, 18).build());

        // 2. Starting HP
        hpDecBtn = this.addRenderableWidget(Button.builder(Component.literal("-"), btn -> {
            if (startingHp > 1) { startingHp--; rebuildWidgets(); }
        }).bounds(configLeft + 90, configTop + 26, 18, 18).build());

        hpIncBtn = this.addRenderableWidget(Button.builder(Component.literal("+"), btn -> {
            if (startingHp < 6) { startingHp++; rebuildWidgets(); }
        }).bounds(configLeft + 130, configTop + 26, 18, 18).build());

        // 3. Max Rounds
        roundsDecBtn = this.addRenderableWidget(Button.builder(Component.literal("-"), btn -> {
            if (maxRounds > 1) { maxRounds--; rebuildWidgets(); }
        }).bounds(configLeft + 90, configTop + 52, 18, 18).build());

        roundsIncBtn = this.addRenderableWidget(Button.builder(Component.literal("+"), btn -> {
            if (maxRounds < 5) { maxRounds++; rebuildWidgets(); }
        }).bounds(configLeft + 130, configTop + 52, 18, 18).build());

        // 4. Solo Testing Mode Toggle
        soloToggleBtn = this.addRenderableWidget(Button.builder(
                Component.literal(allowSolo ? "§a[ON]" : "§c[OFF]"),
                btn -> {
                    allowSolo = !allowSolo;
                    rebuildWidgets();
                }
        ).bounds(configLeft + 90, configTop + 78, 58, 18).build());

        // Bottom Action Bar
        int bottomY = top + dialogH - 28;

        startMatchBtn = this.addRenderableWidget(Button.builder(
                Component.literal(isMatchActive ? "§a[RESTART MATCH]" : "§a§l▶ START MATCH"),
                btn -> {
                    BuckshotNetwork.sendToServer(new AdminTableActionPacket(
                            tablePos, AdminTableActionPacket.ACTION_START_MATCH,
                            new ArrayList<>(selectedPlayerUuids),
                            itemsPerRound, startingHp, maxRounds, allowSolo
                    ));
                    this.onClose();
                }
        ).bounds(left + 10, bottomY, 120, 20).build());

        stopMatchBtn = this.addRenderableWidget(Button.builder(
                Component.literal("§c§l⏹ STOP MATCH"),
                btn -> {
                    BuckshotNetwork.sendToServer(new AdminTableActionPacket(
                            tablePos, AdminTableActionPacket.ACTION_STOP_MATCH,
                            new ArrayList<>(selectedPlayerUuids),
                            itemsPerRound, startingHp, maxRounds, allowSolo
                    ));
                    this.onClose();
                }
        ).bounds(left + 135, bottomY, 110, 20).build());
        stopMatchBtn.active = isMatchActive;

        this.addRenderableWidget(Button.builder(
                Component.literal("§7✕ Close"),
                btn -> this.onClose()
        ).bounds(left + 250, bottomY, 80, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);

        int dialogW = 340;
        int dialogH = 220;
        int left = (this.width - dialogW) / 2;
        int top = (this.height - dialogH) / 2;

        // Background Slate Box & CRT Glow borders
        graphics.fill(left, top, left + dialogW, top + dialogH, 0xEE12161E);
        graphics.fill(left, top, left + dialogW, top + 1, 0xFFC89B3C);
        graphics.fill(left, top + 26, left + dialogW, top + 27, 0xFF353C48);
        graphics.fill(left + 170, top + 27, left + 171, top + dialogH - 34, 0xFF353C48);
        graphics.fill(left, top + dialogH - 34, left + dialogW, top + dialogH - 33, 0xFF353C48);

        // Header Title
        graphics.drawString(this.font, "§6§lBUCKSHOT ROULETTE §7- §eTABLE CONTROL PANEL", left + 12, top + 10, 0xFFFFFF);

        // Left Panel: Enlisted Players
        graphics.drawString(this.font, "§ePLAYER SEATS §7(" + selectedPlayerUuids.size() + "/10 Enlisted)", left + 12, top + 31, 0xFFD27D);
        if (nearbyPlayers.isEmpty()) {
            graphics.drawString(this.font, "§7No nearby players found.", left + 12, top + 50, 0x888888);
        } else {
            int maxVisible = Math.min(6, nearbyPlayers.size());
            for (int i = 0; i < maxVisible; i++) {
                OpenAdminPanelPacket.PlayerEntry p = nearbyPlayers.get(i);
                int rowY = top + 47 + (i * 22);
                boolean isSelected = selectedPlayerUuids.contains(p.uuid);
                String prefix = isSelected ? "§a" + (i + 1) + ". " : "§8" + (i + 1) + ". ";
                String nameStr = prefix + (isSelected ? "§f" : "§7") + p.name;
                graphics.drawString(this.font, nameStr, left + 12, rowY, 0xFFFFFF);
                graphics.drawString(this.font, "§8" + p.distance + "m", left + 88, rowY, 0xAAAAAA);
            }
        }

        // Right Panel: Match Rules
        int configLeft = left + 180;
        int configTop = top + 31;
        graphics.drawString(this.font, "§eMATCH RULES", configLeft, configTop, 0xFFD27D);

        // Row 1: Items
        graphics.drawString(this.font, "§7Items / Round:", configLeft, configTop + 16, 0xCCCCCC);
        graphics.drawString(this.font, "§e§l" + itemsPerRound, configLeft + 114, configTop + 16, 0xFFFF55);

        // Row 2: Starting HP
        graphics.drawString(this.font, "§7Starting HP:", configLeft, configTop + 42, 0xCCCCCC);
        graphics.drawString(this.font, "§b§l" + startingHp, configLeft + 114, configTop + 42, 0x55FFFF);

        // Row 3: Max Rounds
        graphics.drawString(this.font, "§7Max Rounds:", configLeft, configTop + 68, 0xCCCCCC);
        graphics.drawString(this.font, "§6§l" + maxRounds, configLeft + 114, configTop + 68, 0xFFAA00);

        // Row 4: Solo Mode
        graphics.drawString(this.font, "§7Solo Practice:", configLeft, configTop + 94, 0xCCCCCC);

        // Status banner above buttons
        String status = isMatchActive ? "§c● Match Currently In Progress" : "§a● Table Idle - Ready to Start";
        graphics.drawString(this.font, status, left + 12, top + dialogH - 46, 0xFFFFFF);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
