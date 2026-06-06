package com.buckshot.utils;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class ArenaManager {

    private static final String ARENA_WORLD_NAME = "buckshot_arena";
    private final Map<UUID, Location> gameArenas;

    public ArenaManager() {
        this.gameArenas = new HashMap<>();
    }

    public Location createArena(UUID gameId) {
        WorldCreator creator = new WorldCreator(ARENA_WORLD_NAME);
        creator.type(WorldType.FLAT);
        creator.generateStructures(false);

        World world = Bukkit.getWorld(ARENA_WORLD_NAME);
        if (world == null) {
            world = creator.createWorld();
        }

        if (world == null) {
            return null;
        }

        int baseX = new Random().nextInt(1000) - 500;
        int baseY = 150;
        int baseZ = new Random().nextInt(1000) - 500;

        Location arenaCenter = new Location(world, baseX, baseY, baseZ);
        createArenaStructure(world, baseX, baseY, baseZ);

        gameArenas.put(gameId, arenaCenter);
        return arenaCenter;
    }

    private void createArenaStructure(World world, int baseX, int baseY, int baseZ) {
        int radius = 15;
        BlockData wood = Material.OAK_PLANKS.createBlockData();

        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                double dist = Math.sqrt(x * x + z * z);
                if (dist <= radius) {
                    Block block = world.getBlockAt(baseX + x, baseY, baseZ + z);
                    block.setBlockData(wood);
                }
            }
        }

        for (int i = 0; i < 10; i++) {
            double angle = Math.toRadians(i * 36);
            int seatX = baseX + (int) (Math.cos(angle) * (radius - 2));
            int seatZ = baseZ + (int) (Math.sin(angle) * (radius - 2));

            Block platform = world.getBlockAt(seatX, baseY + 1, seatZ);
            platform.setType(Material.LIGHT_WEIGHTED_PRESSURE_PLATE);
        }

        Block center = world.getBlockAt(baseX, baseY, baseZ);
        center.setType(Material.BEACON);

        world.playSound(new Location(world, baseX, baseY + 1, baseZ), Sound.BLOCK_BEACON_ACTIVATE, 1.0f, 1.0f);
    }

    public void teleportToSeat(Player player, int seatIndex, Location arenaCenter) {
        double angle = Math.toRadians(seatIndex * 36);
        int radius = 12;

        double x = arenaCenter.getX() + Math.cos(angle) * radius;
        double z = arenaCenter.getZ() + Math.sin(angle) * radius;

        Location seatLocation = new Location(arenaCenter.getWorld(), x, arenaCenter.getY() + 2, z);
        seatLocation.setYaw((float) Math.toDegrees(angle) + 180);

        player.teleport(seatLocation);
    }

    public void removeArena(UUID gameId) {
        Location arena = gameArenas.remove(gameId);
        if (arena != null) {
            new BukkitRunnable() {
                @Override
                public void run() {
                    World world = arena.getWorld();
                    if (world != null) {
                        int baseX = arena.getBlockX();
                        int baseY = arena.getBlockY();
                        int baseZ = arena.getBlockZ();

                        for (int x = -20; x <= 20; x++) {
                            for (int z = -20; z <= 20; z++) {
                                for (int y = 0; y < 15; y++) {
                                    Block block = world.getBlockAt(baseX + x, baseY + y, baseZ + z);
                                    block.setType(Material.AIR);
                                }
                            }
                        }
                    }
                }
            }.runTaskLater(Bukkit.getPluginManager().getPlugin("BuckshotRoulette"), 600L);
        }
    }

    public Location getArenaLocation(UUID gameId) {
        return gameArenas.get(gameId);
    }

    public void createVictoryEffects(Player winner) {
        if (winner == null) return;
        Location loc = winner.getLocation();
        loc.getWorld().playSound(loc, Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
        loc.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, loc.add(0, 2, 0), 50, 1, 2, 1, 0.1);
    }

    public boolean hasArena(UUID gameId) {
        return gameArenas.containsKey(gameId);
    }
}