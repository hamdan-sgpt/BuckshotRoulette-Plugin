package com.buckshot;

import com.buckshot.commands.MainCommand;
import com.buckshot.game.GameManager;
import com.buckshot.utils.ArenaBuilder;
import com.buckshot.utils.AudioManager;
import com.buckshot.utils.BossBarManager;
import com.buckshot.utils.ConfigManager;
import com.buckshot.utils.TacticalHints;
import com.buckshot.utils.VisualEffects;
import org.bukkit.plugin.java.JavaPlugin;

public class BuckshotRoulette extends JavaPlugin {

    private static BuckshotRoulette instance;
    private GameManager gameManager;
    private ArenaBuilder arenaBuilder;
    private BossBarManager bossBarManager;
    private ConfigManager configManager;
    private VisualEffects visualEffects;
    private AudioManager audioManager;
    private TacticalHints tacticalHints;

    @Override
    public void onEnable() {
        instance = this;
        this.configManager = new ConfigManager(this);
        this.gameManager = new GameManager();
        this.arenaBuilder = new ArenaBuilder();
        this.bossBarManager = new BossBarManager();
        this.visualEffects = new VisualEffects();
        this.audioManager = new AudioManager();
        this.tacticalHints = new TacticalHints();

        // Set up resource pack if configured
        setupResourcePack();

        // Register commands
        getCommand("buckshot").setExecutor(new MainCommand(this));
        getCommand("buckshot").setTabCompleter(new MainCommand(this));
        getCommand("br").setExecutor(new MainCommand(this));
        getCommand("br").setTabCompleter(new MainCommand(this));

        // Register listeners
        getServer().getPluginManager().registerEvents(new com.buckshot.listeners.InteractListener(this), this);
        getServer().getPluginManager().registerEvents(new com.buckshot.listeners.GUIListener(this), this);
        getServer().getPluginManager().registerEvents(new com.buckshot.listeners.MoveListener(this), this);
        getServer().getPluginManager().registerEvents(new com.buckshot.listeners.DeathListener(this), this);
        getServer().getPluginManager().registerEvents(new com.buckshot.listeners.QuitListener(this), this);
        getServer().getPluginManager().registerEvents(new com.buckshot.listeners.ResourcePackListener(this), this);
        getServer().getPluginManager().registerEvents(new com.buckshot.listeners.JoinListener(this), this);

        getLogger().info("§a═══════════════════════════════════════");
        getLogger().info("§a[ BuckshotRoulette ] Plugin enabled!");
        getLogger().info("§a[ Version ] 1.0.0");
        getLogger().info("§a[ Minecraft ] 1.21.11");
        getLogger().info("§a[ Visual Effects ] §aENABLED");
        getLogger().info("§a[ Audio Manager ] §aENABLED");
        getLogger().info("§a[ Tactical Hints ] §aENABLED");
        getLogger().info("§a═══════════════════════════════════════");
    }

    private void setupResourcePack() {
        String resourcePackUrl = configManager.getResourcePackUrl();

        if (resourcePackUrl != null && !resourcePackUrl.isEmpty()) {
            getLogger().info("§a[ Resource Pack ] URL configured in config.yml");
            getLogger().info("§7  Note: Players will be prompted to download on join");
        } else {
            getLogger().info("§e[ Resource Pack ] Not configured.");
            getLogger().info("§7  1. Host BuckshotRoulette_ResourcePack.zip somewhere (Google Drive, etc)");
            getLogger().info("§7  2. Add URL to config.yml resourcepack.url");
            getLogger().info("§7  3. Restart server");
        }
    }

    @Override
    public void onDisable() {
        if (gameManager != null) {
            gameManager.endAllGames();
        }
        if (bossBarManager != null) {
            bossBarManager.clearAllBossBars();
        }
        if (audioManager != null) {
            audioManager.cleanupAllAudio();
        }
        if (visualEffects != null) {
            visualEffects.cleanupAllEffects();
        }
        getLogger().info("§c[ BuckshotRoulette ] Plugin disabled!");
    }

    public static BuckshotRoulette getInstance() {
        return instance;
    }

    public GameManager getGameManager() {
        return gameManager;
    }

    public ArenaBuilder getArenaBuilder() {
        return arenaBuilder;
    }

    public BossBarManager getBossBarManager() {
        return bossBarManager;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public VisualEffects getVisualEffects() {
        return visualEffects;
    }

    public AudioManager getAudioManager() {
        return audioManager;
    }

    public TacticalHints getTacticalHints() {
        return tacticalHints;
    }
}