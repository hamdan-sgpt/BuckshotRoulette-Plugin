package com.buckshot.utils;

import com.buckshot.game.BuckshotGame;
import com.buckshot.game.BuckshotPlayer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

public class BuckshotScoreboard {

    public static void updateScoreboard(BuckshotGame game) {
        if (!game.isGameActive()) return;

        for (BuckshotPlayer bp : game.getPlayers()) {
            if (bp.isBot()) continue;
            Player player = Bukkit.getPlayer(bp.getUuid());
            if (player != null && player.isOnline()) {
                Scoreboard board = player.getScoreboard();
                if (board == null || board == Bukkit.getScoreboardManager().getMainScoreboard()) {
                    board = Bukkit.getScoreboardManager().getNewScoreboard();
                    player.setScoreboard(board);
                }

                Objective obj = board.getObjective("buckshot");
                if (obj == null) {
                    obj = board.registerNewObjective("buckshot", "dummy", "§c§lBUCKSHOT ROULETTE");
                    obj.setDisplaySlot(DisplaySlot.SIDEBAR);
                }

                // Clear old scores to prevent duplicates
                for (String entry : board.getEntries()) {
                    board.resetScores(entry);
                }

                int line = 10;
                obj.getScore("§7Ronde: §e" + game.getCurrentRound()).setScore(line--);
                
                String turnName = game.getCurrentPlayer() != null ? game.getCurrentPlayer().getName() : "-";
                obj.getScore("§7Giliran: §a" + turnName).setScore(line--);
                
                obj.getScore(" ").setScore(line--);
                
                obj.getScore("§cPeluru Awal (LIVE): §c" + game.getInitialLiveBullets()).setScore(line--);
                obj.getScore("§aPeluru Awal (BLANK): §a" + game.getInitialBlankBullets()).setScore(line--);
                
                obj.getScore("  ").setScore(line--);
                
                obj.getScore("§7Sisa Pemain: §f" + game.getAlivePlayers().size()).setScore(line--);
            }
        }
    }

    public static void removeScoreboard(BuckshotGame game) {
        for (BuckshotPlayer bp : game.getPlayers()) {
            if (!bp.isBot()) {
                Player player = Bukkit.getPlayer(bp.getUuid());
                if (player != null && player.isOnline()) {
                    player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
                }
            }
        }
    }
}
