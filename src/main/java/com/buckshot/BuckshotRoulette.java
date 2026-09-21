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
import java.io.File;

public class BuckshotRoulette extends JavaPlugin {

    private static BuckshotRoulette instance;
    private GameManager gameManager;
    private ArenaBuilder arenaBuilder;
    private BossBarManager bossBarManager;
    private ConfigManager configManager;
    private VisualEffects visualEffects;
    private AudioManager audioManager;
    private TacticalHints tacticalHints;
    private String resolvedResourcePackUrl;
    private com.buckshot.utils.ResourcePackServer resourcePackServer;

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
        getServer().getPluginManager().registerEvents(new com.buckshot.listeners.TableShotgunListener(this), this);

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
        String manualUrl = configManager.getResourcePackUrl();
        if (manualUrl != null && !manualUrl.isEmpty()) {
            resolvedResourcePackUrl = manualUrl;
            getLogger().info("§a[ Resource Pack ] URL configured in config.yml: " + manualUrl);
            return;
        }

        // Local server
        if (configManager.isLocalResourcePackEnabled()) {
            // Save resource pack from jar if not exists
            File file = new File(getDataFolder(), "BuckshotRoulette_ResourcePack.zip");
            if (!file.exists()) {
                getLogger().info("§e[ Resource Pack ] Extracting BuckshotRoulette_ResourcePack.zip to data folder...");
                saveResource("BuckshotRoulette_ResourcePack.zip", false);
            }

            int port = configManager.getLocalResourcePackPort();
            String bind = configManager.getLocalResourcePackBind();
            String host = configManager.getLocalResourcePackHost();

            // Start HTTP server
            resourcePackServer = new com.buckshot.utils.ResourcePackServer(this);
            resourcePackServer.start(bind, port);

            if (host.equalsIgnoreCase("auto")) {
                getLogger().info("§e[ Resource Pack ] Resolving public IP address asynchronously...");
                getServer().getScheduler().runTaskAsynchronously(this, () -> {
                    String publicIp = getPublicIp();
                    resolvedResourcePackUrl = "http://" + publicIp + ":" + port + "/resourcepack.zip";
                    getServer().getScheduler().runTask(this, () -> {
                        getLogger().info("§a[ Resource Pack ] Resource pack URL set to: " + resolvedResourcePackUrl);
                    });
                });
            } else {
                resolvedResourcePackUrl = "http://" + host + ":" + port + "/resourcepack.zip";
                getLogger().info("§a[ Resource Pack ] Resource pack URL set to: " + resolvedResourcePackUrl);
            }
        } else {
            getLogger().info("§e[ Resource Pack ] Local server disabled and no manual URL provided.");
        }
    }

    private String getPublicIp() {
        try {
            java.net.URL url = new java.net.URL("https://api.ipify.org");
            java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            try (java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(conn.getInputStream()))) {
                return reader.readLine().trim();
            }
        } catch (Exception e) {
            getLogger().warning("§c[ Resource Pack ] Failed to resolve public IP: " + e.getMessage() + ". Falling back to server IP.");
            String serverIp = getServer().getIp();
            if (serverIp != null && !serverIp.isEmpty()) {
                return serverIp;
            }
            return "127.0.0.1";
        }
    }

    public String getResolvedResourcePackUrl() {
        return resolvedResourcePackUrl;
    }

    @Override
    public void onDisable() {
        if (resourcePackServer != null) {
            resourcePackServer.stop();
        }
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