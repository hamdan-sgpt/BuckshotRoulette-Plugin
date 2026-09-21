package com.buckshot.listeners;

import com.buckshot.BuckshotRoulette;
import com.buckshot.game.BuckshotGame;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

public class MoveListener implements Listener {

    private final BuckshotRoulette plugin;

    public MoveListener(BuckshotRoulette plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        if (BuckshotRoulette.getInstance() == null) return;

        Player player = event.getPlayer();
        if (player == null) return;

        // Check if player is in an active game and block movement (or during reload)
        BuckshotGame game = BuckshotRoulette.getInstance().getGameManager().getPlayerGame(player);
        if (game != null && game.isGameActive() && (game.isReloading() || player.getGameMode() != org.bukkit.GameMode.SPECTATOR)) {
            // Allow looking around but block positional movement
            if (event.getFrom().getBlockX() != event.getTo().getBlockX() ||
                event.getFrom().getBlockY() != event.getTo().getBlockY() ||
                event.getFrom().getBlockZ() != event.getTo().getBlockZ()) {

                // Block actual movement, preserve look direction
                event.getTo().setX(event.getFrom().getX());
                event.getTo().setY(event.getFrom().getY());
                event.getTo().setZ(event.getFrom().getZ());
            }
        }
    }
}