package com.buckshot.utils;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class ActionBarManager {

    public static void sendActionBar(Player player, String message) {
        if (player == null || !player.isOnline()) return;
        player.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(message));
    }

    public static void sendTurnIndicator(Player player, int timeLeft) {
        sendActionBar(player, "§e⏱ Giliran aktif | " + timeLeft + "s");
    }

    public static void sendBulletCount(Player player, int live, int blank) {
        sendActionBar(player, "§c🔫 Peluru: " + live + " Live §f| §a" + blank + " Blank");
    }

    public static void sendHealthIndicator(Player player, String playerName, int hp, int maxHp) {
        StringBuilder hpBar = new StringBuilder("§f" + playerName + ": ");
        for (int i = 0; i < maxHp; i++) {
            hpBar.append(i < hp ? "§c❤" : "§7♡");
        }
        sendActionBar(player, hpBar.toString());
    }

    public static void sendGameOver(Player player, String message) {
        sendActionBar(player, message);
    }

    public static void sendVictory(Player player) {
        sendActionBar(player, "§6🏆 VICTORY! 🏆");
    }

    // Stress and danger level indicators
    public enum DangerLevel {
        SAFE(0.0, "§a§l🟢 AMAN", "Situasi relatif aman. Peluang baik."),
        LOW(0.3, "§e§l🟡 HATI-HATI", "Sedikit peluru hidup. Tetap waspada."),
        MEDIUM(0.5, "§6§l🟠 BERBAHAYA", "Setengah peluru hidup. Hati-hati!"),
        HIGH(0.7, "§c§l🔴 SANGAT BERBAHAYA", "Sebagian besar peluru hidup!"),
        CRITICAL(0.9, "§4§l⚠ KRITIKAL", "Hampir semua peluru hidup! Mati!"),

        ;

        private final double threshold;
        private final String colorCode;
        private final String description;

        DangerLevel(double threshold, String colorCode, String description) {
            this.threshold = threshold;
            this.colorCode = colorCode;
            this.description = description;
        }

        public static DangerLevel fromRatio(double ratio) {
            if (ratio >= 0.9) return CRITICAL;
            if (ratio >= 0.7) return HIGH;
            if (ratio >= 0.5) return MEDIUM;
            if (ratio >= 0.3) return LOW;
            return SAFE;
        }

        public double getThreshold() { return threshold; }
        public String getColorCode() { return colorCode; }
        public String getDescription() { return description; }
    }

    public static void sendDangerIndicator(Player player, int liveBullets, int totalBullets, int playerHp, int playerMaxHp) {
        if (player == null || !player.isOnline()) return;

        double dangerRatio = totalBullets > 0 ? (double) liveBullets / totalBullets : 0;
        DangerLevel danger = DangerLevel.fromRatio(dangerRatio);

        // Build danger indicator
        StringBuilder indicator = new StringBuilder();
        indicator.append(danger.getColorCode()).append(" §l| §fDanger: ").append(dangerRatio > 0 ? String.format("%.0f%%", dangerRatio * 100) : "N/A");

        // HP danger indicator
        if (playerHp <= playerMaxHp * 0.25) {
            indicator.append(" §4💀 HP KRITIKAL!");
        } else if (playerHp <= playerMaxHp * 0.5) {
            indicator.append(" §c❤ HP Rendah");
        }

        sendActionBar(player, indicator.toString());
    }

    public static void sendTurnWarning(Player player, String currentPlayer, int timeLeft, boolean isYourTurn) {
        if (player == null || !player.isOnline()) return;

        String indicator;
        if (isYourTurn) {
            indicator = "§e§l⚔ GILIRAN KAMU! §r §7| §c⏱ " + timeLeft + "s";
        } else {
            indicator = "§7Giliran: §c" + currentPlayer + " §7| §e⏱ " + timeLeft + "s";
        }
        sendActionBar(player, indicator);
    }

    public static void sendProbabilityIndicator(Player player, double liveProbability) {
        if (player == null || !player.isOnline()) return;

        String probability;
        if (liveProbability >= 0.7) {
            probability = "§c⚠ LIVE: " + String.format("%.0f%%", liveProbability * 100);
        } else if (liveProbability >= 0.4) {
            probability = "§e⚡ LIVE: " + String.format("%.0f%%", liveProbability * 100);
        } else {
            probability = "§a✓ LIVE: " + String.format("%.0f%%", liveProbability * 100);
        }

        sendActionBar(player, probability);
    }

    public static void broadcastDangerToAll(Iterable<Player> players, int liveBullets, int totalBullets) {
        double dangerRatio = totalBullets > 0 ? (double) liveBullets / totalBullets : 0;
        DangerLevel danger = DangerLevel.fromRatio(dangerRatio);

        for (Player p : players) {
            if (p != null && p.isOnline()) {
                sendActionBar(p, danger.getColorCode() + " §l| §fPeluru: " + liveBullets + "/" + totalBullets + " §7(" + danger.getDescription() + ")");
            }
        }
    }
}