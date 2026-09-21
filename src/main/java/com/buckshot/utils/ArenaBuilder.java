package com.buckshot.utils;

import com.buckshot.BuckshotRoulette;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.EulerAngle;

import java.util.*;

import static org.bukkit.Particle.DUST;

public class ArenaBuilder {

    private static final String ARENA_WORLD_NAME = "buckshot_arena";
    private final Map<UUID, ArenaData> arenas;

    // Authentic colors matching Buckshot Roulette aesthetic
    private static final Color BLOOD_RED = Color.fromRGB(180, 30, 30);
    private static final Color DARK_BROWN = Color.fromRGB(80, 50, 30);
    private static final Color METAL_GRAY = Color.fromRGB(120, 120, 130);
    private static final Color WARNING_YELLOW = Color.fromRGB(255, 200, 50);

    public ArenaBuilder() {
        this.arenas = new HashMap<>();
    }

    public void buildArena(UUID gameId, List<com.buckshot.game.BuckshotPlayer> players) {
        if (BuckshotRoulette.getInstance() == null || players == null || players.isEmpty()) return;

        // Create world or get existing
        World world = getOrCreateWorld();
        if (world == null) return;

        // Generate random base position
        int baseX = new Random().nextInt(1000) - 500;
        int baseY = 100;
        int baseZ = new Random().nextInt(1000) - 500;

        // Build detailed industrial room around the table
        buildIndustrialRoom(world, baseX, baseY, baseZ);
        
        // Build bathroom and hallway for intro cutscene
        buildBathroomAndHallway(world, baseX, baseY, baseZ);

        // Build authentic Buckshot Roulette table
        buildAuthenticTable(world, baseX, baseY, baseZ);

        // Build dramatic lighting
        buildAtmosphericLighting(world, baseX, baseY, baseZ);

        // Save arena data
        ArenaData data = new ArenaData(gameId, world, baseX, baseY, baseZ, players.size());
        arenas.put(gameId, data);

        // Teleport players to seats and spawn/store seat markers
        teleportPlayersToSeats(data, players, world, baseX, baseY, baseZ);

        // Play dramatic entrance
        playDramaticEntrance(players, world, baseX, baseY, baseZ);
    }

    private World getOrCreateWorld() {
        World world = Bukkit.getWorld(ARENA_WORLD_NAME);
        if (world == null) {
            WorldCreator creator = new WorldCreator(ARENA_WORLD_NAME);
            creator.type(WorldType.FLAT);
            creator.environment(World.Environment.NORMAL);
            world = creator.createWorld();
        }
        if (world != null) {
            world.setGameRule(GameRule.DO_MOB_SPAWNING, false);
            world.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false);
            world.setGameRule(GameRule.DO_WEATHER_CYCLE, false);
            world.setGameRule(GameRule.DO_FIRE_TICK, false);
            world.setGameRule(GameRule.DO_TRADER_SPAWNING, false);
            world.setGameRule(GameRule.DO_PATROL_SPAWNING, false);
            world.setGameRule(GameRule.DO_INSOMNIA, false);
            world.setGameRule(GameRule.ANNOUNCE_ADVANCEMENTS, false);
            world.setTime(18000); // Midnight
        }
        return world;
    }

    private void buildIndustrialRoom(World world, int x, int y, int z) {
        // Build floor, walls, and ceiling for a detailed industrial style
        for (int dx = -7; dx <= 7; dx++) {
            for (int dz = -7; dz <= 7; dz++) {
                // 1. Floor at y - 1
                Block floorBlock = world.getBlockAt(x + dx, y - 1, z + dz);
                if (Math.abs(dx) == 6 || Math.abs(dz) == 6) {
                    // Warning stripe pattern
                    if ((dx + dz) % 2 == 0) {
                        floorBlock.setType(Material.YELLOW_CONCRETE);
                    } else {
                        floorBlock.setType(Material.BLACK_CONCRETE);
                    }
                } else {
                    floorBlock.setType(Material.POLISHED_DEEPSLATE);
                }

                // 2. Ceiling at y + 7
                Block ceilingBlock = world.getBlockAt(x + dx, y + 7, z + dz);
                if (dx % 3 == 0) {
                    ceilingBlock.setType(Material.POLISHED_BASALT); // Rafters
                } else {
                    ceilingBlock.setType(Material.DARK_OAK_PLANKS);
                }

                // 3. Walls at dx = -7, 7 or dz = -7, 7
                if (Math.abs(dx) == 7 || Math.abs(dz) == 7) {
                    // Corner pillars
                    if (Math.abs(dx) == 7 && Math.abs(dz) == 7) {
                        for (int wy = y - 1; wy <= y + 6; wy++) {
                            world.getBlockAt(x + dx, wy, z + dz).setType(Material.STRIPPED_DARK_OAK_LOG);
                        }
                    } else {
                        // Standard wall column
                        for (int wy = y; wy <= y + 6; wy++) {
                            Block wallBlock = world.getBlockAt(x + dx, wy, z + dz);
                            if (wy <= y + 1) {
                                wallBlock.setType(Material.POLISHED_BLACKSTONE);
                            } else if (wy == y + 2 || wy == y + 3) {
                                // Add some window grills / ventilation
                                if ((dx == 0 && Math.abs(dz) == 7) || (dz == 0 && Math.abs(dx) == 7)) {
                                    wallBlock.setType(Material.IRON_BARS);
                                } else {
                                    wallBlock.setType(Material.DEEPSLATE_BRICKS);
                                }
                            } else {
                                wallBlock.setType(Material.DEEPSLATE_BRICKS);
                            }
                        }
                    }
                }
            }
        }

        // Add some atmospheric cobwebs in the top corners
        world.getBlockAt(x - 6, y + 6, z - 6).setType(Material.COBWEB);
        world.getBlockAt(x + 6, y + 6, z - 6).setType(Material.COBWEB);
        world.getBlockAt(x - 6, y + 6, z + 6).setType(Material.COBWEB);
        world.getBlockAt(x + 6, y + 6, z + 6).setType(Material.COBWEB);

        // Add redstone torches for dramatic low-voltage atmosphere
        world.getBlockAt(x - 6, y + 3, z).setType(Material.REDSTONE_TORCH);
        world.getBlockAt(x + 6, y + 3, z).setType(Material.REDSTONE_TORCH);
        world.getBlockAt(x, y + 3, z - 6).setType(Material.REDSTONE_TORCH);
        world.getBlockAt(x, y + 3, z + 6).setType(Material.REDSTONE_TORCH);
    }
    
    private void buildBathroomAndHallway(World world, int x, int y, int z) {
        // Hallway extending from z=7 to z=15
        for (int dz = 7; dz <= 18; dz++) {
            for (int dx = -2; dx <= 2; dx++) {
                // Floor
                world.getBlockAt(x + dx, y - 1, z + dz).setType(Material.POLISHED_ANDESITE);
                // Ceiling
                world.getBlockAt(x + dx, y + 4, z + dz).setType(Material.DARK_OAK_PLANKS);
                
                // Walls
                if (Math.abs(dx) == 2) {
                    for (int wy = y; wy <= y + 3; wy++) {
                        world.getBlockAt(x + dx, wy, z + dz).setType(Material.DEEPSLATE_BRICKS);
                    }
                } else if (dz == 18) {
                    // Back wall of the bathroom
                    for (int wy = y; wy <= y + 3; wy++) {
                        world.getBlockAt(x + dx, wy, z + dz).setType(Material.DEEPSLATE_TILES);
                    }
                } else if (dz == 14 && Math.abs(dx) <= 1) {
                    // Bathroom door frame (open)
                    for (int wy = y; wy <= y + 2; wy++) {
                        world.getBlockAt(x + dx, wy, z + dz).setType(Material.AIR);
                    }
                }
            }
        }
        
        // Bathroom details
        // Mirror / Sink area at z=17
        world.getBlockAt(x, y, z + 17).setType(Material.CAULDRON);
        world.getBlockAt(x, y + 1, z + 17).setType(Material.GLASS_PANE); // Mirror
        
        // Flickering light in bathroom
        world.getBlockAt(x, y + 3, z + 16).setType(Material.REDSTONE_LAMP);
        world.getBlockAt(x, y + 4, z + 16).setType(Material.REDSTONE_BLOCK);
        
        // Break the wall connecting the main room to the hallway
        for (int dx = -1; dx <= 1; dx++) {
            for (int wy = y; wy <= y + 2; wy++) {
                world.getBlockAt(x + dx, wy, z + 7).setType(Material.AIR);
            }
        }
    }

    private void buildAuthenticTable(World world, int x, int y, int z) {
        int radius = 3;

        // Base layer - green wool felt (casino table style)
        BlockData felt = Material.GREEN_WOOL.createBlockData();
        BlockData woodFrame = Material.STRIPPED_DARK_OAK_WOOD.createBlockData();

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                if (dist <= radius) {
                    Block block = world.getBlockAt(x + dx, y, z + dz);
                    if (dist > radius - 1) {
                        block.setBlockData(woodFrame);
                    } else {
                        block.setBlockData(felt);
                    }
                }
            }
        }

        // Table support - heavy industrial pillar in center
        for (int ly = y - 1; ly >= y - 5; ly--) {
            world.getBlockAt(x, ly, z).setType(Material.POLISHED_ANDESITE);
            world.getBlockAt(x - 1, ly, z).setType(Material.POLISHED_ANDESITE);
            world.getBlockAt(x + 1, ly, z).setType(Material.POLISHED_ANDESITE);
            world.getBlockAt(x, ly, z - 1).setType(Material.POLISHED_ANDESITE);
            world.getBlockAt(x, ly, z + 1).setType(Material.POLISHED_ANDESITE);
        }

        // Under-table lights (subtle glow on the floor)
        world.getBlockAt(x - 1, y - 1, z - 1).setType(Material.REDSTONE_LAMP);
        world.getBlockAt(x + 1, y - 1, z - 1).setType(Material.REDSTONE_LAMP);
        world.getBlockAt(x - 1, y - 1, z + 1).setType(Material.REDSTONE_LAMP);
        world.getBlockAt(x + 1, y - 1, z + 1).setType(Material.REDSTONE_LAMP);
        // Put redstone blocks under them to power them
        world.getBlockAt(x - 1, y - 2, z - 1).setType(Material.REDSTONE_BLOCK);
        world.getBlockAt(x + 1, y - 2, z - 1).setType(Material.REDSTONE_BLOCK);
        world.getBlockAt(x - 1, y - 2, z + 1).setType(Material.REDSTONE_BLOCK);
        world.getBlockAt(x + 1, y - 2, z + 1).setType(Material.REDSTONE_BLOCK);
    }

    private void buildDisplayScreen(World world, int x, int y, int z) {
        // Suspend a compact double-sided monitor from the ceiling in the center
        // Outer casing (Black Concrete)
        for (int sx = -2; sx <= 2; sx++) {
            for (int sz = -1; sz <= 1; sz++) {
                // Bottom casing
                world.getBlockAt(x + sx, y + 3, z + sz).setType(Material.BLACK_CONCRETE);
                // Top casing
                world.getBlockAt(x + sx, y + 6, z + sz).setType(Material.BLACK_CONCRETE);
            }
        }
        for (int sy = 4; sy <= 5; sy++) {
            for (int sz = -1; sz <= 1; sz++) {
                // Left casing
                world.getBlockAt(x - 2, y + sy, z + sz).setType(Material.BLACK_CONCRETE);
                // Right casing
                world.getBlockAt(x + 2, y + sy, z + sz).setType(Material.BLACK_CONCRETE);
            }
            // Center core
            world.getBlockAt(x, y + sy, z).setType(Material.BLACK_CONCRETE);
            world.getBlockAt(x - 1, y + sy, z).setType(Material.BLACK_CONCRETE);
            world.getBlockAt(x + 1, y + sy, z).setType(Material.BLACK_CONCRETE);
        }

        // Screens: North face (z-1) and South face (z+1)
        for (int sx = -1; sx <= 1; sx++) {
            for (int sy = 4; sy <= 5; sy++) {
                world.getBlockAt(x + sx, y + sy, z - 1).setType(Material.BLUE_STAINED_GLASS);
                world.getBlockAt(x + sx, y + sy, z + 1).setType(Material.BLUE_STAINED_GLASS);
            }
        }

        // Screen mounts (Iron bars hanging from rafters)
        world.getBlockAt(x - 1, y + 7, z).setType(Material.IRON_BARS);
        world.getBlockAt(x + 1, y + 7, z).setType(Material.IRON_BARS);

        // Animated screen particles around the screens
        world.spawnParticle(Particle.END_ROD, new Location(world, x, y + 4.5, z - 1.2), 15, 1, 0.5, 0.1, 0.01);
        world.spawnParticle(Particle.END_ROD, new Location(world, x, y + 4.5, z + 1.2), 15, 1, 0.5, 0.1, 0.01);

        // Subtle screen flicker
        new BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (ticks > 1200 || !Bukkit.getWorld(ARENA_WORLD_NAME).equals(world)) {
                    cancel();
                    return;
                }
                world.spawnParticle(Particle.END_ROD, new Location(world, x, y + 4.5, z - 1.2), 3, 1, 0.5, 0.1, 0.01);
                world.spawnParticle(Particle.END_ROD, new Location(world, x, y + 4.5, z + 1.2), 3, 1, 0.5, 0.1, 0.01);
                ticks++;
            }
        }.runTaskTimer(BuckshotRoulette.getInstance(), 5L, 3L);
    }

    private void buildDealerHologram(World world, int x, int y, int z) {
        // Dealer position - behind the table, standing at table level
        Location dealerLoc = new Location(world, x, y + 1.2, z - 2.5);

        // Main dealer hologram
        ArmorStand dealer = (ArmorStand) world.spawnEntity(dealerLoc, EntityType.ARMOR_STAND);
        dealer.setVisible(false);
        dealer.setGravity(false);
        dealer.setBasePlate(false);
        dealer.setArms(true);
        dealer.setMarker(true);

        // Dealer head - mysterious skull
        ItemStack skull = new ItemStack(Material.WITHER_SKELETON_SKULL);
        dealer.setHelmet(skull);

        // Floating dealer text - larger
        ArmorStand text1 = (ArmorStand) world.spawnEntity(
            new Location(world, x, y + 3.2, z - 2.5), EntityType.ARMOR_STAND);
        text1.setVisible(false);
        text1.setGravity(false);
        text1.setBasePlate(false);
        text1.setSmall(false);
        text1.setCustomName("§8§l🎩 DEALER");
        text1.setCustomNameVisible(true);

        // Dealer dialogue
        ArmorStand text2 = (ArmorStand) world.spawnEntity(
            new Location(world, x, y + 2.7, z - 2.5), EntityType.ARMOR_STAND);
        text2.setVisible(false);
        text2.setGravity(false);
        text2.setBasePlate(false);
        text2.setSmall(true);
        text2.setCustomName("§7\"Feeling lucky?\"");
        text2.setCustomNameVisible(true);

        // Dramatic particle aura around dealer
        new BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (ticks > 1200 || !Bukkit.getWorld(ARENA_WORLD_NAME).equals(world)) {
                    cancel();
                    return;
                }
                // Smoky atmosphere
                world.spawnParticle(Particle.SMOKE,
                    new Location(world, x, y + 1.5, z - 2.5),
                    3, 0.5, 0.5, 0.5, 0.02);
                ticks++;
            }
        }.runTaskTimer(BuckshotRoulette.getInstance(), 10L, 5L);
    }

    private void buildBulletChamber(World world, int x, int y, int z) {
        // Visual indicator of shotgun chamber/bullets
        // Shows bullet slots around the dealer area
        for (int i = 0; i < 8; i++) {
            double angle = Math.toRadians(i * 45);
            double slotX = x + (Math.cos(angle) * 1.2);
            double slotZ = z + (Math.sin(angle) * 1.2);

            Location slotLoc = new Location(world, slotX, y + 0.5, slotZ);

            ArmorStand slot = (ArmorStand) world.spawnEntity(slotLoc, EntityType.ARMOR_STAND);
            slot.setVisible(false);
            slot.setGravity(false);
            slot.setBasePlate(false);
            slot.setSmall(true);
            slot.setMarker(true);
            slot.setCustomName("§8●");
            slot.setCustomNameVisible(true);
        }
    }

    private void buildAtmosphericLighting(World world, int x, int y, int z) {
        // Build 4 hanging lamps at the corners of the room
        int[] spotX = {-4, 4, -4, 4};
        int[] spotZ = {-4, -4, 4, 4};

        for (int i = 0; i < 4; i++) {
            int sx = x + spotX[i];
            int sz = z + spotZ[i];

            // Hang iron bars and a lantern
            world.getBlockAt(sx, y + 6, sz).setType(Material.IRON_BARS);
            
            // Alternating standard and soul lanterns for industrial aesthetic
            if (i % 2 == 0) {
                world.getBlockAt(sx, y + 5, sz).setType(Material.SOUL_LANTERN);
            } else {
                world.getBlockAt(sx, y + 5, sz).setType(Material.LANTERN);
            }

            // Invisible light block
            Block light = world.getBlockAt(sx, y + 5, sz);
            light.setType(Material.LIGHT);

            final int index = i;
            new BukkitRunnable() {
                int ticks = 0;
                @Override
                public void run() {
                    if (ticks > 600 || !Bukkit.getWorld(ARENA_WORLD_NAME).equals(world)) {
                        cancel();
                        return;
                    }
                    world.spawnParticle(Particle.END_ROD,
                        new Location(world, x + spotX[index], y + 4, z + spotZ[index]),
                        1, 0.1, 0.1, 0.1, 0.01);
                    ticks++;
                }
            }.runTaskTimer(BuckshotRoulette.getInstance(), 20L, 4L);
        }

        // Ambient dust particles in the room
        new BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (ticks > 600 || !Bukkit.getWorld(ARENA_WORLD_NAME).equals(world)) {
                    cancel();
                    return;
                }
                world.spawnParticle(Particle.DUST,
                    new Location(world, x + (new Random().nextInt(12) - 6),
                                       y + 1 + (new Random().nextInt(4)),
                                       z + (new Random().nextInt(12) - 6)),
                    1, 0, 0, 0, 0,
                    new org.bukkit.Particle.DustOptions(
                        Color.fromRGB(90, 80, 70), 0.25f));
                ticks++;
            }
        }.runTaskTimer(BuckshotRoulette.getInstance(), 1L, 20L);
    }

    private void teleportPlayersToSeats(ArenaData data, List<com.buckshot.game.BuckshotPlayer> players, World world, int x, int y, int z) {
        double radius = 4.5;

        for (int i = 0; i < players.size(); i++) {
            com.buckshot.game.BuckshotPlayer bp = players.get(i);
            double angle = Math.toRadians(i * (360.0 / Math.max(players.size(), 1)));
            double seatX = x + (Math.cos(angle) * radius);
            double seatZ = z + (Math.sin(angle) * radius);
            int blockX = (int) Math.round(seatX);
            int blockZ = (int) Math.round(seatZ);

            Location seatLoc = new Location(world, blockX + 0.5, y + 1.0, blockZ + 0.5);
            org.bukkit.util.Vector direction = new org.bukkit.util.Vector(
                (x + 0.5) - (blockX + 0.5), 
                -0.2, 
                (z + 0.5) - (blockZ + 0.5)
            ).normalize();
            seatLoc.setDirection(direction);

            if (!bp.isBot()) {
                Player player = Bukkit.getPlayer(bp.getUuid());
                if (player != null) {
                    player.teleport(seatLoc);
                }
            }

            // Player chair/stool (Nether Brick Fence support + Polished Blackstone Slab top)
            for (int sy = y - 5; sy < y; sy++) {
                Block support = world.getBlockAt(blockX, sy, blockZ);
                support.setType(Material.NETHER_BRICK_FENCE);
            }

            Block chair = world.getBlockAt(blockX, y, blockZ);
            chair.setType(Material.POLISHED_BLACKSTONE_SLAB);
            if (chair.getBlockData() instanceof org.bukkit.block.data.type.Slab) {
                org.bukkit.block.data.type.Slab slab = (org.bukkit.block.data.type.Slab) chair.getBlockData();
                slab.setType(org.bukkit.block.data.type.Slab.Type.TOP);
                chair.setBlockData(slab);
            }

            // Sitting marker hologram - y + 3.2 is exactly above player's head (seat is at y + 1.0)
            ArmorStand seatMarker = (ArmorStand) world.spawnEntity(
                new Location(world, blockX + 0.5, y + 3.2, blockZ + 0.5), EntityType.ARMOR_STAND);
            seatMarker.setVisible(false);
            seatMarker.setGravity(false);
            seatMarker.setBasePlate(false);
            seatMarker.setMarker(true);
            seatMarker.setSmall(true);
            
            // Format name with resource pack hearts (\uE100 = full heart, \uE101 = empty heart)
            StringBuilder hpStr = new StringBuilder();
            for (int h = 0; h < bp.getHp(); h++) {
                hpStr.append("\uE100");
            }
            for (int h = 0; h < bp.getMaxHp() - bp.getHp(); h++) {
                hpStr.append("\uE101");
            }
            seatMarker.setCustomName("§e" + bp.getName() + " §7[§f" + hpStr.toString() + "§7]");
            seatMarker.setCustomNameVisible(true);

            data.getSeatMarkers().put(bp.getUuid(), seatMarker);
        }
    }

    private void playDramaticEntrance(List<com.buckshot.game.BuckshotPlayer> players, World world, int x, int y, int z) {
        // Play dramatic sounds and effects for all players
        for (com.buckshot.game.BuckshotPlayer bp : players) {
            if (!bp.isBot()) {
                Player player = Bukkit.getPlayer(bp.getUuid());
                if (player != null) {
                    // Door creak / dramatic sound
                    player.playSound(player.getLocation(), Sound.BLOCK_WOODEN_DOOR_OPEN, 1.0f, 0.5f);

                    // Dark atmosphere
                    player.sendTitle("§4§l🎲 BUCKSHOT ROULETTE", "§7Dealer is waiting...", 10, 40, 10);

                    // Flicker effect
                    Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
                        player.playSound(player.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 0.5f, 0.3f);
                    }, 20L);
                }
            }
        }
    }

    public void updateArenaDisplay(UUID gameId, int liveBullets, int blankBullets, String currentPlayer, int playersAlive) {
        ArenaData data = arenas.get(gameId);
        if (data == null) return;

        World world = data.getWorld();
        if (world == null) return;

        // Spawn particles floating just above the table center (minimalist holographic indicator)
        Location displayLoc = new Location(world, data.centerX, data.centerY + 1.5, data.centerZ);

        // Update display with bullet info - red particles for warning
        int totalBullets = liveBullets + blankBullets;

        // Dramatic red warning particles on West side
        if (liveBullets > 0) {
            Particle.DustOptions warningRed = new Particle.DustOptions(BLOOD_RED, 0.8f);
            world.spawnParticle(DUST, displayLoc.clone().add(-0.5, 0, 0), liveBullets * 3, 0.2, 0.2, 0.2, 0.01, warningRed);
        }

        // Safe green particles on East side
        if (blankBullets > 0) {
            Particle.DustOptions safeGreen = new Particle.DustOptions(Color.fromRGB(50, 200, 50), 0.6f);
            world.spawnParticle(DUST, displayLoc.clone().add(0.5, 0, 0), blankBullets * 3, 0.2, 0.2, 0.2, 0.01, safeGreen);
        }

        // Screen update flash sound
        world.playSound(displayLoc, Sound.BLOCK_NOTE_BLOCK_PLING, 0.3f, 1.5f);

        // Dramatic particle burst when updating
        world.spawnParticle(Particle.FIREWORK, displayLoc, 5, 0.3, 0.3, 0.3, 0.01);
    }

    public void playShootEffect(UUID gameId, boolean isLive, Player target) {
        ArenaData data = arenas.get(gameId);
        if (data == null) return;

        Location loc = target.getLocation();
        World world = data.getWorld();

        if (isLive) {
            // EXPLOSION EFFECT - more dramatic
            world.spawnParticle(Particle.EXPLOSION_EMITTER, loc, 1);
            world.spawnParticle(Particle.EXPLOSION, loc, 3);
            world.spawnParticle(Particle.LAVA, loc.add(0, 1, 0), 60, 0.5, 0.5, 0.5, 0.1);

            // Blood red particles
            Particle.DustOptions bloodRed = new Particle.DustOptions(BLOOD_RED, 1.0f);
            world.spawnParticle(DUST, loc.add(0, 1, 0), 50, 0.8, 0.8, 0.8, 0.05, bloodRed);

            // Screen shake effect (via particles)
            for (int i = 0; i < 5; i++) {
                world.spawnParticle(Particle.BLOCK,
                    loc.clone().add(new Random().nextDouble() - 0.5,
                                   new Random().nextDouble(),
                                   new Random().nextDouble() - 0.5),
                    5, 0, 0, 0, 0.1,
                    Material.REDSTONE_BLOCK.createBlockData());
            }

            world.playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 0.6f);
            world.playSound(loc, Sound.ENTITY_WITHER_HURT, 0.5f, 0.5f);

            // Title for everyone
            for (Player p : world.getPlayers()) {
                p.sendTitle("§4💥 LIVE!", "§c" + target.getName() + " TERKENA!", 5, 20, 5);
            }
        } else {
            // BLANK - smoke and click effect
            world.spawnParticle(Particle.CRIT, loc.add(0, 1, 0), 30, 0.4, 0.4, 0.4, 0.08);
            world.spawnParticle(Particle.SMOKE, loc.add(0, 1.5, 0), 20, 0.3, 0.3, 0.3, 0.05);

            // Click sound
            world.playSound(loc, Sound.BLOCK_WOODEN_BUTTON_CLICK_ON, 1.0f, 2.0f);

            for (Player p : world.getPlayers()) {
                p.sendTitle("§a✅ BLANK!", "§a" + target.getName() + " Selamat!", 5, 20, 5);
            }
        }
    }

    public void playVictoryEffect(Player winner) {
        Location loc = winner.getLocation();
        World world = loc.getWorld();

        // Epic victory fanfare
        world.playSound(loc, Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);

        // Multi-colored celebration particles
        Color[] colors = {
            Color.fromRGB(255, 215, 0),   // Gold
            Color.fromRGB(255, 100, 100), // Red
            Color.fromRGB(100, 255, 100), // Green
            Color.fromRGB(100, 100, 255), // Blue
            Color.fromRGB(255, 150, 255)  // Pink
        };

        for (int i = 0; i < colors.length; i++) {
            final Color color = colors[i];
            new BukkitRunnable() {
                int ticks = 0;
                @Override
                public void run() {
                    if (ticks > 40) {
                        cancel();
                        return;
                    }
                    Particle.DustOptions dust = new Particle.DustOptions(color, 1.0f);
                    world.spawnParticle(DUST,
                        loc.clone().add(0, 3, 0),
                        20, 1, 2, 1, 0.1, dust);
                    ticks++;
                }
            }.runTaskTimer(BuckshotRoulette.getInstance(), i * 8L, 2L);
        }

        // Totem effect
        world.spawnParticle(Particle.TOTEM_OF_UNDYING, loc.clone().add(0, 2, 0), 100, 1, 2, 1, 0.1);
        world.spawnParticle(Particle.FIREWORK, loc.clone().add(0, 2, 0), 50, 0.5, 0.5, 0.5, 0.05);

        // Title
        winner.sendTitle("§6§l🏆🏆🏆 KAMU MENANG! 🏆🏆🏆", "§eSelamat, survivor!", 20, 100, 20);
    }

    public void playDeathEffect(Player dead) {
        Location loc = dead.getLocation();
        World world = loc.getWorld();

        // Dramatic death
        world.playSound(loc, Sound.ENTITY_WITHER_DEATH, 1.0f, 0.5f);

        // Death particles
        world.spawnParticle(Particle.SOUL, loc, 50, 0.5, 1, 0.5, 0.1);
        world.spawnParticle(Particle.SMOKE, loc.add(0, 1, 0), 30, 0.5, 0.5, 0.5, 0.05);

        // Screen flash red
        for (Player p : world.getPlayers()) {
            p.sendTitle("§4💀 " + dead.getName() + " MATI!", "§7Tereliminasi...", 10, 30, 10);
        }
    }

    public void cleanupArena(UUID gameId) {
        ArenaData data = arenas.remove(gameId);
        if (data == null) return;

        World world = data.getWorld();
        if (world == null) return;

        // Clear arena blocks asynchronously
        new BukkitRunnable() {
            int cx = data.centerX;
            int cy = data.centerY;
            int cz = data.centerZ;
            int radius = 20;

            @Override
            public void run() {
                // Clear blocks
                for (int x = -radius; x <= radius; x++) {
                    for (int z = -radius; z <= radius; z++) {
                        for (int y = -5; y <= 15; y++) {
                            Block block = world.getBlockAt(cx + x, cy + y, cz + z);
                            if (block.getType() != Material.AIR) {
                                block.setType(Material.AIR);
                            }
                        }
                    }
                }

                // Remove entities (holograms) only within this arena's area
                for (org.bukkit.entity.Entity entity : world.getEntities()) {
                    if (entity instanceof ArmorStand) {
                        Location entityLoc = entity.getLocation();
                        double dx = entityLoc.getX() - cx;
                        double dz = entityLoc.getZ() - cz;
                        double dy = entityLoc.getY() - cy;
                        if (dx * dx + dz * dz <= (radius + 5) * (radius + 5) && dy >= -10 && dy <= 20) {
                            entity.remove();
                        }
                    }
                }

                cancel();
            }
        }.runTaskLater(BuckshotRoulette.getInstance(), 100L);
    }

    public ArenaData getArenaData(UUID gameId) {
        return arenas.get(gameId);
    }

    public static class ArenaData {
        private final UUID gameId;
        private final World world;
        private final int centerX;
        private final int centerY;
        private final int centerZ;
        private final int playerCount;
        private final Map<UUID, ArmorStand> seatMarkers = new HashMap<>();

        public ArenaData(UUID gameId, World world, int centerX, int centerY, int centerZ, int playerCount) {
            this.gameId = gameId;
            this.world = world;
            this.centerX = centerX;
            this.centerY = centerY;
            this.centerZ = centerZ;
            this.playerCount = playerCount;
        }

        public UUID getGameId() { return gameId; }
        public World getWorld() { return world; }
        public int getCenterX() { return centerX; }
        public int getCenterY() { return centerY; }
        public int getCenterZ() { return centerZ; }
        public int getPlayerCount() { return playerCount; }
        public Map<UUID, ArmorStand> getSeatMarkers() { return seatMarkers; }
    }
}
