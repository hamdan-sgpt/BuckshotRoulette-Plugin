package com.buckshot.utils;

import com.buckshot.BuckshotRoulette;
import com.buckshot.game.BuckshotPlayer;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class VisualEffects {

    private static final Color BLOOD_RED = Color.fromRGB(180, 30, 30);
    private static final Color DARK_BLOOD = Color.fromRGB(120, 20, 20);
    private static final Color GUNSMOKE = Color.fromRGB(80, 80, 90);
    private static final Color MUZZLE_FLASH = Color.fromRGB(255, 200, 50);

    private final Map<UUID, List<BukkitRunnable>> activeEffects;

    public VisualEffects() {
        this.activeEffects = new ConcurrentHashMap<>();
    }

    public void playMuzzleFlash(Player player) {
        if (player == null || !player.isOnline()) return;
        Location loc = player.getLocation();
        World world = loc.getWorld();

        // Multi-layer muzzle flash
        // Layer 1: Bright core flash
        world.spawnParticle(Particle.EXPLOSION, loc.clone().add(0, 1.5, 0), 1, 0.0, 0.0, 0.0, 0.0);

        // Layer 2: Fire particles
        world.spawnParticle(Particle.FLAME, loc.clone().add(0, 1.5, 0), 15, 0.2, 0.2, 0.2, 0.05);
        world.spawnParticle(Particle.SOUL_FIRE_FLAME, loc.clone().add(0, 1.5, 0), 10, 0.2, 0.2, 0.2, 0.03);

        // Layer 3: Smoke ring
        world.spawnParticle(Particle.SMOKE, loc.clone().add(0, 1.5, 0), 8, 0.3, 0.3, 0.3, 0.02);

        // Sound
        world.playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 0.8f, 0.7f);
        world.playSound(loc, Sound.ITEM_FIRECHARGE_USE, 0.5f, 1.5f);
    }

    public void playMuzzleFlash(Location loc) {
        if (loc == null || loc.getWorld() == null) return;
        World world = loc.getWorld();

        world.spawnParticle(Particle.EXPLOSION, loc.clone().add(0, 1.5, 0), 1, 0.0, 0.0, 0.0, 0.0);
        world.spawnParticle(Particle.FLAME, loc.clone().add(0, 1.5, 0), 15, 0.2, 0.2, 0.2, 0.05);
        world.spawnParticle(Particle.SOUL_FIRE_FLAME, loc.clone().add(0, 1.5, 0), 10, 0.2, 0.2, 0.2, 0.03);
        world.spawnParticle(Particle.SMOKE, loc.clone().add(0, 1.5, 0), 8, 0.3, 0.3, 0.3, 0.02);

        world.playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 0.8f, 0.7f);
    }

    public void playBloodSplatter(Player player, int intensity) {
        if (player == null || !player.isOnline()) return;
        Location loc = player.getLocation();
        World world = loc.getWorld();

        for (int i = 0; i < intensity; i++) {
            world.spawnParticle(Particle.BLOCK, loc.clone().add(0, 1, 0), 5, 0.3, 0.3, 0.3, 0.1, Material.REDSTONE_BLOCK.createBlockData());
        }

        world.spawnParticle(Particle.BLOCK, loc.clone().add(0, 1.5, 0), 20, 0.5, 0.5, 0.5, 0.01, Material.REDSTONE_BLOCK.createBlockData());
        world.spawnParticle(Particle.BLOCK, loc.clone().add(0, 1.5, 0), 10, 0.4, 0.4, 0.4, 0.01, Material.NETHER_WART_BLOCK.createBlockData());
        world.spawnParticle(Particle.CRIT, loc.clone().add(0, 1, 0), 30, 0.6, 0.6, 0.6, 0.05);
        world.spawnParticle(Particle.BLOCK, loc.clone().add(0, 0.1, 0), 15, 0.4, 0.1, 0.4, 0.01,
            Material.REDSTONE_BLOCK.createBlockData());
    }

    public void playBloodSplatter(Location loc, int intensity) {
        if (loc == null || loc.getWorld() == null) return;
        World world = loc.getWorld();

        for (int i = 0; i < intensity; i++) {
            world.spawnParticle(Particle.BLOCK, loc.clone().add(0, 1, 0), 5, 0.3, 0.3, 0.3, 0.1, Material.REDSTONE_BLOCK.createBlockData());
        }

        world.spawnParticle(Particle.BLOCK, loc.clone().add(0, 1.5, 0), 20, 0.5, 0.5, 0.5, 0.01, Material.REDSTONE_BLOCK.createBlockData());
        world.spawnParticle(Particle.BLOCK, loc.clone().add(0, 1.5, 0), 10, 0.4, 0.4, 0.4, 0.01, Material.NETHER_WART_BLOCK.createBlockData());
        world.spawnParticle(Particle.CRIT, loc.clone().add(0, 1, 0), 30, 0.6, 0.6, 0.6, 0.05);
        world.spawnParticle(Particle.BLOCK, loc.clone().add(0, 0.1, 0), 15, 0.4, 0.1, 0.4, 0.01,
            Material.REDSTONE_BLOCK.createBlockData());
    }

    public void playShellCasingEjection(Player player) {
        if (player == null || !player.isOnline()) return;
        Location loc = player.getLocation();
        World world = loc.getWorld();

        // Shell casing particles (small golden bits)
        world.spawnParticle(Particle.ITEM_SNOWBALL, loc.clone().add(0.3, 1.3, 0), 3, 0.1, 0.1, 0.1, 0.01);
        world.spawnParticle(Particle.FALLING_DUST, loc.clone().add(0.3, 1.3, 0), 2, 0.05, 0.05, 0.05, 0.001, Material.GOLD_BLOCK.createBlockData());

        // Metallic sound
        world.playSound(loc, Sound.BLOCK_METAL_BREAK, 0.3f, 2.0f);
    }

    public void playSmokeTrail(Location loc, int duration) {
        if (loc == null || loc.getWorld() == null) return;
        World world = loc.getWorld();

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks >= duration) {
                    cancel();
                    return;
                }

                world.spawnParticle(Particle.SMOKE, loc.clone().add(0, 1.5, 0), 5, 0.2, 0.2, 0.2, 0.02);
                world.spawnParticle(Particle.CLOUD, loc.clone().add(0, 1.5, 0), 3, 0.15, 0.15, 0.15, 0.01);

                ticks++;
            }
        }.runTaskTimer(BuckshotRoulette.getInstance(), 0L, 3L);
    }

    public void playBlankSmoke(Player player) {
        // Player can be null for bots
        if (player == null) return;
        Location loc = player.getLocation();
        World world = loc.getWorld();

        // Large smoke puff
        world.spawnParticle(Particle.CLOUD, loc.clone().add(0, 1.5, 0), 40, 0.6, 0.6, 0.6, 0.05);
        world.spawnParticle(Particle.SMOKE, loc.clone().add(0, 1.5, 0), 30, 0.5, 0.5, 0.5, 0.03);

        // Dramatic "click" smoke
        world.spawnParticle(Particle.FALLING_DUST, loc.clone().add(0, 1.5, 0), 20, 0.3, 0.3, 0.3, 0.02, Material.COAL_BLOCK.createBlockData());

        // Sound
        world.playSound(loc, Sound.BLOCK_WOODEN_BUTTON_CLICK_ON, 0.8f, 2.0f);
    }

    public void playScreenShake(Player player, int duration, double intensity) {
        if (player == null || !player.isOnline()) return;
        Location originalLoc = player.getLocation().clone();

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks >= duration || !player.isOnline()) {
                    cancel();
                    return;
                }

                double currentIntensity = intensity * (1.0 - (double) ticks / duration);

                // Random shake offset
                double offsetX = (Math.random() - 0.5) * currentIntensity;
                double offsetY = (Math.random() - 0.5) * currentIntensity * 0.5;
                double offsetZ = (Math.random() - 0.5) * currentIntensity;

                // Removed teleport to fix camera pull-down bug.
                // The vanilla damage animation provides natural screen shake.

                ticks++;
            }
        }.runTaskTimer(BuckshotRoulette.getInstance(), 0L, 1L);
    }

    public void playHeartbeatEffect(Player player, int hp, int maxHp) {
        if (player == null || !player.isOnline()) return;

        // Only play heartbeat when HP is low
        if (hp >= maxHp * 0.5) return;

        Location loc = player.getLocation();
        World world = loc.getWorld();

        // Calculate heartbeat intensity based on HP
        double intensity = 1.0 - ((double) hp / maxHp);

        // Heartbeat particles near player
        Particle.DustOptions heartColor = new Particle.DustOptions(Color.fromRGB(200, 50, 50), 0.5f);
        world.spawnParticle(Particle.HEART, loc.clone().add(0, 2, 0), 3, 0.2, 0.2, 0.2, 0.01, heartColor);

        // Sound based on intensity
        float pitch = 1.0f + (float) intensity * 0.5f;
        world.playSound(loc, Sound.BLOCK_NOTE_BLOCK_BASS, (float) intensity * 0.3f, pitch);
    }

    public void playDeathSequence(Player player) {
        Location loc = player.getLocation();
        World world = loc.getWorld();

        // Phase 1: Flash
        player.sendTitle("§4§l💀", "§7...", 5, 10, 5);

        // Phase 2: Particles
        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks > 20) {
                    cancel();
                    return;
                }

                // Expanding blood ring
                Particle.DustOptions blood = new Particle.DustOptions(BLOOD_RED, 0.8f);
                world.spawnParticle(Particle.DUST, loc.clone().add(0, 0.5, 0), 5, 0.2, 0.2, 0.2, 0.01, blood);
                world.spawnParticle(Particle.BLOCK, loc.clone().add(0, 0.1, 0), 3, 0.3, 0.05, 0.3, 0.01,
                    Material.REDSTONE_BLOCK.createBlockData());

                ticks++;
            }
        }.runTaskTimer(BuckshotRoulette.getInstance(), 0L, 2L);

        // Death sound
        world.playSound(loc, Sound.ENTITY_WITHER_DEATH, 1.0f, 0.5f);
        world.playSound(loc, Sound.ENTITY_GENERIC_HURT, 0.8f, 0.3f);
    }

    public void playVictorySequence(Player player) {
        Location loc = player.getLocation();
        World world = loc.getWorld();

        // Epic particles
        Color[] colors = {
            Color.fromRGB(255, 215, 0),
            Color.fromRGB(255, 100, 100),
            Color.fromRGB(100, 255, 100),
            Color.fromRGB(100, 100, 255),
            Color.fromRGB(255, 150, 255)
        };

        for (int i = 0; i < colors.length; i++) {
            final Color color = colors[i];
            final int delay = i * 8;

            new BukkitRunnable() {
                int ticks = 0;

                @Override
                public void run() {
                    if (ticks > 40) {
                        cancel();
                        return;
                    }

                    Particle.DustOptions dust = new Particle.DustOptions(color, 1.0f);
                    world.spawnParticle(Particle.DUST, loc.clone().add(0, 3, 0), 20, 1, 2, 1, 0.1, dust);

                    ticks++;
                }
            }.runTaskLater(BuckshotRoulette.getInstance(), delay + 2L);
        }

        // Victory sounds
        world.playSound(loc, Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
        world.playSound(loc, Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 0.5f, 1.0f);
    }

    public void playReloadAnimation(Player player) {
        Location loc = player.getLocation();
        World world = loc.getWorld();

        // Pump action animation
        world.playSound(loc, Sound.ITEM_CROSSBOW_LOADING_START, 0.8f, 1.2f);

        // Shell movement particles
        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks > 10) {
                    cancel();
                    return;
                }

                world.spawnParticle(Particle.ITEM_SNOWBALL, loc.clone().add(0.3, 1.3, 0), 2, 0.05, 0.05, 0.05, 0.01);

                ticks++;
            }
        }.runTaskTimer(BuckshotRoulette.getInstance(), 0L, 2L);
    }

    public void playAdrenalineEffect(Player player) {
        Location loc = player.getLocation();
        World world = loc.getWorld();

        // Energy burst
        Particle.DustOptions energy = new Particle.DustOptions(Color.fromRGB(255, 50, 50), 0.8f);
        world.spawnParticle(Particle.DUST, loc.clone().add(0, 1, 0), 30, 0.5, 0.5, 0.5, 0.05, energy);
        world.spawnParticle(Particle.EXPLOSION, loc.clone().add(0, 1.5, 0), 3, 0.0, 0.0, 0.0, 0.0);

        // Sound
        world.playSound(loc, Sound.ENTITY_ILLUSIONER_CAST_SPELL, 0.8f, 1.5f);
        world.playSound(loc, Sound.ENTITY_BLAZE_HURT, 0.5f, 1.2f);
    }

    public void playInverterEffect(Player player) {
        Location loc = player.getLocation();
        World world = loc.getWorld();

        // Reality warping effect
        Particle.DustOptions purple = new Particle.DustOptions(Color.fromRGB(150, 50, 200), 1.0f);
        Particle.DustOptions white = new Particle.DustOptions(Color.fromRGB(255, 255, 255), 0.8f);

        // Spiral effect
        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks > 30) {
                    cancel();
                    return;
                }

                double angle = ticks * 0.3;
                double radius = 0.5 + ticks * 0.05;
                double x = Math.cos(angle) * radius;
                double z = Math.sin(angle) * radius;

                Location spiralLoc = loc.clone().add(x, 1 + ticks * 0.1, z);
                world.spawnParticle(Particle.DUST, spiralLoc, 2, 0.1, 0.1, 0.1, 0.01, purple);
                world.spawnParticle(Particle.DUST, spiralLoc, 1, 0.1, 0.1, 0.1, 0.01, white);

                ticks++;
            }
        }.runTaskTimer(BuckshotRoulette.getInstance(), 0L, 1L);

        // Sound
        world.playSound(loc, Sound.BLOCK_BEACON_DEACTIVATE, 1.0f, 1.0f);
        world.playSound(loc, Sound.BLOCK_END_PORTAL_SPAWN, 0.5f, 0.5f);
    }

    public void playHandsawEffect(Player player) {
        Location loc = player.getLocation();
        World world = loc.getWorld();

        // Mechanical spinning effect
        Particle.DustOptions metal = new Particle.DustOptions(Color.fromRGB(150, 150, 160), 0.6f);
        world.spawnParticle(Particle.DUST, loc.clone().add(0, 1, 0), 20, 0.3, 0.3, 0.3, 0.05, metal);
        world.spawnParticle(Particle.ITEM_SNOWBALL, loc.clone().add(0, 1, 0), 15, 0.2, 0.2, 0.2, 0.02);

        // Sound
        world.playSound(loc, Sound.BLOCK_ANVIL_USE, 1.0f, 0.8f);
        world.playSound(loc, Sound.BLOCK_METAL_BREAK, 0.5f, 1.5f);
    }

    public void playMagnifyingGlassEffect(Player player, boolean isLive) {
        Location loc = player.getLocation();
        World world = loc.getWorld();

        if (isLive) {
            // Red warning glow
            Particle.DustOptions danger = new Particle.DustOptions(Color.fromRGB(200, 30, 30), 1.0f);
            world.spawnParticle(Particle.DUST, loc.clone().add(0, 1.5, 0), 30, 0.4, 0.4, 0.4, 0.05, danger);
            world.spawnParticle(Particle.EXPLOSION, loc.clone().add(0, 1.5, 0), 2, 0.0, 0.0, 0.0, 0.0);
            world.playSound(loc, Sound.BLOCK_RESPAWN_ANCHOR_CHARGE, 1.0f, 1.5f);
            world.playSound(loc, Sound.BLOCK_BEACON_ACTIVATE, 0.5f, 0.5f);
        } else {
            // Green safe glow
            Particle.DustOptions safe = new Particle.DustOptions(Color.fromRGB(50, 200, 50), 1.0f);
            world.spawnParticle(Particle.DUST, loc.clone().add(0, 1.5, 0), 30, 0.4, 0.4, 0.4, 0.05, safe);
            world.playSound(loc, Sound.BLOCK_BEACON_ACTIVATE, 0.8f, 1.5f);
        }
    }

    public void playBeerEffect(Player player, boolean isLive) {
        Location loc = player.getLocation();
        World world = loc.getWorld();

        // Ejected bullet
        world.spawnParticle(Particle.ITEM_SNOWBALL, loc.clone().add(0, 1.5, 0), 10, 0.2, 0.2, 0.2, 0.05);

        if (isLive) {
            // Red danger particles
            Particle.DustOptions danger = new Particle.DustOptions(Color.fromRGB(200, 30, 30), 0.8f);
            world.spawnParticle(Particle.DUST, loc.clone().add(0, 1.5, 0), 20, 0.3, 0.3, 0.3, 0.03, danger);
        } else {
            // Green safe particles
            Particle.DustOptions safe = new Particle.DustOptions(Color.fromRGB(50, 200, 50), 0.8f);
            world.spawnParticle(Particle.DUST, loc.clone().add(0, 1.5, 0), 20, 0.3, 0.3, 0.3, 0.03, safe);
        }

        world.playSound(loc, Sound.ENTITY_GENERIC_DRINK, 1.0f, 0.8f);
        world.playSound(loc, Sound.ITEM_CROSSBOW_LOADING_START, 0.5f, 1.2f);
    }

    public void playCigaretteEffect(Player player) {
        Location loc = player.getLocation();
        World world = loc.getWorld();

        // Smoke cloud
        world.spawnParticle(Particle.CLOUD, loc.clone().add(0, 1.5, 0), 25, 0.4, 0.4, 0.4, 0.03);
        world.spawnParticle(Particle.SMOKE, loc.clone().add(0, 1.5, 0), 15, 0.3, 0.3, 0.3, 0.02);

        // Healing sparkles
        Particle.DustOptions heal = new Particle.DustOptions(Color.fromRGB(100, 255, 100), 0.6f);
        world.spawnParticle(Particle.DUST, loc.clone().add(0, 1, 0), 15, 0.3, 0.3, 0.3, 0.05, heal);

        world.playSound(loc, Sound.ENTITY_GENERIC_BURN, 1.0f, 1.0f);
    }

    public void playHandcuffEffect(Player player, Player target) {
        Location playerLoc = player.getLocation();
        Location targetLoc = target.getLocation();
        World world = playerLoc.getWorld();

        // Chain particles
        Particle.DustOptions chain = new Particle.DustOptions(Color.fromRGB(120, 120, 130), 0.8f);
        world.spawnParticle(Particle.DUST, playerLoc.clone().add(0, 1, 0), 10, 0.2, 0.2, 0.2, 0.02, chain);
        world.spawnParticle(Particle.DUST, targetLoc.clone().add(0, 1, 0), 10, 0.2, 0.2, 0.2, 0.02, chain);

        // Chain connecting particles
        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks > 20) {
                    cancel();
                    return;
                }

                double ratio = ticks / 20.0;
                double x = playerLoc.getX() + (targetLoc.getX() - playerLoc.getX()) * ratio;
                double y = playerLoc.getY() + 1 + (targetLoc.getY() - playerLoc.getY()) * ratio;
                double z = playerLoc.getZ() + (targetLoc.getZ() - playerLoc.getZ()) * ratio;

                world.spawnParticle(Particle.DUST, new Location(world, x, y, z), 2, 0.1, 0.1, 0.1, 0.01, chain);

                ticks++;
            }
        }.runTaskTimer(BuckshotRoulette.getInstance(), 0L, 1L);

        world.playSound(playerLoc, Sound.BLOCK_CHAIN_PLACE, 1.0f, 1.0f);
        world.playSound(targetLoc, Sound.BLOCK_CHAIN_PLACE, 1.0f, 1.0f);
    }

    public void playExpiredMedicineEffect(Player player, boolean success) {
        Location loc = player.getLocation();
        World world = loc.getWorld();

        if (success) {
            // Green healing particles
            Particle.DustOptions heal = new Particle.DustOptions(Color.fromRGB(100, 255, 100), 1.0f);
            world.spawnParticle(Particle.DUST, loc.clone().add(0, 1, 0), 40, 0.5, 0.5, 0.5, 0.05, heal);
            world.spawnParticle(Particle.HAPPY_VILLAGER, loc.clone().add(0, 1, 0), 20, 0.3, 0.3, 0.3, 0.05);
            world.playSound(loc, Sound.ENTITY_PLAYER_LEVELUP, 0.8f, 1.5f);
        } else {
            // Red danger particles
            Particle.DustOptions danger = new Particle.DustOptions(Color.fromRGB(200, 30, 30), 1.0f);
            world.spawnParticle(Particle.DUST, loc.clone().add(0, 1, 0), 30, 0.4, 0.4, 0.4, 0.05, danger);
            world.spawnParticle(Particle.ITEM_SNOWBALL, loc.clone().add(0, 1, 0), 20, 0.3, 0.3, 0.3, 0.03);
            world.playSound(loc, Sound.ENTITY_WITCH_HURT, 1.0f, 1.0f);
        }
    }

    public void playBurnerPhoneEffect(Player player) {
        Location loc = player.getLocation();
        World world = loc.getWorld();

        // Phone ring effect
        Particle.DustOptions electric = new Particle.DustOptions(Color.fromRGB(100, 200, 255), 0.8f);
        world.spawnParticle(Particle.DUST, loc.clone().add(0, 1.5, 0), 25, 0.4, 0.4, 0.4, 0.03, electric);
        world.spawnParticle(Particle.END_ROD, loc.clone().add(0, 1.5, 0), 15, 0.3, 0.3, 0.3, 0.02);

        world.playSound(loc, Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.5f);
        world.playSound(loc, Sound.ENTITY_VEX_CHARGE, 0.5f, 1.0f);
    }

    public void playDramaticTensionEffect(Player player, int liveBullets, int totalBullets) {
        if (player == null || !player.isOnline()) return;
        if (totalBullets <= 0) return;
        Location loc = player.getLocation();
        World world = loc.getWorld();

        // Calculate danger level
        double dangerRatio = (double) liveBullets / totalBullets;

        if (dangerRatio >= 0.7) {
            // High danger - red pulsing
            Particle.DustOptions danger = new Particle.DustOptions(Color.fromRGB(200, 30, 30), 0.8f);
            world.spawnParticle(Particle.DUST, loc.clone().add(0, 2, 0), 10, 0.3, 0.3, 0.3, 0.02, danger);
        } else if (dangerRatio >= 0.4) {
            // Medium danger - yellow warning
            Particle.DustOptions warning = new Particle.DustOptions(Color.fromRGB(255, 200, 50), 0.6f);
            world.spawnParticle(Particle.DUST, loc.clone().add(0, 2, 0), 5, 0.2, 0.2, 0.2, 0.01, warning);
        }
    }

    public void playDamageNumber(Player player, int damage) {
        Location loc = player.getLocation();
        World world = loc.getWorld();

        // Floating damage number effect
        String damageText = "§c-" + damage;
        world.spawnParticle(Particle.TOTEM_OF_UNDYING, loc.clone().add(0, 2, 0), 1, 0, 0, 0, 0);
    }

    public void playAmbientAtmosphere(Location loc, int playersAlive, int totalPlayers) {
        if (loc == null || loc.getWorld() == null) return;
        World world = loc.getWorld();

        // Dust particles
        world.spawnParticle(Particle.DUST,
            new Location(world,
                loc.getX() + (Math.random() * 20 - 10),
                loc.getY() + 1 + Math.random() * 5,
                loc.getZ() + (Math.random() * 20 - 10)),
            1, 0, 0, 0, 0,
            new org.bukkit.Particle.DustOptions(Color.fromRGB(100, 90, 80), 0.3f));

        // Smoke based on remaining players
        if (playersAlive <= 3) {
            world.spawnParticle(Particle.SMOKE, loc.clone().add(0, 2, 0), 3, 0.3, 0.3, 0.3, 0.01);
        }
    }

    public void cleanupEffects(UUID playerId) {
        List<BukkitRunnable> effects = activeEffects.remove(playerId);
        if (effects != null) {
            for (BukkitRunnable effect : effects) {
                if (!effect.isCancelled()) {
                    effect.cancel();
                }
            }
        }
    }

    public void cleanupAllEffects() {
        for (List<BukkitRunnable> effects : activeEffects.values()) {
            for (BukkitRunnable effect : effects) {
                if (!effect.isCancelled()) {
                    effect.cancel();
                }
            }
        }
        activeEffects.clear();
    }

    public void playDamageBlindness(Player player) {
        if (player == null || !player.isOnline()) return;
        player.addPotionEffect(new org.bukkit.potion.PotionEffect(org.bukkit.potion.PotionEffectType.BLINDNESS, 60, 1, false, false, false));
        player.addPotionEffect(new org.bukkit.potion.PotionEffect(org.bukkit.potion.PotionEffectType.DARKNESS, 60, 1, false, false, false));
        
        // Recover sound
        new BukkitRunnable() {
            @Override
            public void run() {
                if (player.isOnline()) {
                    player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_BREATH, 1.0f, 1.0f);
                }
            }
        }.runTaskLater(BuckshotRoulette.getInstance(), 60L);
    }

    public void forceLook(Player player, Location target) {
        if (player == null || !player.isOnline() || target == null) return;
        Location loc = player.getLocation();
        // Calculate direction but keep pitch relatively level if we just want to look at them
        Vector dir = target.clone().add(0, 1, 0).toVector().subtract(loc.toVector()).normalize();
        loc.setDirection(dir);
        player.teleport(loc);
    }

    public void smoothLook(Player player, Location target) {
        if (player == null || !player.isOnline() || target == null) return;
        Location startLoc = player.getLocation();
        // Target direction (look slightly down at torso/head)
        Vector dir = target.clone().add(0, 1.0, 0).toVector().subtract(startLoc.toVector()).normalize();
        Location targetLoc = startLoc.clone();
        targetLoc.setDirection(dir);
        
        float startYaw = startLoc.getYaw();
        float startPitch = startLoc.getPitch();
        float targetYaw = targetLoc.getYaw();
        float targetPitch = targetLoc.getPitch();
        
        // Normalize yaw difference to be within -180 and 180
        float yawDiff = targetYaw - startYaw;
        while (yawDiff > 180) yawDiff -= 360;
        while (yawDiff < -180) yawDiff += 360;
        
        final float finalYawDiff = yawDiff;
        final float pitchDiff = targetPitch - startPitch;
        
        int steps = 10;
        new BukkitRunnable() {
            int currentStep = 1;
            @Override
            public void run() {
                if (!player.isOnline() || currentStep > steps) {
                    cancel();
                    return;
                }
                float ratio = (float) currentStep / steps;
                // Ease-out
                float easedRatio = (float) Math.sin(ratio * Math.PI / 2);
                Location loc = player.getLocation();
                loc.setYaw(startYaw + (finalYawDiff * easedRatio));
                loc.setPitch(startPitch + (pitchDiff * easedRatio));
                player.teleport(loc);
                currentStep++;
            }
        }.runTaskTimer(BuckshotRoulette.getInstance(), 0L, 1L);
    }

    public void playShootSelfAnimation(Player player) {
        if (player == null || !player.isOnline()) return;
        Location loc = player.getLocation();
        loc.setPitch(90); // Look straight down
        player.teleport(loc);
    }

    public void playItemDistributionAnimation(Location centerLoc) {
        if (centerLoc == null) return;
        World world = centerLoc.getWorld();
        
        // Spawn chest particles
        world.spawnParticle(Particle.BLOCK, centerLoc, 50, 0.5, 0.5, 0.5, 0.1, Material.CHEST.createBlockData());
        world.playSound(centerLoc, Sound.BLOCK_CHEST_OPEN, 1.0f, 1.0f);
        
        // Item popping particles
        new BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (ticks > 20) {
                    world.playSound(centerLoc, Sound.BLOCK_CHEST_CLOSE, 1.0f, 1.0f);
                    cancel();
                    return;
                }
                world.spawnParticle(Particle.CLOUD, centerLoc.clone().add(0, 0.5, 0), 3, 0.2, 0.5, 0.2, 0.05);
                ticks += 2;
            }
        }.runTaskTimer(BuckshotRoulette.getInstance(), 0L, 2L);
    }

    public void playBulletTrail(Location from, Location to, boolean isLive) {
        if (from == null || to == null || from.getWorld() == null) return;
        World world = from.getWorld();
        Vector direction = to.toVector().subtract(from.toVector());
        double distance = direction.length();
        direction.normalize();
        
        Particle.DustOptions color = isLive ? 
            new Particle.DustOptions(Color.fromRGB(255, 100, 50), 0.8f) : 
            new Particle.DustOptions(Color.fromRGB(150, 150, 150), 0.5f);
            
        for (double d = 0; d < distance; d += 0.5) {
            Location point = from.clone().add(direction.clone().multiply(d));
            if (isLive) {
                world.spawnParticle(Particle.DUST, point, 2, 0.05, 0.05, 0.05, 0, color);
                if (Math.random() < 0.2) {
                    world.spawnParticle(Particle.FLAME, point, 1, 0.02, 0.02, 0.02, 0.01);
                }
            } else {
                world.spawnParticle(Particle.DUST, point, 1, 0.05, 0.05, 0.05, 0, color);
            }
        }
    }
}
