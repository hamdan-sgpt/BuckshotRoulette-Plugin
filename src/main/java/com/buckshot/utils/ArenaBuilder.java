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

        // Build authentic Buckshot Roulette table
        buildAuthenticTable(world, baseX, baseY, baseZ);

        // Build the monitor display
        buildDisplayScreen(world, baseX, baseY + 4, baseZ);

        // Build dealer hologram
        buildDealerHologram(world, baseX, baseY + 2, baseZ);

        // Build bullet chamber indicator
        buildBulletChamber(world, baseX, baseY + 2, baseZ - 5);

        // Build dramatic lighting
        buildAtmosphericLighting(world, baseX, baseY, baseZ);

        // Teleport players to seats
        teleportPlayersToSeats(players, world, baseX, baseY, baseZ);

        // Save arena data
        ArenaData data = new ArenaData(gameId, world, baseX, baseY, baseZ, players.size());
        arenas.put(gameId, data);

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
            if (world != null) {
                world.setGameRule(GameRule.DO_MOB_SPAWNING, false);
                world.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false);
                world.setTime(18000); // Midnight
            }
        }
        return world;
    }

    private void buildAuthenticTable(World world, int x, int y, int z) {
        int radius = 10;

        // Base layer - dark green felt (casino table style)
        BlockData felt = Material.GREEN_STAINED_GLASS.createBlockData();

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                if (dist <= radius) {
                    Block block = world.getBlockAt(x + dx, y, z + dz);
                    block.setBlockData(felt);
                }
            }
        }

        // Table border - dark wood frame
        BlockData woodFrame = Material.DARK_OAK_PLANKS.createBlockData();
        BlockData metalRim = Material.IRON_BLOCK.createBlockData();

        for (int dx = -radius - 1; dx <= radius + 1; dx++) {
            for (int dz = -radius - 1; dz <= radius + 1; dz++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                double innerDist = Math.sqrt(Math.max(0, dx - 0.5) * Math.max(0, dx - 0.5) +
                                             Math.max(0, dz - 0.5) * Math.max(0, dz - 0.5));

                if (dist > radius - 0.5 && dist <= radius + 1.5 && innerDist > radius) {
                    Block block = world.getBlockAt(x + dx, y, z + dz);
                    block.setBlockData(dx == -radius - 1 || dx == radius + 1 ||
                                       dz == -radius - 1 || dz == radius + 1 ? metalRim : woodFrame);
                }
            }
        }

        // Table legs - metallic
        BlockData leg = Material.IRON_BLOCK.createBlockData();
        for (int angle = 0; angle < 360; angle += 90) {
            int legX = x + (int) (Math.cos(Math.toRadians(angle)) * (radius - 1));
            int legZ = z + (int) (Math.sin(Math.toRadians(angle)) * (radius - 1));

            for (int legY = y - 1; legY >= y - 5; legY--) {
                Block legBlock = world.getBlockAt(legX, legY, legZ);
                legBlock.setBlockData(leg);
            }
        }

        // Under-table glow (ambient lighting)
        BlockData glow = Material.SEA_LANTERN.createBlockData();
        for (int dx = -radius + 2; dx <= radius - 2; dx++) {
            for (int dz = -radius + 2; dz <= radius - 2; dz++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                if (dist <= radius - 3) {
                    Block block = world.getBlockAt(x + dx, y - 1, z + dz);
                    block.setBlockData(glow);
                }
            }
        }
    }

    private void buildDisplayScreen(World world, int x, int y, int z) {
        // Screen frame - industrial/warehouse style
        BlockData frame = Material.BLACK_CONCRETE.createBlockData();
        BlockData screen = Material.BLUE_STAINED_GLASS.createBlockData();
        BlockData screenOff = Material.GRAY_STAINED_GLASS.createBlockData();

        // Build screen dimensions
        int screenWidth = 9;
        int screenHeight = 6;

        // Outer frame
        for (int sx = -screenWidth / 2; sx <= screenWidth / 2; sx++) {
            for (int sy = 0; sy < screenHeight; sy++) {
                Block frameBlock = world.getBlockAt(x + sx, y + sy, z + 12);
                frameBlock.setBlockData(frame);
            }
        }

        // Screen (center)
        for (int sx = -screenWidth / 2 + 1; sx <= screenWidth / 2 - 1; sx++) {
            for (int sy = 1; sy < screenHeight - 1; sy++) {
                Block screenBlock = world.getBlockAt(x + sx, y + sy, z + 12);
                screenBlock.setBlockData(screen);
            }
        }

        // Screen mount/stand
        BlockData stand = Material.IRON_BARS.createBlockData();
        for (int standY = -4; standY < 0; standY++) {
            Block standBlock = world.getBlockAt(x, y + standY, z + 12);
            standBlock.setBlockData(stand);
        }

        // Screen base
        Block base = world.getBlockAt(x, y - 4, z + 12);
        base.setType(Material.IRON_BLOCK);

        // Animated screen particles
        world.spawnParticle(Particle.END_ROD,
            new Location(world, x, y + 3, z + 11.5),
            30, 4, 2.5, 0, 0.03);

        // Subtle screen flicker
        new BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (ticks > 1200 || !Bukkit.getWorld(ARENA_WORLD_NAME).equals(world)) {
                    cancel();
                    return;
                }
                world.spawnParticle(Particle.END_ROD,
                    new Location(world, x, y + 3, z + 11.5),
                    5, 4, 2.5, 0, 0.01);
                ticks++;
            }
        }.runTaskTimer(BuckshotRoulette.getInstance(), 5L, 3L);
    }

    private void buildDealerHologram(World world, int x, int y, int z) {
        // Dealer position - behind the table
        Location dealerLoc = new Location(world, x, y + 1.2, z - 4);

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
            new Location(world, x, y + 3.0, z - 3), EntityType.ARMOR_STAND);
        text1.setVisible(false);
        text1.setGravity(false);
        text1.setBasePlate(false);
        text1.setSmall(false);
        text1.setCustomName("§8§l🎩 DEALER");
        text1.setCustomNameVisible(true);

        // Dealer dialogue
        ArmorStand text2 = (ArmorStand) world.spawnEntity(
            new Location(world, x, y + 2.5, z - 3), EntityType.ARMOR_STAND);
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
                    new Location(world, x, y + 1.5, z - 4),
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
            int slotX = x + (int) (Math.cos(angle) * 2);
            int slotZ = z + (int) (Math.sin(angle) * 2);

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
        // Dim, atmospheric lighting like the original game
        // Overhead spotlights
        int[] spotX = {-8, 8, -8, 8};
        int[] spotZ = {-8, -8, 8, 8};

        for (int i = 0; i < 4; i++) {
            final int index = i;
            // Light source
            Block light = world.getBlockAt(x + spotX[index], y + 15, z + spotZ[index]);
            light.setType(Material.LIGHT);

            // Light beam particles
            new BukkitRunnable() {
                int ticks = 0;
                @Override
                public void run() {
                    if (ticks > 600 || !Bukkit.getWorld(ARENA_WORLD_NAME).equals(world)) {
                        cancel();
                        return;
                    }
                    world.spawnParticle(Particle.END_ROD,
                        new Location(world, x + spotX[index], y + 10, z + spotZ[index]),
                        1, 0.2, 0.2, 0.2, 0.01);
                    ticks++;
                }
            }.runTaskTimer(BuckshotRoulette.getInstance(), 20L, 2L);
        }

        // Ambient dust particles
        new BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (ticks > 600 || !Bukkit.getWorld(ARENA_WORLD_NAME).equals(world)) {
                    cancel();
                    return;
                }
                world.spawnParticle(Particle.DUST,
                    new Location(world, x + (new Random().nextInt(20) - 10),
                                       y + 1 + (new Random().nextInt(5)),
                                       z + (new Random().nextInt(20) - 10)),
                    1, 0, 0, 0, 0,
                    new org.bukkit.Particle.DustOptions(
                        Color.fromRGB(100, 90, 80), 0.3f));
                ticks++;
            }
        }.runTaskTimer(BuckshotRoulette.getInstance(), 1L, 30L);
    }

    private void teleportPlayersToSeats(List<com.buckshot.game.BuckshotPlayer> players, World world, int x, int y, int z) {
        int radius = 12;

        for (int i = 0; i < players.size(); i++) {
            com.buckshot.game.BuckshotPlayer bp = players.get(i);
            double angle = Math.toRadians(i * (360.0 / Math.max(players.size(), 1)));
            int seatX = x + (int) (Math.cos(angle) * radius);
            int seatZ = z + (int) (Math.sin(angle) * radius);

            Location seatLoc = new Location(world, seatX + 0.5, y + 1, seatZ + 0.5);
            seatLoc.setYaw((float) Math.toDegrees(angle) + 180);

            if (!bp.isBot()) {
                Player player = Bukkit.getPlayer(bp.getUuid());
                if (player != null) {
                    player.teleport(seatLoc);
                }
            }

            // Player chair/stool
            for (int sy = y - 5; sy < y; sy++) {
                Block support = world.getBlockAt(seatX, sy, seatZ);
                support.setType(Material.DARK_OAK_FENCE);
            }

            Block chair = world.getBlockAt(seatX, y, seatZ);
            chair.setType(Material.DARK_OAK_SLAB);
            if (chair.getBlockData() instanceof org.bukkit.block.data.type.Slab) {
                org.bukkit.block.data.type.Slab slab = (org.bukkit.block.data.type.Slab) chair.getBlockData();
                slab.setType(org.bukkit.block.data.type.Slab.Type.TOP);
                chair.setBlockData(slab);
            }

            // Sitting marker hologram
            ArmorStand seatMarker = (ArmorStand) world.spawnEntity(
                new Location(world, seatX + 0.5, y + 1.5, seatZ + 0.5), EntityType.ARMOR_STAND);
            seatMarker.setVisible(false);
            seatMarker.setGravity(false);
            seatMarker.setBasePlate(false);
            seatMarker.setMarker(true);
            seatMarker.setSmall(true);
            seatMarker.setCustomName("§e" + bp.getName());
            seatMarker.setCustomNameVisible(true);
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

        Location displayLoc = new Location(world, data.centerX, data.centerY + 4, data.centerZ + 10);

        // Update display with bullet info - red particles for warning
        int totalBullets = liveBullets + blankBullets;

        // Dramatic red warning particles
        if (liveBullets > 0) {
            Particle.DustOptions warningRed = new Particle.DustOptions(BLOOD_RED, 0.8f);
            world.spawnParticle(DUST,
                displayLoc.clone().add(-2, 1, 0),
                liveBullets * 3, 0.3, 0.3, 0.3, 0.01, warningRed);
        }

        // Safe green particles for blanks
        if (blankBullets > 0) {
            Particle.DustOptions safeGreen = new Particle.DustOptions(Color.fromRGB(50, 200, 50), 0.6f);
            world.spawnParticle(DUST,
                displayLoc.clone().add(2, 1, 0),
                blankBullets * 3, 0.3, 0.3, 0.3, 0.01, safeGreen);
        }

        // Screen update flash
        world.playSound(displayLoc, Sound.BLOCK_NOTE_BLOCK_PLING, 0.3f, 1.5f);

        // Dramatic particle burst when updating
        world.spawnParticle(Particle.FIREWORK, displayLoc, 5, 1, 1, 1, 0.01);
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
    }
}
