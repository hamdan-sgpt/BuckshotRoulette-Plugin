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
        String resourcePackUrl = plugin.getResolvedResourcePackUrl();
        if (resourcePackUrl != null && !resourcePackUrl.isEmpty()) {
            // Add a slight delay to ensure the player is fully loaded before sending the prompt
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                if (event.getPlayer().isOnline()) {
                    String hashStr = plugin.getConfigManager().getResourcePackHash();
                    boolean forced = plugin.getConfigManager().isResourcePackForced();
                    
                    if (hashStr != null && !hashStr.isEmpty()) {
                        try {
                            byte[] hash = hexStringToByteArray(hashStr);
                            event.getPlayer().setResourcePack(resourcePackUrl, hash, forced);
                        } catch (Exception e) {
                            event.getPlayer().setResourcePack(resourcePackUrl);
                        }
                    } else {
                        try {
                            // Try calling with empty hash and forced setting
                            event.getPlayer().setResourcePack(resourcePackUrl, new byte[0], forced);
                        } catch (NoSuchMethodError | Exception e) {
                            event.getPlayer().setResourcePack(resourcePackUrl);
                        }
                    }
                }
            }, 20L); // 1 second delay
        }
    }

    private byte[] hexStringToByteArray(String s) {
        int len = s.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4)
                                 + Character.digit(s.charAt(i+1), 16));
        }
        return data;
    }
}
