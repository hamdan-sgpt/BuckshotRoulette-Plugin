package com.buckshot.listeners;

import com.buckshot.BuckshotRoulette;
import com.buckshot.game.BuckshotGame;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

public class DeathListener implements Listener {

    private final BuckshotRoulette plugin;

    public DeathListener(BuckshotRoulette plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();

        BuckshotGame game = BuckshotRoulette.getInstance().getGameManager().getPlayerGame(player);
        if (game != null && game.isGameActive()) {
            // Clear drops so players can't get items
            event.getDrops().clear();
            event.setDroppedExp(0);
            event.setDeathMessage(null);

            // Immediately respawn player to prevent respawn screen
            Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
                if (player.isDead()) {
                    player.spigot().respawn();
                }
                // Set minimum health so they don't die again from vanilla
                player.setHealth(1.0);
            }, 1L);
        }
    }
}