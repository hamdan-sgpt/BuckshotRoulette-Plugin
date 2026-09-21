package com.buckshot.utils;

import com.buckshot.BuckshotRoulette;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;

public class ConfigManager {

    private final BuckshotRoulette plugin;
    private FileConfiguration config;

    // Game settings
    private int maxPlayers;
    private int minPlayers;
    private int turnTimeLimit;
    private int startingHp;
    private int minBullets;
    private int maxBullets;
    private boolean autoProceedAlwaysAllow;
    private boolean showBulletCount;

    // Arena settings
    private boolean autoGenerateArena;
    private int arenaBaseHeight;
    private int arenaRadius;
    private boolean cleanupAfterGame;
    private int cleanupDelay;

    // UI settings
    private boolean showBossbar;
    private boolean showActionbar;
    private int bossbarUpdateInterval;
    private boolean titleNotifications;
    private boolean soundEffects;

    // ResourcePack settings
    private String resourcePackUrl;
    private String resourcePackHash;
    private boolean resourcePackForced;
    private boolean localResourcePackEnabled;
    private int localResourcePackPort;
    private String localResourcePackHost;
    private String localResourcePackBind;

    // Messages
    private String prefix;
    private String gameStart;
    private String yourTurn;
    private String bulletLive;
    private String bulletBlank;
    private String winner;
    private String gameOver;

    public ConfigManager(BuckshotRoulette plugin) {
        this.plugin = plugin;
        loadConfig();
    }

    public void loadConfig() {
        // Save default config if not exists
        plugin.saveDefaultConfig();

        // Reload config from file
        plugin.reloadConfig();
        config = plugin.getConfig();

        // Load game settings
        maxPlayers = config.getInt("game.max-players", 10);
        minPlayers = config.getInt("game.min-players", 2);
        turnTimeLimit = config.getInt("game.turn-time-limit", 30);
        startingHp = config.getInt("game.starting-hp", 3);
        minBullets = config.getInt("game.min-bullets", 4);
        maxBullets = config.getInt("game.max-bullets", 8);
        autoProceedAlwaysAllow = config.getBoolean("game.auto-proceed-always-allow", true);
        showBulletCount = config.getBoolean("game.show-bullet-count", true);

        // Load arena settings
        autoGenerateArena = config.getBoolean("arena.auto-generate", true);
        arenaBaseHeight = config.getInt("arena.base-height", 150);
        arenaRadius = config.getInt("arena.radius", 15);
        cleanupAfterGame = config.getBoolean("arena.cleanup-after-game", true);
        cleanupDelay = config.getInt("arena.cleanup-delay", 30);

        // Load UI settings
        showBossbar = config.getBoolean("ui.show-bossbar", true);
        showActionbar = config.getBoolean("ui.show-actionbar", true);
        bossbarUpdateInterval = config.getInt("ui.bossbar-update-interval", 20);
        titleNotifications = config.getBoolean("ui.title-notifications", true);
        soundEffects = config.getBoolean("ui.sound-effects", true);

        // Load resource pack settings
        resourcePackUrl = config.getString("resourcepack.url", "");
        resourcePackHash = config.getString("resourcepack.hash", "");
        resourcePackForced = config.getBoolean("resourcepack.forced", false);
        localResourcePackEnabled = config.getBoolean("resourcepack.local.enabled", true);
        localResourcePackPort = config.getInt("resourcepack.local.port", 8008);
        localResourcePackHost = config.getString("resourcepack.local.host", "auto");
        localResourcePackBind = config.getString("resourcepack.local.bind", "0.0.0.0");

        // Load messages
        prefix = colorize(config.getString("messages.prefix", "&6[&eBuckshot&6] "));
        gameStart = colorize(config.getString("messages.game-start", "&aGame dimulai!"));
        yourTurn = colorize(config.getString("messages.your-turn", "&e&lGILIRAN KAMU!"));
        bulletLive = colorize(config.getString("messages.bullet-live", "&c💥 PELURU LIVE!"));
        bulletBlank = colorize(config.getString("messages.bullet-blank", "&a✅ PELURU BLANK!"));
        winner = colorize(config.getString("messages.winner", "&6🏆 PEMENANG: {player}"));
        gameOver = colorize(config.getString("messages.game-over", "&4💀 GAME OVER!"));

        plugin.getLogger().info("Configuration loaded successfully!");
    }

    private String colorize(String message) {
        if (message == null) return "";
        return message.replace("&", "§");
    }

    // Getters for all settings
    public int getMaxPlayers() { return maxPlayers; }
    public int getMinPlayers() { return minPlayers; }
    public int getTurnTimeLimit() { return turnTimeLimit; }
    public int getStartingHp() { return startingHp; }
    public int getMinBullets() { return minBullets; }
    public int getMaxBullets() { return maxBullets; }
    public boolean isAutoProceedAlwaysAllow() { return autoProceedAlwaysAllow; }
    public boolean isShowBulletCount() { return showBulletCount; }

    public boolean isAutoGenerateArena() { return autoGenerateArena; }
    public int getArenaBaseHeight() { return arenaBaseHeight; }
    public int getArenaRadius() { return arenaRadius; }
    public boolean isCleanupAfterGame() { return cleanupAfterGame; }
    public int getCleanupDelay() { return cleanupDelay; }

    public boolean isShowBossbar() { return showBossbar; }
    public boolean isShowActionbar() { return showActionbar; }
    public int getBossbarUpdateInterval() { return bossbarUpdateInterval; }
    public boolean isTitleNotifications() { return titleNotifications; }
    public boolean isSoundEffects() { return soundEffects; }

    public String getPrefix() { return prefix; }
    public String getGameStart() { return gameStart; }
    public String getYourTurn() { return yourTurn; }
    public String getBulletLive() { return bulletLive; }
    public String getBulletBlank() { return bulletBlank; }
    public String getWinner() { return winner; }
    public String getGameOver() { return gameOver; }

    // Resource Pack getters
    public String getResourcePackUrl() { return resourcePackUrl; }
    public String getResourcePackHash() { return resourcePackHash; }
    public boolean isResourcePackForced() { return resourcePackForced; }
    public boolean isLocalResourcePackEnabled() { return localResourcePackEnabled; }
    public int getLocalResourcePackPort() { return localResourcePackPort; }
    public String getLocalResourcePackHost() { return localResourcePackHost; }
    public String getLocalResourcePackBind() { return localResourcePackBind; }

    public String replacePlaceholders(String message, String... placeholders) {
        String result = message;
        for (int i = 0; i < placeholders.length - 1; i += 2) {
            result = result.replace(placeholders[i], placeholders[i + 1]);
        }
        return result;
    }
}