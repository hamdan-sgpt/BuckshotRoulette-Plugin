package com.buckshot.utils;

import org.bukkit.Bukkit;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarFlag;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BossBarManager {

    private final Map<UUID, BossBar> playerBossBars;

    public BossBarManager() {
        this.playerBossBars = new HashMap<>();
    }

    public void updateBossBar(Player player, String title, double progress, BarColor color) {
        BossBar bossBar = playerBossBars.computeIfAbsent(player.getUniqueId(), uuid -> {
            BossBar bar = Bukkit.createBossBar(title, color, BarStyle.SOLID, BarFlag.PLAY_BOSS_MUSIC);
            bar.addPlayer(player);
            return bar;
        });

        bossBar.setTitle(title);
        bossBar.setProgress(progress);
        bossBar.setColor(color);
    }

    public void updateGameBossBar(java.util.List<Player> players, String bulletStatus, int aliveCount, int totalPlayers) {
        String title = "Buckshot Roulette | Live: " + bulletStatus;

        for (Player player : players) {
            double progress = (double) aliveCount / totalPlayers;
            BarColor color = progress > 0.5 ? BarColor.GREEN :
                           progress > 0.2 ? BarColor.YELLOW : BarColor.RED;

            updateBossBar(player, title, progress, color);
        }
    }

    public void showTurnNotification(Player currentPlayer, int timeLeft) {
        BossBar bossBar = playerBossBars.get(currentPlayer.getUniqueId());
        if (bossBar != null) {
            String title = "GILIRAN KAMU! - " + timeLeft + "s";
            bossBar.setTitle(title);
            bossBar.setColor(BarColor.YELLOW);
        }
    }

    public void showVictoryBossBar(Player winner) {
        BossBar bossBar = playerBossBars.get(winner.getUniqueId());
        if (bossBar != null) {
            bossBar.setTitle("🏆 KAMU MENANG! 🏆");
            bossBar.setColor(BarColor.PURPLE);
            bossBar.setProgress(1.0);
        }
    }

    public void removeBossBar(Player player) {
        BossBar bossBar = playerBossBars.remove(player.getUniqueId());
        if (bossBar != null) {
            bossBar.removeAll();
        }
    }

    public void clearAllBossBars() {
        for (BossBar bossBar : playerBossBars.values()) {
            bossBar.removeAll();
        }
        playerBossBars.clear();
    }
}