package com.buckshot.utils;

import com.buckshot.BuckshotRoulette;
import com.buckshot.game.BuckshotPlayer;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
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

        // Step 1: Uncap syringe
        player.swingMainHand();
        world.playSound(loc, Sound.BLOCK_WOODEN_BUTTON_CLICK_ON, 1.0f, 1.5f);
        world.playSound(loc, Sound.ITEM_ARMOR_EQUIP_CHAIN, 0.5f, 2.0f);

        new BukkitRunnable() {
            @Override
            public void run() {
                if (!player.isOnline()) return;

                // Step 2: Inject
                player.swingMainHand();
                world.playSound(loc, Sound.ENTITY_BEE_STING, 1.0f, 0.8f);
                world.playSound(loc, Sound.ENTITY_PLAYER_HURT_SWEET_BERRY_BUSH, 0.8f, 1.2f);
                
                new BukkitRunnable() {
                    @Override
                    public void run() {
                        if (!player.isOnline()) return;

                        // Step 3: Energy burst
                        Particle.DustOptions energy = new Particle.DustOptions(Color.fromRGB(255, 50, 50), 0.8f);
                        world.spawnParticle(Particle.DUST, loc.clone().add(0, 1, 0), 30, 0.5, 0.5, 0.5, 0.05, energy);
                        world.spawnParticle(Particle.EXPLOSION, loc.clone().add(0, 1.5, 0), 3, 0.0, 0.0, 0.0, 0.0);

                        world.playSound(loc, Sound.ENTITY_ILLUSIONER_CAST_SPELL, 0.8f, 1.5f);
                        world.playSound(loc, Sound.ENTITY_BLAZE_HURT, 0.5f, 1.2f);
                        
                        // Heartbeat/breathing
                        world.playSound(loc, Sound.ENTITY_PLAYER_BREATH, 1.0f, 0.5f);
                        world.playSound(loc, Sound.BLOCK_NOTE_BLOCK_BASS, 1.0f, 0.5f);
                    }
                }.runTaskLater(BuckshotRoulette.getInstance(), 10L);
            }
        }.runTaskLater(BuckshotRoulette.getInstance(), 15L);
    }

    public void playInverterEffect(Player player) {
        org.bukkit.Location loc = player.getLocation();
        org.bukkit.util.Vector direction = loc.getDirection();
        org.bukkit.World world = loc.getWorld();
        org.bukkit.Location spawnLoc = loc.clone().add(direction.clone().multiply(0.5)).add(0, 1.5, 0);
        org.bukkit.entity.ItemDisplay inv = world.spawn(spawnLoc, org.bukkit.entity.ItemDisplay.class);
        inv.setItemStack(com.buckshot.utils.ItemBuilder.inverter());
        inv.setItemDisplayTransform(org.bukkit.entity.ItemDisplay.ItemDisplayTransform.HEAD);
        
        world.playSound(loc, org.bukkit.Sound.BLOCK_BEACON_POWER_SELECT, 1.0f, 1.5f);
        
        new org.bukkit.scheduler.BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (ticks > 30) {
                    inv.remove();
                    cancel();
                    world.playSound(loc, org.bukkit.Sound.ITEM_TRIDENT_THUNDER, 1.0f, 1.2f);
                    world.spawnParticle(org.bukkit.Particle.FLASH, spawnLoc, 1, 0, 0, 0, 0);
                    return;
                }
                
                org.bukkit.util.Transformation t = inv.getTransformation();
                float offset = (float) Math.sin(ticks * Math.PI / 10) * 0.2f;
                float tilt = (float) Math.toRadians(ticks * 10);
                t.getTranslation().set(0, offset, 0);
                t.getRightRotation().set(new org.joml.AxisAngle4f(tilt, new org.joml.Vector3f(0, 1, 0)));
                inv.setInterpolationDuration(1);
                inv.setTransformation(t);
                
                if (ticks % 5 == 0) world.spawnParticle(org.bukkit.Particle.ENCHANT, spawnLoc.clone().add(0, 0.3, 0), 5, 0.2, 0.2, 0.2, 0.05);
                ticks++;
            }
        }.runTaskTimer(com.buckshot.BuckshotRoulette.getInstance(), 0L, 1L);
    }

    public void playHandsawEffect(Player player) {
        org.bukkit.Location loc = player.getLocation();
        org.bukkit.util.Vector direction = loc.getDirection();
        org.bukkit.World world = loc.getWorld();
        org.bukkit.Location spawnLoc = loc.clone().add(direction.clone().multiply(0.8)).add(0, 1.2, 0);
        org.bukkit.entity.ItemDisplay saw = world.spawn(spawnLoc, org.bukkit.entity.ItemDisplay.class);
        saw.setItemStack(com.buckshot.utils.ItemBuilder.handsaw());
        saw.setItemDisplayTransform(org.bukkit.entity.ItemDisplay.ItemDisplayTransform.HEAD);
        
        world.playSound(loc, org.bukkit.Sound.BLOCK_GRINDSTONE_USE, 1.0f, 1.2f);
        
        new org.bukkit.scheduler.BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (ticks > 30) {
                    saw.remove();
                    cancel();
                    world.playSound(loc, org.bukkit.Sound.ITEM_SHIELD_BREAK, 1.0f, 0.8f);
                    org.bukkit.Particle.DustOptions metal = new org.bukkit.Particle.DustOptions(org.bukkit.Color.fromRGB(150, 150, 160), 0.6f);
                    world.spawnParticle(org.bukkit.Particle.DUST, spawnLoc, 30, 0.3, 0.3, 0.3, 0.05, metal);
                    return;
                }
                
                org.bukkit.util.Transformation t = saw.getTransformation();
                float offset = (float) Math.sin(ticks * Math.PI / 2) * 0.3f;
                t.getTranslation().set(0, 0, offset);
                saw.setInterpolationDuration(1);
                saw.setTransformation(t);
                
                if (ticks % 5 == 0) world.playSound(loc, org.bukkit.Sound.ENTITY_MINECART_RIDING, 0.5f, 1.5f);
                world.spawnParticle(org.bukkit.Particle.ITEM_SNOWBALL, spawnLoc, 3, 0.2, 0.2, 0.2, 0.02);
                ticks++;
            }
        }.runTaskTimer(com.buckshot.BuckshotRoulette.getInstance(), 0L, 1L);
    }

    public void playMagnifyingGlassEffect(Player player, boolean isLive) {
        org.bukkit.Location loc = player.getLocation();
        org.bukkit.util.Vector direction = loc.getDirection();
        org.bukkit.World world = loc.getWorld();
        org.bukkit.Location spawnLoc = loc.clone().add(direction.clone().multiply(0.5)).add(0, 1.5, 0);
        org.bukkit.entity.ItemDisplay mag = world.spawn(spawnLoc, org.bukkit.entity.ItemDisplay.class);
        mag.setItemStack(com.buckshot.utils.ItemBuilder.magnifyingGlass());
        mag.setItemDisplayTransform(org.bukkit.entity.ItemDisplay.ItemDisplayTransform.HEAD);
        
        world.playSound(loc, org.bukkit.Sound.ITEM_SPYGLASS_USE, 1.0f, 1.0f);
        
        new org.bukkit.scheduler.BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (ticks > 30) {
                    mag.remove();
                    cancel();
                    
                    world.playSound(loc, org.bukkit.Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1.0f, 1.5f);
                    if (isLive) {
                        org.bukkit.Particle.DustOptions danger = new org.bukkit.Particle.DustOptions(org.bukkit.Color.fromRGB(200, 30, 30), 1.0f);
                        world.spawnParticle(org.bukkit.Particle.DUST, spawnLoc, 30, 0.4, 0.4, 0.4, 0.05, danger);
                        world.spawnParticle(org.bukkit.Particle.EXPLOSION, spawnLoc, 2, 0.0, 0.0, 0.0, 0.0);
                        world.playSound(loc, org.bukkit.Sound.BLOCK_RESPAWN_ANCHOR_CHARGE, 1.0f, 1.5f);
                    } else {
                        org.bukkit.Particle.DustOptions safe = new org.bukkit.Particle.DustOptions(org.bukkit.Color.fromRGB(50, 200, 50), 1.0f);
                        world.spawnParticle(org.bukkit.Particle.DUST, spawnLoc, 30, 0.4, 0.4, 0.4, 0.05, safe);
                        world.playSound(loc, org.bukkit.Sound.BLOCK_BEACON_ACTIVATE, 0.8f, 1.5f);
                    }
                    return;
                }
                
                org.bukkit.util.Transformation t = mag.getTransformation();
                float offset = (float) Math.sin(ticks * Math.PI / 15) * 0.5f;
                t.getTranslation().set(offset, 0, 0);
                mag.setInterpolationDuration(1);
                mag.setTransformation(t);
                ticks++;
            }
        }.runTaskTimer(com.buckshot.BuckshotRoulette.getInstance(), 0L, 1L);
    }

    public void playBeerEffect(Player player, boolean isLive) {
        org.bukkit.Location loc = player.getLocation();
        org.bukkit.util.Vector direction = loc.getDirection();
        org.bukkit.World world = loc.getWorld();
        org.bukkit.Location spawnLoc = loc.clone().add(direction.clone().multiply(0.5)).add(0, 1.5, 0);
        org.bukkit.entity.ItemDisplay beer = world.spawn(spawnLoc, org.bukkit.entity.ItemDisplay.class);
        beer.setItemStack(com.buckshot.utils.ItemBuilder.beer());
        beer.setItemDisplayTransform(org.bukkit.entity.ItemDisplay.ItemDisplayTransform.HEAD);
        
        world.playSound(loc, org.bukkit.Sound.BLOCK_IRON_TRAPDOOR_OPEN, 1.0f, 2.0f);
        
        new org.bukkit.scheduler.BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (ticks > 40) {
                    beer.remove();
                    cancel();
                    
                    world.playSound(loc, org.bukkit.Sound.ENTITY_PLAYER_BURP, 1.0f, 0.9f);
                    world.playSound(loc, org.bukkit.Sound.ITEM_CROSSBOW_LOADING_START, 0.8f, 1.2f);
                    if (isLive) {
                        org.bukkit.Particle.DustOptions color = new org.bukkit.Particle.DustOptions(org.bukkit.Color.fromRGB(200, 30, 30), 1.0f);
                        world.spawnParticle(org.bukkit.Particle.DUST, spawnLoc, 20, 0.2, 0.2, 0.2, 0.05, color);
                    } else {
                        org.bukkit.Particle.DustOptions color = new org.bukkit.Particle.DustOptions(org.bukkit.Color.fromRGB(150, 150, 150), 1.0f);
                        world.spawnParticle(org.bukkit.Particle.DUST, spawnLoc, 20, 0.2, 0.2, 0.2, 0.05, color);
                    }
                    return;
                }
                
                org.bukkit.util.Transformation t = beer.getTransformation();
                float offset = (float) Math.sin(ticks * Math.PI / 10) * 0.2f;
                float tilt = (float) Math.toRadians(ticks * 2);
                t.getTranslation().set(0, offset, 0);
                t.getRightRotation().set(new org.joml.AxisAngle4f(tilt, new org.joml.Vector3f(0, 0, 1)));
                beer.setInterpolationDuration(1);
                beer.setTransformation(t);
                ticks++;
            }
        }.runTaskTimer(com.buckshot.BuckshotRoulette.getInstance(), 0L, 1L);
    }


    public void playCigaretteEffect(Player player) {
        org.bukkit.Location loc = player.getLocation();
        org.bukkit.util.Vector direction = loc.getDirection();
        org.bukkit.World world = loc.getWorld();
        org.bukkit.Location spawnLoc = loc.clone().add(direction.clone().multiply(0.5)).add(0, 1.5, 0);
        org.bukkit.entity.ItemDisplay cig = world.spawn(spawnLoc, org.bukkit.entity.ItemDisplay.class);
        cig.setItemStack(com.buckshot.utils.ItemBuilder.cigarette());
        cig.setItemDisplayTransform(org.bukkit.entity.ItemDisplay.ItemDisplayTransform.HEAD);
        
        world.playSound(loc, org.bukkit.Sound.BLOCK_CAMPFIRE_CRACKLE, 1.0f, 1.5f);
        
        new org.bukkit.scheduler.BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (ticks > 35) {
                    cig.remove();
                    cancel();
                    world.playSound(loc, org.bukkit.Sound.BLOCK_FIRE_EXTINGUISH, 0.5f, 1.5f);
                    world.spawnParticle(org.bukkit.Particle.CAMPFIRE_COSY_SMOKE, spawnLoc, 10, 0.2, 0.2, 0.2, 0.05);
                    return;
                }
                
                org.bukkit.util.Transformation t = cig.getTransformation();
                float offset = (float) Math.sin(ticks * Math.PI / 15) * 0.1f;
                t.getTranslation().set(0, offset, 0);
                cig.setInterpolationDuration(1);
                cig.setTransformation(t);
                
                if (ticks % 5 == 0) world.spawnParticle(org.bukkit.Particle.SMOKE, spawnLoc.clone().add(0, 0.3, 0), 2, 0.05, 0.05, 0.05, 0.01);
                ticks++;
            }
        }.runTaskTimer(com.buckshot.BuckshotRoulette.getInstance(), 0L, 1L);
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
        org.bukkit.Location loc = player.getLocation();
        org.bukkit.util.Vector direction = loc.getDirection();
        org.bukkit.World world = loc.getWorld();
        org.bukkit.Location spawnLoc = loc.clone().add(direction.clone().multiply(0.5)).add(0, 1.5, 0);
        org.bukkit.entity.ItemDisplay med = world.spawn(spawnLoc, org.bukkit.entity.ItemDisplay.class);
        med.setItemStack(com.buckshot.utils.ItemBuilder.expiredMedicine());
        med.setItemDisplayTransform(org.bukkit.entity.ItemDisplay.ItemDisplayTransform.HEAD);
        
        world.playSound(loc, org.bukkit.Sound.ENTITY_WITCH_DRINK, 1.0f, 1.5f);
        
        new org.bukkit.scheduler.BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (ticks > 35) {
                    med.remove();
                    cancel();
                    if (success) {
                        world.playSound(loc, org.bukkit.Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.5f);
                        world.spawnParticle(org.bukkit.Particle.HEART, spawnLoc, 5, 0.3, 0.3, 0.3, 0);
                    } else {
                        world.playSound(loc, org.bukkit.Sound.ENTITY_PLAYER_HURT, 1.0f, 1.0f);
                        org.bukkit.Particle.DustOptions color = new org.bukkit.Particle.DustOptions(org.bukkit.Color.fromRGB(150, 20, 20), 1.0f);
                        world.spawnParticle(org.bukkit.Particle.DUST, spawnLoc, 20, 0.2, 0.2, 0.2, 0.05, color);
                    }
                    return;
                }
                
                org.bukkit.util.Transformation t = med.getTransformation();
                float offset = (float) Math.sin(ticks * Math.PI / 15) * 0.1f;
                t.getTranslation().set(0, offset, 0);
                med.setInterpolationDuration(1);
                med.setTransformation(t);
                ticks++;
            }
        }.runTaskTimer(com.buckshot.BuckshotRoulette.getInstance(), 0L, 1L);
    }

    public void playBurnerPhoneEffect(Player player) {
        org.bukkit.Location loc = player.getLocation();
        org.bukkit.util.Vector direction = loc.getDirection();
        org.bukkit.World world = loc.getWorld();
        org.bukkit.Location spawnLoc = loc.clone().add(direction.clone().multiply(0.5)).add(0, 1.5, 0);
        org.bukkit.entity.ItemDisplay phn = world.spawn(spawnLoc, org.bukkit.entity.ItemDisplay.class);
        phn.setItemStack(com.buckshot.utils.ItemBuilder.burnerPhone());
        phn.setItemDisplayTransform(org.bukkit.entity.ItemDisplay.ItemDisplayTransform.HEAD);
        
        world.playSound(loc, org.bukkit.Sound.BLOCK_NOTE_BLOCK_CHIME, 1.0f, 2.0f);
        
        new org.bukkit.scheduler.BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (ticks > 30) {
                    phn.remove();
                    cancel();
                    world.playSound(loc, org.bukkit.Sound.BLOCK_NOTE_BLOCK_BASEDRUM, 0.5f, 1.0f);
                    return;
                }
                
                org.bukkit.util.Transformation t = phn.getTransformation();
                float offset = (float) Math.sin(ticks * Math.PI / 10) * 0.1f;
                t.getTranslation().set(0, offset, 0);
                phn.setInterpolationDuration(1);
                phn.setTransformation(t);
                ticks++;
            }
        }.runTaskTimer(com.buckshot.BuckshotRoulette.getInstance(), 0L, 1L);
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

    public org.bukkit.entity.ArmorStand spawnDistributionChest(Location centerLoc) {
        if (centerLoc == null) return null;
        World world = centerLoc.getWorld();
        if (world == null) return null;

        // Spawn chest armor stand
        org.bukkit.entity.ArmorStand stand = world.spawn(centerLoc.clone().add(0, -1.0, 0), org.bukkit.entity.ArmorStand.class);
        stand.setVisible(false);
        stand.setGravity(false);
        stand.setMarker(true);
        if (stand.getEquipment() != null) {
            stand.getEquipment().setHelmet(new org.bukkit.inventory.ItemStack(Material.CHEST));
        }

        world.playSound(centerLoc, Sound.BLOCK_CHEST_OPEN, 0.5f, 0.8f);
        world.spawnParticle(Particle.CAMPFIRE_COSY_SMOKE, centerLoc, 10, 0.1, 0.1, 0.1, 0.02);
        
        return stand;
    }

    public void closeDistributionChest(org.bukkit.entity.ArmorStand stand, Location centerLoc) {
        if (centerLoc == null) return;
        World world = centerLoc.getWorld();
        if (world == null) return;

        world.playSound(centerLoc, Sound.BLOCK_CHEST_CLOSE, 0.5f, 0.8f);
        world.spawnParticle(Particle.BLOCK, centerLoc, 25, 0.3, 0.3, 0.3, 0.05, Material.CHEST.createBlockData());
        
        if (stand != null && stand.isValid()) {
            stand.remove();
        }
    }

    public void playItemFlyAnimation(Location centerLoc, Location targetLoc, ItemStack itemStack, Runnable onArrive) {
        if (centerLoc == null || targetLoc == null || itemStack == null) {
            if (onArrive != null) onArrive.run();
            return;
        }

        World world = centerLoc.getWorld();
        if (world == null) {
            if (onArrive != null) onArrive.run();
            return;
        }

        // Spawn a visual item drop slightly above the chest
        org.bukkit.entity.Item dropped = world.dropItem(centerLoc.clone().add(0, 0.6, 0), itemStack.clone());
        dropped.setPickupDelay(32767); // Cannot be picked up
        dropped.setGravity(false);
        dropped.setInvulnerable(true);

        Location start = centerLoc.clone().add(0, 0.6, 0);
        Location target = targetLoc.clone().add(0, 1.0, 0); // target eye/chest level

        new BukkitRunnable() {
            int ticks = 0;
            final int duration = 12; // 12 ticks fly time (0.6s)

            @Override
            public void run() {
                if (!dropped.isValid()) {
                    cancel();
                    if (onArrive != null) onArrive.run();
                    return;
                }

                if (ticks >= duration) {
                    cancel();
                    dropped.remove();
                    
                    if (onArrive != null) onArrive.run();
                    
                    // Burst particles at destination
                    world.spawnParticle(Particle.CRIT, target, 8, 0.1, 0.1, 0.1, 0.02);
                    return;
                }

                // Interpolate
                double progress = (double) ticks / duration;
                
                // Ease-out progress for deceleration effect
                double easedProgress = 1.0 - Math.pow(1.0 - progress, 2);

                double x = start.getX() + (target.getX() - start.getX()) * easedProgress;
                double y = start.getY() + (target.getY() - start.getY()) * easedProgress;
                double z = start.getZ() + (target.getZ() - start.getZ()) * easedProgress;

                Location current = new Location(world, x, y, z);
                dropped.teleport(current);
                
                // Set velocity to make it render smoother client-side
                org.bukkit.util.Vector vel = target.toVector().subtract(current.toVector()).normalize().multiply(0.15);
                dropped.setVelocity(vel);

                // Sparkle trail
                world.spawnParticle(Particle.END_ROD, current, 1, 0, 0, 0, 0);

                ticks++;
            }
        }.runTaskTimer(BuckshotRoulette.getInstance(), 0L, 1L);
    }

    public void playRecoil(Player player) {
        if (player == null || !player.isOnline()) return;
        Location startLoc = player.getLocation();
        float originalPitch = startLoc.getPitch();
        
        // Kick up pitch sharply
        Location recoiledLoc = startLoc.clone();
        recoiledLoc.setPitch(originalPitch - 15f);
        player.teleport(recoiledLoc);
        
        // Recover slowly
        new BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (!player.isOnline() || ticks >= 10) {
                    cancel();
                    return;
                }
                Location currentLoc = player.getLocation();
                currentLoc.setPitch(currentLoc.getPitch() + 1.5f);
                player.teleport(currentLoc);
                ticks++;
            }
        }.runTaskTimer(BuckshotRoulette.getInstance(), 1L, 1L);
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

    public void playShootSelfAnimation(Player player, boolean isLive, Runnable onShoot) {
        if (player == null || !player.isOnline()) {
            onShoot.run();
            return;
        }

        Location startLoc = player.getLocation();
        float startPitch = startLoc.getPitch();
        float startYaw = startLoc.getYaw();

        // Stop any currently playing heartbeat to prevent overlap
        com.buckshot.game.BuckshotGame game = com.buckshot.BuckshotRoulette.getInstance().getGameManager().getPlayerGame(player);
        if (game != null && game.getAudioManager() != null) {
            game.getAudioManager().stopHeartbeat(player);
        } else {
            player.stopSound("buckshot:heartbeat");
        }

        // Phase 1: Tilt camera down towards chest (pitch goes to 75) over 12 ticks (0.6s) with tension shaking
        new BukkitRunnable() {
            int ticks = 0;
            final int duration = 12;

            @Override
            public void run() {
                if (!player.isOnline()) {
                    cancel();
                    onShoot.run();
                    return;
                }

                if (ticks >= duration) {
                    cancel();

                    // Execute the shoot logic
                    onShoot.run();

                    Location headLoc = player.getEyeLocation();
                    World world = headLoc.getWorld();

                    // Phase 2: Kick camera pitch depending on the bullet type
                    if (isLive) {
                        // Tinnitus ringing sound (custom tinnitus sound)
                        player.playSound(player.getLocation(), "buckshot:tinnitus", 0.4f, 2.0f);
                        
                        // Recoil physical velocity kickback (knock player backwards)
                        org.bukkit.util.Vector backVec = player.getLocation().getDirection().multiply(-0.9).setY(0.25);
                        player.setVelocity(backVec);

                        // Kick camera straight up violently (-85) and slightly off-angle (yaw + 12)
                        Location kickLoc = player.getLocation();
                        float kickYaw = startYaw + 12f;
                        kickLoc.setPitch(-85f);
                        kickLoc.setYaw(kickYaw);
                        player.teleport(kickLoc);

                        // Spawn massive blood, explosion, and flame particles right in player's view
                        if (world != null) {
                            world.spawnParticle(Particle.FLASH, headLoc, 3, 0.0, 0.0, 0.0, 0.0, Color.WHITE);
                            world.spawnParticle(Particle.EXPLOSION, headLoc, 3);
                            world.spawnParticle(Particle.DAMAGE_INDICATOR, headLoc, 10, 0.2, 0.2, 0.2, 0.1);
                            for (int i = 0; i < 40; i++) {
                                world.spawnParticle(Particle.BLOCK, headLoc, 1, 0.3, 0.3, 0.3, 0.15, Material.REDSTONE_BLOCK.createBlockData());
                            }
                        }

                        // Recover camera pitch slowly back to startPitch over 25 ticks
                        new BukkitRunnable() {
                            int recoverTicks = 0;
                            final int recDuration = 25;

                            @Override
                            public void run() {
                                if (!player.isOnline() || recoverTicks >= recDuration) {
                                    cancel();
                                    return;
                                }

                                float progress = (float) recoverTicks / (float) recDuration;
                                // Ease out calculation
                                float t = 1.0f - (1.0f - progress) * (1.0f - progress);
                                
                                float currentPitch = -85f + (startPitch - (-85f)) * t;
                                float currentYaw = kickYaw + (startYaw - kickYaw) * t;

                                Location currentLoc = player.getLocation();
                                currentLoc.setPitch(currentPitch);
                                currentLoc.setYaw(currentYaw);
                                player.teleport(currentLoc);

                                recoverTicks++;
                            }
                        }.runTaskTimer(BuckshotRoulette.getInstance(), 2L, 1L); // small delay to let kick frame render
                    } else {
                        // Spawn blank smoke puff
                        if (world != null) {
                            world.spawnParticle(Particle.CLOUD, headLoc, 15, 0.1, 0.1, 0.1, 0.05);
                        }

                        // Play deep sigh of relief using custom sigh sound
                        player.playSound(player.getLocation(), "buckshot:sigh", 1.2f, 1.0f);

                        // Rapid flinch jerk and then return to normal over 20 ticks
                        new BukkitRunnable() {
                            int recoverTicks = 0;
                            final int recDuration = 20;

                            @Override
                            public void run() {
                                if (!player.isOnline() || recoverTicks >= recDuration) {
                                    cancel();
                                    // Make sure player is back to original rotation at the end
                                    if (player.isOnline()) {
                                        Location currentLoc = player.getLocation();
                                        currentLoc.setPitch(startPitch);
                                        currentLoc.setYaw(startYaw);
                                        player.teleport(currentLoc);
                                    }
                                    return;
                                }

                                float currentPitch;
                                float currentYaw = startYaw;

                                // Custom flinch curve:
                                // Tick 0: jerk up (58f)
                                // Tick 1: jerk down (74f)
                                // Tick 2+: ease back to startPitch
                                if (recoverTicks == 0) {
                                    currentPitch = 58f;
                                    currentYaw = startYaw + (float)(Math.random() * 4.0 - 2.0);
                                } else if (recoverTicks == 1) {
                                    currentPitch = 74f;
                                    currentYaw = startYaw + (float)(Math.random() * 2.0 - 1.0);
                                } else {
                                    float progress = (float) (recoverTicks - 2) / (float) (recDuration - 2);
                                    currentPitch = 74f + (startPitch - 74f) * progress;
                                    
                                    // Gentle left-right wobble that dampens down
                                    float wobble = (float) (Math.sin(recoverTicks * 1.5) * 1.5 * (1.0f - progress));
                                    currentYaw = startYaw + wobble;
                                }

                                Location currentLoc = player.getLocation();
                                currentLoc.setPitch(currentPitch);
                                currentLoc.setYaw(currentYaw);
                                player.teleport(currentLoc);

                                recoverTicks++;
                            }
                        }.runTaskTimer(BuckshotRoulette.getInstance(), 0L, 1L);
                    }
                    return;
                }

                // Interpolate pitch from startPitch to 75 degrees
                float progress = (float) ticks / (float) duration;
                float basePitch = startPitch + (75.0f - startPitch) * progress;
                
                // Add fear trembling shake to the yaw and pitch during aiming
                float shakePitch = (float) (Math.random() * 0.8 - 0.4);
                float shakeYaw = (float) (Math.random() * 0.8 - 0.4);

                Location loc = player.getLocation();
                loc.setPitch(basePitch + shakePitch);
                loc.setYaw(loc.getYaw() + shakeYaw);
                player.teleport(loc);

                ticks++;
            }
        }.runTaskTimer(BuckshotRoulette.getInstance(), 0L, 1L);
    }

    public void playBulletLoadingAnimation(Location centerLoc, List<Boolean> bulletSequence, Runnable onComplete) {
        if (centerLoc == null || bulletSequence == null || bulletSequence.isEmpty()) {
            if (onComplete != null) onComplete.run();
            return;
        }

        World world = centerLoc.getWorld();
        if (world == null) {
            if (onComplete != null) onComplete.run();
            return;
        }

        // We will spawn the floating bullet sequence one by one
        new BukkitRunnable() {
            int index = 0;

            @Override
            public void run() {
                if (index >= bulletSequence.size()) {
                    cancel();
                    
                    // Final pump sound
                    world.playSound(centerLoc, Sound.ITEM_CROSSBOW_LOADING_END, 0.5f, 1.0f);
                    
                    // Trigger completion callback
                    if (onComplete != null) onComplete.run();
                    return;
                }

                boolean isLive = bulletSequence.get(index);
                
                // Spawn a visual indicator above the table center
                Location bulletLoc = centerLoc.clone().add(0, 1.2, 0);
                
                // Drop a temporary floating visual item representing the bullet
                // Live: Red Candle, Blank: Light Blue Candle
                Material mat = isLive ? Material.RED_CANDLE : Material.LIGHT_BLUE_CANDLE;
                org.bukkit.entity.Item bulletEntity = world.dropItem(bulletLoc, new ItemStack(mat));
                bulletEntity.setPickupDelay(32767);
                bulletEntity.setGravity(false);
                bulletEntity.setVelocity(new org.bukkit.util.Vector(0, 0.02, 0)); // float up slowly
                
                // Sound of grabbing the bullet
                world.playSound(centerLoc, Sound.ITEM_ARMOR_EQUIP_GENERIC, 0.4f, 1.2f);
                
                // Spawn particles based on type
                if (isLive) {
                    world.spawnParticle(Particle.DUST, bulletLoc, 10, 0.1, 0.1, 0.1, 0.01, new Particle.DustOptions(Color.fromRGB(255, 50, 50), 0.8f));
                } else {
                    world.spawnParticle(Particle.DUST, bulletLoc, 10, 0.1, 0.1, 0.1, 0.01, new Particle.DustOptions(Color.fromRGB(100, 200, 255), 0.8f));
                }

                // Load the bullet after 8 ticks (0.4s)
                Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
                    if (bulletEntity.isValid()) {
                        Location entityLoc = bulletEntity.getLocation();
                        bulletEntity.remove();
                        
                        // Reload click sound
                        world.playSound(centerLoc, Sound.BLOCK_PISTON_CONTRACT, 0.35f, 1.5f);
                        world.playSound(centerLoc, Sound.BLOCK_DISPENSER_FAIL, 0.25f, 1.2f);
                        
                        // Particle pop
                        if (isLive) {
                            world.spawnParticle(Particle.DUST, entityLoc, 12, 0.15, 0.15, 0.15, 0.02, new Particle.DustOptions(Color.fromRGB(200, 30, 30), 1.0f));
                        } else {
                            world.spawnParticle(Particle.DUST, entityLoc, 12, 0.15, 0.15, 0.15, 0.02, new Particle.DustOptions(Color.fromRGB(50, 150, 200), 1.0f));
                        }
                    }
                }, 8L);

                index++;
            }
        }.runTaskTimer(BuckshotRoulette.getInstance(), 0L, 12L); // 12 ticks (0.6s) between bullets
    }

    public void playItemDistributionAnimation(org.bukkit.Location loc) {
        if (loc == null || loc.getWorld() == null) return;
        loc.getWorld().playSound(loc, org.bukkit.Sound.ENTITY_ITEM_PICKUP, 1.0f, 0.5f);
        loc.getWorld().spawnParticle(org.bukkit.Particle.HAPPY_VILLAGER, loc, 10, 0.5, 0.5, 0.5, 0.1);
    }

}