package com.buckshot.listeners;

import com.buckshot.BuckshotRoulette;
import com.buckshot.game.BuckshotGame;
import com.buckshot.game.BuckshotPlayer;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class JoinListener implements Listener {

    private final BuckshotRoulette plugin;

    public JoinListener(BuckshotRoulette plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (BuckshotRoulette.getInstance() == null) return;

        // Check if the player is mapped to an active game
        BuckshotGame game = BuckshotRoulette.getInstance().getGameManager().getPlayerGameByUUID(player.getUniqueId());
        
        if (game != null && game.isGameActive()) {
            BuckshotPlayer bp = game.getBuckshotPlayer(player.getUniqueId());
            if (bp != null && bp.isBot()) {
                // Restore the player from Bot state
                game.broadcastToPlayers("§8[§a✔§8] §a" + player.getName() + " §7kembali! Mengambil alih kendali dari Bot.");
                
                // Delay slightly to ensure player is fully loaded
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    if (player.isOnline()) {
                        // Restore game mode and teleport
                        player.setGameMode(GameMode.SURVIVAL);
                        org.bukkit.Location loc = game.getPlayerLocation(bp);
                        if (loc != null) {
                            player.teleport(loc);
                        }
                        
                        // Sync items and health
                        game.syncBotToPlayer(player, bp);
                        game.syncPlayerHealth(bp);
                        
                        // Ensure Scoreboard is shown
                        com.buckshot.utils.BuckshotScoreboard.updateScoreboard(game);
                    }
                }, 10L);
            }
        }
    }
}
