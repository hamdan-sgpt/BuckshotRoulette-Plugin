package com.buckshot.game;

import org.bukkit.entity.Player;

import java.util.*;

public class GameManager {

    private final Map<UUID, BuckshotGame> activeGames;
    private final Map<UUID, UUID> playerToGame;

    public GameManager() {
        this.activeGames = new HashMap<>();
        this.playerToGame = new HashMap<>();
    }

    public BuckshotGame createGame(List<Player> players) {
        return createGame(players, 0);
    }

    public BuckshotGame createGame(List<Player> players, int botCount) {
        UUID gameId = UUID.randomUUID();
        BuckshotGame game = new BuckshotGame(gameId, players);

        activeGames.put(gameId, game);
        for (Player p : players) {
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
        UUID gameId = playerToGame.get(player.getUniqueId());
        return gameId != null ? activeGames.get(gameId) : null;
    }

    public BuckshotGame getPlayerGameByUUID(UUID uuid) {
        UUID gameId = playerToGame.get(uuid);
        return gameId != null ? activeGames.get(gameId) : null;
    }

    public void removeGame(UUID gameId) {
        BuckshotGame game = activeGames.get(gameId);
        if (game != null) {
            for (var player : game.getPlayers()) {
                playerToGame.remove(player.getUuid());
            }
        }
        activeGames.remove(gameId);
    }

    public void removePlayerFromGame(Player player) {
        playerToGame.remove(player.getUniqueId());
    }

    public boolean isPlayerInGame(Player player) {
        return playerToGame.containsKey(player.getUniqueId());
    }

    public boolean isPlayerInAnyGame(UUID uuid) {
        return playerToGame.containsKey(uuid);
    }

    public void endAllGames() {
        for (UUID gameId : new ArrayList<>(activeGames.keySet())) {
            BuckshotGame game = activeGames.get(gameId);
            if (game != null && game.isGameActive()) {
                game.broadcastToPlayers("§c⚠ Game berakhir karena server restart.");
                game.endGame();
            } else {
                removeGame(gameId);
            }
        }
    }

    public Collection<BuckshotGame> getActiveGames() {
        return activeGames.values();
    }

    public int getActiveGameCount() {
        return activeGames.size();
    }
}