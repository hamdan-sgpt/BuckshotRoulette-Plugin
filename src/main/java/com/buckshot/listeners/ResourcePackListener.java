package com.buckshot.listeners;

import com.buckshot.BuckshotRoulette;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class ResourcePackListener implements Listener {
    private final BuckshotRoulette plugin;

    public ResourcePackListener(BuckshotRoulette plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        // Temporarily disabled auto-apply resource pack
        /*
        String resourcePackUrl = plugin.getConfigManager().getResourcePackUrl();
        if (resourcePackUrl != null && !resourcePackUrl.isEmpty()) {
            // Add a slight delay to ensure the player is fully loaded before sending the prompt
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                if (event.getPlayer().isOnline()) {
                    event.getPlayer().setResourcePack(resourcePackUrl);
                }
            }, 20L); // 1 second delay
        }
        */
    }
}
