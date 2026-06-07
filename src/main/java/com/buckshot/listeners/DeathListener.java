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
        if (BuckshotRoulette.getInstance() == null) return;

        Player player = event.getEntity();
        if (player == null) return;

        BuckshotGame game = BuckshotRoulette.getInstance().getGameManager().getPlayerGame(player);
        if (game != null && game.isGameActive()) {
            // Clear drops so players can't get items
            event.getDrops().clear();
            event.setDroppedExp(0);
            event.setDeathMessage(null);

            // Immediately respawn player to prevent respawn screen
            Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
                if (player.isDead() && player.isOnline()) {
                    player.spigot().respawn();
                }
                // Set minimum health so they don't die again from vanilla
                if (player.isOnline()) {
                    player.setHealth(1.0);
                }
            }, 1L);
        }
    }

    @org.bukkit.event.EventHandler
    public void onEntityDamage(org.bukkit.event.entity.EntityDamageEvent event) {
        if (BuckshotRoulette.getInstance() == null) return;
        if (!(event.getEntity() instanceof Player player)) return;
        
        BuckshotGame game = BuckshotRoulette.getInstance().getGameManager().getPlayerGame(player);
        if (game != null && game.isGameActive()) {
            event.setCancelled(true);
        }
    }

    @org.bukkit.event.EventHandler
    public void onFoodLevelChange(org.bukkit.event.entity.FoodLevelChangeEvent event) {
        if (BuckshotRoulette.getInstance() == null) return;
        if (!(event.getEntity() instanceof Player player)) return;

        BuckshotGame game = BuckshotRoulette.getInstance().getGameManager().getPlayerGame(player);
        if (game != null && game.isGameActive()) {
            event.setCancelled(true);
        }
    }

    @org.bukkit.event.EventHandler
    public void onEntityRegainHealth(org.bukkit.event.entity.EntityRegainHealthEvent event) {
        if (BuckshotRoulette.getInstance() == null) return;
        if (!(event.getEntity() instanceof Player player)) return;

        BuckshotGame game = BuckshotRoulette.getInstance().getGameManager().getPlayerGame(player);
        if (game != null && game.isGameActive()) {
            if (event.getRegainReason() != org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.CUSTOM) {
                event.setCancelled(true);
            }
        }
    }
}