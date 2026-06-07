package com.buckshot.utils;

import com.buckshot.BuckshotRoulette;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.Location;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class AudioManager {

    private final Map<UUID, List<BukkitRunnable>> activeAudioTasks;
    private final Map<UUID, BukkitRunnable> playerHeartbeatTasks;
    private final Map<UUID, Boolean> ambientMusicEnabled;

    private static final float DEFAULT_VOLUME = 0.8f;
    private static final float HEARTBEAT_VOLUME = 0.3f;

    public AudioManager() {
        this.activeAudioTasks = new ConcurrentHashMap<>();
        this.playerHeartbeatTasks = new ConcurrentHashMap<>();
        this.ambientMusicEnabled = new ConcurrentHashMap<>();
    }

    public void playGunshot(Player player, boolean isLive) {
        if (player == null || !player.isOnline()) return;
        Location loc = player.getLocation();

        if (isLive) {
            // Live bullet - loud explosion
            player.playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 0.6f);
            player.playSound(loc, Sound.ENTITY_WITHER_HURT, 0.5f, 0.5f);
            player.playSound(loc, Sound.ENTITY_GENERIC_HURT, 0.6f, 0.4f);

            // Echo effect
            Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
                if (player.isOnline()) {
                    player.playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 0.4f, 0.4f);
                }
            }, 5L);

            Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
                if (player.isOnline()) {
                    player.playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 0.2f, 0.3f);
                }
            }, 10L);
        } else {
            // Blank - click and puff
            player.playSound(loc, Sound.BLOCK_WOODEN_BUTTON_CLICK_ON, 0.8f, 2.0f);
            player.playSound(loc, Sound.ENTITY_GENERIC_DRINK, 0.3f, 1.5f);
        }
    }

    public void playGunshot(Location loc, boolean isLive) {
        if (loc == null || loc.getWorld() == null) return;

        if (isLive) {
            loc.getWorld().playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 0.6f);
            loc.getWorld().playSound(loc, Sound.ENTITY_WITHER_HURT, 0.5f, 0.5f);
        } else {
            loc.getWorld().playSound(loc, Sound.BLOCK_WOODEN_BUTTON_CLICK_ON, 0.8f, 2.0f);
        }
    }

    public void playPumpActionSound(Player player) {
        if (player == null || !player.isOnline()) return;
        Location loc = player.getLocation();

        player.playSound(loc, Sound.ITEM_CROSSBOW_LOADING_START, 0.8f, 1.2f);
        player.playSound(loc, Sound.BLOCK_CHEST_LOCKED, 0.4f, 0.5f);

        // Mechanical sounds
        Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
            if (player.isOnline()) {
                player.playSound(loc, Sound.BLOCK_PISTON_CONTRACT, 0.3f, 1.5f);
            }
        }, 3L);
    }

    public void playPumpActionSound(Location loc) {
        if (loc == null || loc.getWorld() == null) return;

        loc.getWorld().playSound(loc, Sound.ITEM_CROSSBOW_LOADING_START, 0.8f, 1.2f);
        loc.getWorld().playSound(loc, Sound.BLOCK_CHEST_LOCKED, 0.4f, 0.5f);

        Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
            loc.getWorld().playSound(loc, Sound.BLOCK_PISTON_CONTRACT, 0.3f, 1.5f);
        }, 3L);
    }

    public void playEmptyClickSound(Player player) {
        if (player == null || !player.isOnline()) return;
        Location loc = player.getLocation();

        player.playSound(loc, Sound.BLOCK_WOODEN_BUTTON_CLICK_OFF, 1.0f, 1.5f);
        player.playSound(loc, Sound.BLOCK_NOTE_BLOCK_BASS, 0.3f, 0.5f);
    }

    public void playEmptyClickSound(Location loc) {
        if (loc == null || loc.getWorld() == null) return;

        loc.getWorld().playSound(loc, Sound.BLOCK_WOODEN_BUTTON_CLICK_OFF, 1.0f, 1.5f);
    }

    public void playReloadSound(Location loc) {
        if (loc == null || loc.getWorld() == null) return;

        loc.getWorld().playSound(loc, Sound.BLOCK_CHEST_LOCKED, 1.0f, 0.5f);
        loc.getWorld().playSound(loc, Sound.ITEM_CROSSBOW_LOADING_START, 0.8f, 1.2f);

        Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
            loc.getWorld().playSound(loc, Sound.BLOCK_PISTON_CONTRACT, 0.5f, 1.5f);
        }, 5L);
    }

    public void startHeartbeat(Player player, int hp, int maxHp) {
        if (player == null || !player.isOnline()) return;

        // Cancel existing heartbeat
        stopHeartbeat(player);

        // Only play heartbeat when HP is low (below 50%)
        if (hp >= maxHp * 0.5) return;

        // Calculate heartbeat interval based on HP (lower HP = faster heartbeat)
        double hpRatio = (double) hp / maxHp;
        int interval = (int) (40 - (1 - hpRatio) * 30); // 10-40 ticks

        BukkitRunnable heartbeat = new BukkitRunnable() {
            @Override
            public void run() {
                if (!player.isOnline() || player.isDead()) {
                    cancel();
                    return;
                }

                Location loc = player.getLocation();
                float pitch = 1.0f + (float) (1 - hpRatio) * 0.5f;
                float volume = HEARTBEAT_VOLUME * (float) (1 - hpRatio + 0.3f);

                player.playSound(loc, Sound.BLOCK_NOTE_BLOCK_BASS, volume, pitch);

                // Double beat effect
                Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
                    if (player.isOnline()) {
                        player.playSound(loc, Sound.BLOCK_NOTE_BLOCK_BASS, volume * 0.7f, pitch * 0.9f);
                    }
                }, 4L);

            }
        };

        heartbeat.runTaskTimer(BuckshotRoulette.getInstance(), interval, interval);
        playerHeartbeatTasks.put(player.getUniqueId(), heartbeat);
    }

    public void stopHeartbeat(Player player) {
        BukkitRunnable task = playerHeartbeatTasks.remove(player.getUniqueId());
        if (task != null && !task.isCancelled()) {
            task.cancel();
        }
    }

    public void playDealerVoice(Player player, String message) {
        if (player == null || !player.isOnline()) return;
        Location loc = player.getLocation();

        player.playSound(loc, Sound.BLOCK_BELL_USE, 0.5f, 1.0f);

        Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
            if (player.isOnline()) {
                player.playSound(loc, Sound.BLOCK_BELL_USE, 0.3f, 0.8f);
            }
        }, 10L);
    }

    public void playAmbientMusic(Player player, int gamePhase) {
        if (player == null || !player.isOnline()) return;
        if (!ambientMusicEnabled.getOrDefault(player.getUniqueId(), true)) return;

        Location loc = player.getLocation();

        switch (gamePhase) {
            case 0 -> {
                // Lobby - calm tension
                player.playSound(loc, Sound.MUSIC_DISC_PIGSTEP, 0.15f, 0.5f);
            }
            case 1 -> {
                // Round 1 - building tension
                player.playSound(loc, Sound.MUSIC_DISC_13, 0.2f, 0.6f);
            }
            case 2 -> {
                // Round 2 - high tension
                player.playSound(loc, Sound.MUSIC_DISC_OTHERSIDE, 0.25f, 0.7f);
            }
            case 3 -> {
                // Round 3 - maximum tension
                player.playSound(loc, Sound.MUSIC_DISC_13, 0.3f, 0.8f);
            }
        }
    }

    public void playVictorySound(Player player) {
        if (player == null || !player.isOnline()) return;
        Location loc = player.getLocation();

        player.playSound(loc, Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);

        Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
            if (player.isOnline()) {
                player.playSound(loc, Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 0.5f, 1.0f);
            }
        }, 5L);

        Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
            if (player.isOnline()) {
                player.playSound(loc, Sound.ENTITY_PLAYER_LEVELUP, 0.8f, 1.2f);
            }
        }, 15L);
    }

    public void playDeathSound(Player player) {
        if (player == null || !player.isOnline()) return;
        Location loc = player.getLocation();

        player.playSound(loc, Sound.ENTITY_WITHER_DEATH, 1.0f, 0.5f);
        player.playSound(loc, Sound.ENTITY_GENERIC_HURT, 0.8f, 0.3f);
    }

    public void playDamageSound(Player player, int damage) {
        if (player == null || !player.isOnline()) return;
        Location loc = player.getLocation();

        // More dramatic sounds based on damage
        if (damage >= 2) {
            player.playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 0.8f, 0.5f);
            player.playSound(loc, Sound.ENTITY_WITHER_HURT, 0.6f, 0.4f);
        } else {
            player.playSound(loc, Sound.ENTITY_GENERIC_HURT, 0.6f, 0.6f);
        }
    }

    public void playItemUseSound(Player player, String itemType) {
        if (player == null || !player.isOnline()) return;
        Location loc = player.getLocation();

        switch (itemType) {
            case "MAGNIFYING_GLASS" -> {
                player.playSound(loc, Sound.BLOCK_RESPAWN_ANCHOR_CHARGE, 1.0f, 1.5f);
                player.playSound(loc, Sound.BLOCK_BEACON_ACTIVATE, 0.5f, 1.5f);
            }
            case "CIGARETTE" -> {
                player.playSound(loc, Sound.ENTITY_GENERIC_BURN, 1.0f, 1.0f);
            }
            case "BEER" -> {
                player.playSound(loc, Sound.ENTITY_GENERIC_DRINK, 1.0f, 0.8f);
                player.playSound(loc, Sound.ITEM_CROSSBOW_LOADING_START, 0.5f, 1.2f);
            }
            case "HANDCUFFS" -> {
                player.playSound(loc, Sound.BLOCK_CHAIN_PLACE, 1.0f, 1.0f);
            }
            case "HANDSAW" -> {
                player.playSound(loc, Sound.BLOCK_ANVIL_USE, 1.0f, 0.8f);
                player.playSound(loc, Sound.BLOCK_METAL_BREAK, 0.5f, 1.5f);
            }
            case "BURNER_PHONE" -> {
                player.playSound(loc, Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.5f);
                player.playSound(loc, Sound.ENTITY_VEX_CHARGE, 0.5f, 1.0f);
            }
            case "INVERTER" -> {
                player.playSound(loc, Sound.BLOCK_BEACON_DEACTIVATE, 1.0f, 1.0f);
                player.playSound(loc, Sound.BLOCK_END_PORTAL_SPAWN, 0.5f, 0.5f);
            }
            case "ADRENALINE" -> {
                player.playSound(loc, Sound.ENTITY_ILLUSIONER_CAST_SPELL, 0.8f, 1.5f);
                player.playSound(loc, Sound.ENTITY_BLAZE_HURT, 0.5f, 1.2f);
            }
            case "EXPIRED_MEDICINE" -> {
                player.playSound(loc, Sound.ENTITY_ZOMBIE_INFECT, 0.5f, 1.0f);
            }
        }
    }

    public void playTurnStartSound(Player player) {
        if (player == null || !player.isOnline()) return;
        Location loc = player.getLocation();

        player.playSound(loc, Sound.BLOCK_NOTE_BLOCK_PLING, 0.5f, 1.0f);

        Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
            if (player.isOnline()) {
                player.playSound(loc, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.3f, 1.2f);
            }
        }, 5L);
    }

    public void playRoundStartSound(Player player, int round) {
        if (player == null || !player.isOnline()) return;
        Location loc = player.getLocation();

        player.playSound(loc, Sound.ENTITY_ENDER_DRAGON_GROWL, 0.5f, 0.8f);

        Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
            if (player.isOnline()) {
                player.playSound(loc, Sound.BLOCK_BEACON_ACTIVATE, 0.5f, 0.5f);
            }
        }, 10L);

        if (round >= 2) {
            Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
                if (player.isOnline()) {
                    player.playSound(loc, Sound.ENTITY_WITHER_SPAWN, 0.4f, 0.6f);
                }
            }, 20L);
        }
    }

    public void playWarningSound(Player player) {
        if (player == null || !player.isOnline()) return;
        Location loc = player.getLocation();

        player.playSound(loc, Sound.BLOCK_NOTE_BLOCK_BASS, 0.5f, 0.5f);
    }

    public void playCountdownTick(Player player, int secondsLeft) {
        if (player == null || !player.isOnline()) return;
        Location loc = player.getLocation();

        if (secondsLeft <= 5) {
            // Urgent ticking
            float pitch = 1.0f + (5 - secondsLeft) * 0.1f;
            player.playSound(loc, Sound.BLOCK_NOTE_BLOCK_BASS, 0.4f, pitch);
        } else if (secondsLeft == 10) {
            player.playSound(loc, Sound.BLOCK_NOTE_BLOCK_BASS, 0.3f, 1.0f);
        }
    }

    public void playGameStartSound(Player player) {
        if (player == null || !player.isOnline()) return;
        Location loc = player.getLocation();

        player.playSound(loc, Sound.ENTITY_ENDER_DRAGON_GROWL, 0.5f, 0.5f);

        Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
            if (player.isOnline()) {
                player.playSound(loc, Sound.BLOCK_BELL_USE, 0.5f, 1.0f);
            }
        }, 15L);
    }

    public void playGameEndSound(Player player, boolean isWinner) {
        if (player == null || !player.isOnline()) return;
        Location loc = player.getLocation();

        if (isWinner) {
            player.playSound(loc, Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
            Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
                if (player.isOnline()) {
                    player.playSound(loc, Sound.ENTITY_PLAYER_LEVELUP, 0.8f, 1.2f);
                }
            }, 10L);
        } else {
            player.playSound(loc, Sound.ENTITY_WITHER_DEATH, 0.8f, 0.5f);
        }
    }

    public void playFootstepSound(Player player) {
        if (player == null || !player.isOnline()) return;
        Location loc = player.getLocation();
        player.playSound(loc, Sound.BLOCK_WOODEN_BUTTON_CLICK_OFF, 0.1f, 1.0f);
    }

    public void playAmbientCreepySound(Location loc) {
        if (loc == null || loc.getWorld() == null) return;

        int soundType = new Random().nextInt(5);
        switch (soundType) {
            case 0 -> loc.getWorld().playSound(loc, Sound.AMBIENT_CAVE, 0.2f, 0.5f);
            case 1 -> loc.getWorld().playSound(loc, Sound.ENTITY_BAT_AMBIENT, 0.15f, 0.8f);
            case 2 -> loc.getWorld().playSound(loc, Sound.ENTITY_SPIDER_AMBIENT, 0.1f, 0.6f);
            case 3 -> loc.getWorld().playSound(loc, Sound.BLOCK_BASALT_STEP, 0.15f, 0.4f);
            case 4 -> loc.getWorld().playSound(loc, Sound.ENTITY_WITHER_AMBIENT, 0.2f, 0.5f);
        }
    }

    public void setAmbientMusicEnabled(Player player, boolean enabled) {
        ambientMusicEnabled.put(player.getUniqueId(), enabled);
    }

    public boolean isAmbientMusicEnabled(Player player) {
        return ambientMusicEnabled.getOrDefault(player.getUniqueId(), true);
    }

    public void cleanupPlayerAudio(Player player) {
        stopHeartbeat(player);
        List<BukkitRunnable> tasks = activeAudioTasks.remove(player.getUniqueId());
        if (tasks != null) {
            for (BukkitRunnable task : tasks) {
                if (!task.isCancelled()) {
                    task.cancel();
                }
            }
        }
        ambientMusicEnabled.remove(player.getUniqueId());
    }

    public void cleanupAllAudio() {
        for (List<BukkitRunnable> tasks : activeAudioTasks.values()) {
            for (BukkitRunnable task : tasks) {
                if (!task.isCancelled()) {
                    task.cancel();
                }
            }
        }
        activeAudioTasks.clear();
        playerHeartbeatTasks.clear();
        ambientMusicEnabled.clear();
    }

    public void playDramaticMusicSequence(Player player) {
        if (player == null || !player.isOnline()) return;
        Location loc = player.getLocation();

        // Build up dramatic tension
        player.playSound(loc, Sound.BLOCK_BEACON_ACTIVATE, 0.3f, 0.5f);

        Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
            if (player.isOnline()) {
                player.playSound(loc, Sound.BLOCK_NOTE_BLOCK_PLING, 0.3f, 0.8f);
            }
        }, 10L);

        Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
            if (player.isOnline()) {
                player.playSound(loc, Sound.BLOCK_BELL_USE, 0.4f, 0.7f);
            }
        }, 20L);

        Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
            if (player.isOnline()) {
                player.playSound(loc, Sound.ENTITY_ENDER_DRAGON_GROWL, 0.5f, 0.4f);
            }
        }, 30L);
    }
}