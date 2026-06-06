package com.buckshot;

import com.buckshot.commands.MainCommand;
import com.buckshot.game.GameManager;
import com.buckshot.utils.ArenaBuilder;
import com.buckshot.utils.BossBarManager;
import com.buckshot.utils.ConfigManager;
import org.bukkit.plugin.java.JavaPlugin;

public class BuckshotRoulette extends JavaPlugin {

    private static BuckshotRoulette instance;
    private GameManager gameManager;
    private ArenaBuilder arenaBuilder;
    private BossBarManager bossBarManager;
    private ConfigManager configManager;

    @Override
    public void onEnable() {
        instance = this;
        this.configManager = new ConfigManager(this);
        this.gameManager = new GameManager();
        this.arenaBuilder = new ArenaBuilder();
        this.bossBarManager = new BossBarManager();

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

        getLogger().info("§a═══════════════════════════════════════");
        getLogger().info("§a[ BuckshotRoulette ] Plugin enabled!");
        getLogger().info("§a[ Version ] 1.0.0");
        getLogger().info("§a[ Minecraft ] 1.21.11");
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
}