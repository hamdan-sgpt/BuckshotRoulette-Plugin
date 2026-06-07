package com.buckshot.listeners;

import com.buckshot.BuckshotRoulette;
import com.buckshot.game.BuckshotGame;
import com.buckshot.game.BuckshotPlayer;
import com.buckshot.utils.AudioManager;
import com.buckshot.utils.TacticalHints;
import com.buckshot.utils.VisualEffects;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public class QuitListener implements Listener {

    private final BuckshotRoulette plugin;

    public QuitListener(BuckshotRoulette plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        if (player == null) return;

        // Cleanup audio manager
        AudioManager audioManager = BuckshotRoulette.getInstance() != null ? BuckshotRoulette.getInstance().getAudioManager() : null;
        if (audioManager != null) {
            audioManager.cleanupPlayerAudio(player);
        }

        // Cleanup visual effects
        VisualEffects visualEffects = BuckshotRoulette.getInstance() != null ? BuckshotRoulette.getInstance().getVisualEffects() : null;
        if (visualEffects != null) {
            visualEffects.cleanupEffects(player.getUniqueId());
        }

        // Cleanup tactical hints
        TacticalHints tacticalHints = BuckshotRoulette.getInstance() != null ? BuckshotRoulette.getInstance().getTacticalHints() : null;
        if (tacticalHints != null) {
            tacticalHints.onGameEnd(player);
        }

        // Check if player is in an active game
        if (BuckshotRoulette.getInstance() == null) return;
        BuckshotGame game = BuckshotRoulette.getInstance().getGameManager().getPlayerGame(player);
        if (game != null && game.isGameActive()) {
            BuckshotPlayer bp = game.getBuckshotPlayer(player.getUniqueId());
            if (bp != null) {
                // Convert player to bot
                game.syncPlayerToBot(player, bp);
                game.broadcastToPlayers("§8[§c⚠§8] §c" + player.getName() + " §7keluar! Bot mengambil alih gilirannya.");
                
                // If it is currently this player's turn, trigger the bot turn
                if (game.currentPlayer() == bp) {
                    game.stopTurnTimer();
                    game.runBotTurn(bp);
                }
            }
        }
    }
}
