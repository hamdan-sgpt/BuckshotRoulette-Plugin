package com.buckshot.game;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.*;

public class GameManager {

    private final Map<UUID, BuckshotGame> activeGames;
    private final Map<UUID, UUID> playerToGame;
    private final Map<UUID, int[]> customHearts = new HashMap<>();

    public GameManager() {
        this.activeGames = new HashMap<>();
        this.playerToGame = new HashMap<>();
    }

    public void setCustomHearts(UUID hostUuid, int[] hearts) {
        customHearts.put(hostUuid, hearts);
    }

    public int[] getCustomHearts(UUID hostUuid) {
        return customHearts.get(hostUuid);
    }

    public BuckshotGame createGame(List<Player> players) {
        return createGame(players, 0);
    }

    public BuckshotGame createGame(List<Player> players, int botCount) {
        if (players == null || players.isEmpty()) {
            return null;
        }

        // Filter out null players
        List<Player> validPlayers = new ArrayList<>();
        for (Player p : players) {
            if (p != null && p.isOnline()) {
                validPlayers.add(p);
            }
        }

        if (validPlayers.isEmpty()) {
            return null;
        }

        UUID gameId = UUID.randomUUID();
        
        // Find custom hearts configuration from host
        UUID hostUuid = validPlayers.get(0).getUniqueId();
        int[] hearts = customHearts.get(hostUuid);
        if (hearts == null) {
            hearts = new int[]{3, 5, 4}; // default
        }

        BuckshotGame game = new BuckshotGame(gameId, validPlayers, hearts);

        activeGames.put(gameId, game);
        for (Player p : validPlayers) {
            playerToGame.put(p.getUniqueId(), gameId);
        }

        // Add virtual bots
        for (int i = 1; i <= botCount; i++) {
            game.addBot("Bot_" + i);
        }

        game.start();
        return game;
    }

    public BuckshotGame getGame(UUID gameId) {
        return activeGames.get(gameId);
    }

    public BuckshotGame getPlayerGame(Player player) {
        if (player == null) return null;
        UUID gameId = playerToGame.get(player.getUniqueId());
        return gameId != null ? activeGames.get(gameId) : null;
    }

    public BuckshotGame getPlayerGameByUUID(UUID uuid) {
        if (uuid == null) return null;
        UUID gameId = playerToGame.get(uuid);
        return gameId != null ? activeGames.get(gameId) : null;
    }

    public void removeGame(UUID gameId) {
        BuckshotGame game = activeGames.remove(gameId);
        if (game != null) {
            for (var player : game.getPlayers()) {
                playerToGame.remove(player.getUuid());
            }
        }
    }

    public void removePlayerFromGame(Player player) {
        if (player != null) {
            playerToGame.remove(player.getUniqueId());
        }
    }

    public boolean isPlayerInGame(Player player) {
        return player != null && playerToGame.containsKey(player.getUniqueId());
    }

    public boolean isPlayerInAnyGame(UUID uuid) {
        return uuid != null && playerToGame.containsKey(uuid);
    }

    public void endAllGames() {
        for (UUID gameId : new ArrayList<>(activeGames.keySet())) {
            BuckshotGame game = activeGames.get(gameId);
            if (game != null && game.isGameActive()) {
                try {
                    game.broadcastToPlayers("§c⚠ Game berakhir karena server restart.");
                    game.endGame();
                } catch (Exception e) {
                    // Log error but continue cleanup
                    Bukkit.getLogger().warning("[BuckshotRoulette] Error ending game: " + e.getMessage());
                }
            } else {
                removeGame(gameId);
            }
        }
        activeGames.clear();
        playerToGame.clear();
    }

    public Collection<BuckshotGame> getActiveGames() {
        return new ArrayList<>(activeGames.values());
    }

    public int getActiveGameCount() {
        return activeGames.size();
    }
}