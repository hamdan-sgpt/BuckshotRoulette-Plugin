package com.buckshot.utils;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.entity.Player;

public class ActionBarManager {

    public static void sendActionBar(Player player, String message) {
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
}