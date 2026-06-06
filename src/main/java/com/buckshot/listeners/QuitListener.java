package com.buckshot.listeners;

import com.buckshot.BuckshotRoulette;
import com.buckshot.game.BuckshotGame;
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

        // Check if player is in an active game
        BuckshotGame game = BuckshotRoulette.getInstance().getGameManager().getPlayerGame(player);
        if (game != null && game.isGameActive()) {
            game.removePlayer(player);
        }
    }
}
