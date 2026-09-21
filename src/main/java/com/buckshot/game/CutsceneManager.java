package com.buckshot.game;

import com.buckshot.BuckshotRoulette;
import com.buckshot.utils.ArenaBuilder.ArenaData;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class CutsceneManager {

    // Phase durations (in ticks - 20 ticks = 1 second)
    private static final int PHASE_WAKE_UP = 50;        // 2.5s
    private static final int PHASE_LIGHTS = 80;         // 4s
    private static final int PHASE_HALLWAY = 100;       // 5s
    private static final int PHASE_DOOR = 50;           // 2.5s
    private static final int PHASE_ENTER = 80;          // 4s
    private static final int PHASE_DEALER = 60;         // 3s
    private static final int PHASE_TABLE = 60;          // 3s
    private static final int PHASE_SIT = 50;            // 2.5s

    public static void playIntroCutscene(BuckshotGame game, ArenaData arenaData, Runnable onComplete) {
        if (arenaData == null || arenaData.getWorld() == null) {
            if (onComplete != null) onComplete.run();
            return;
        }

        List<BuckshotPlayer> players = game.getPlayers();
        Map<UUID, Location> endLocations = new HashMap<>();
        Map<UUID, GameMode> originalModes = new HashMap<>();

        // Store end locations and setup players in blackout
        for (BuckshotPlayer bp : players) {
            if (!bp.isBot()) {
                Player p = Bukkit.getPlayer(bp.getUuid());
                if (p != null) {
                    originalModes.put(p.getUniqueId(), p.getGameMode());
                    endLocations.put(p.getUniqueId(), game.getPlayerLocation(bp));

                    // Setup - reduced darkness, only brief blindness
                    p.setGameMode(GameMode.SPECTATOR);
                    p.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, 300, 0, false, false, false));
                    p.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 60, 0, false, false, false));
                    p.getInventory().clear();
                }
            }
        }

        // Start cinematic sequence
        playPhase1_WakeUp(game, arenaData, players, originalModes, endLocations, onComplete);
    }

    // ========== PHASE 1: WAKE UP ==========
    private static void playPhase1_WakeUp(BuckshotGame game, ArenaData arenaData, List<BuckshotPlayer> players,
            Map<UUID, GameMode> originalModes, Map<UUID, Location> endLocations, Runnable onComplete) {

        Location startLoc = new Location(arenaData.getWorld(),
            arenaData.getCenterX(),
            arenaData.getCenterY() + 0.5,
            arenaData.getCenterZ() + 18);
        startLoc.setYaw(180);
        startLoc.setPitch(25);

        for (BuckshotPlayer bp : players) {
            if (!bp.isBot()) {
                Player p = Bukkit.getPlayer(bp.getUuid());
                if (p != null) p.teleport(startLoc);
            }
        }

        new BukkitRunnable() {
            int ticks = 0;
            float originalPitch = 25;
            float targetPitch = -10;

            @Override
            public void run() {
                if (!game.isGameActive()) { cancel(); return; }

                double progress = (double) ticks / PHASE_WAKE_UP;

                for (BuckshotPlayer bp : players) {
                    if (!bp.isBot()) {
                        Player p = Bukkit.getPlayer(bp.getUuid());
                        if (p != null) {
                            float currentPitch = (float) (originalPitch + (targetPitch - originalPitch) * easeOutQuad(progress));
                            float yawVariation = (float) Math.sin(ticks * 0.05) * 3;

                            Location loc = startLoc.clone();
                            loc.setPitch(currentPitch);
                            loc.setYaw(180 + yawVariation);
                            loc.setY(startLoc.getY() + progress * 1.0);

                            // Subtle breathing shake
                            if (ticks % 4 == 0) {
                                loc.setX(loc.getX() + (Math.random() - 0.5) * 0.02);
                            }

                            p.teleport(loc);

                            // Minimal sound - hanya heartbeat essential
                            if (ticks == 30) {
                                p.playSound(p.getLocation(), Sound.ENTITY_WARDEN_HEARTBEAT, 0.4f, 0.6f);
                            }
                        }
                    }
                }

                ticks++;

                if (ticks >= PHASE_WAKE_UP) {
                    cancel();
                    for (BuckshotPlayer bp : players) {
                        if (!bp.isBot()) {
                            Player p = Bukkit.getPlayer(bp.getUuid());
                            if (p != null) {
                                p.playSound(p.getLocation(), Sound.BLOCK_LANTERN_HIT, 0.3f, 1.0f);
                                p.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 5, 0, false, false, false));
                            }
                        }
                    }
                    playPhase2_Lights(game, arenaData, players, originalModes, endLocations, onComplete);
                }
            }
        }.runTaskTimer(BuckshotRoulette.getInstance(), 0L, 1L);
    }

    // ========== PHASE 2: LIGHTS ==========
    private static void playPhase2_Lights(BuckshotGame game, ArenaData arenaData, List<BuckshotPlayer> players,
            Map<UUID, GameMode> originalModes, Map<UUID, Location> endLocations, Runnable onComplete) {

        Location hallwayStart = new Location(arenaData.getWorld(),
            arenaData.getCenterX(),
            arenaData.getCenterY() + 1.6,
            arenaData.getCenterZ() + 16);
        hallwayStart.setYaw(180);
        hallwayStart.setPitch(-5);

        new BukkitRunnable() {
            int ticks = 0;
            boolean titleShown = false;

            @Override
            public void run() {
                if (!game.isGameActive()) { cancel(); return; }

                double progress = (double) ticks / PHASE_LIGHTS;

                for (BuckshotPlayer bp : players) {
                    if (!bp.isBot()) {
                        Player p = Bukkit.getPlayer(bp.getUuid());
                        if (p != null) {
                            Location loc = hallwayStart.clone();
                            double bobY = Math.sin(ticks * 0.2) * 0.05;
                            loc.setX(loc.getX() + Math.sin(ticks * 0.15) * 0.03);
                            loc.setYaw(loc.getYaw() + (float)(Math.sin(ticks * 0.1) * 0.3));
                            p.teleport(loc);

                            // Show title ke semua player
                            if (progress >= 0.3 && !titleShown) {
                                titleShown = true;
                                broadcastTitle(players, "§4§lBUCKSHOT ROULETTE", "§7You have no choice...", 5, 50, 10);
                                broadcastSound(players, Sound.ENTITY_WARDEN_HEARTBEAT, 0.5f, 0.5f);
                            }

                            // Occasional flicker - tapi jarang
                            if (ticks == 25 || ticks == 55) {
                                p.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 3, 1, false, false, false));
                            }
                        }
                    }
                }

                ticks++;

                if (ticks >= PHASE_LIGHTS) {
                    cancel();
                    playPhase3_Hallway(game, arenaData, players, hallwayStart, originalModes, endLocations, onComplete);
                }
            }
        }.runTaskTimer(BuckshotRoulette.getInstance(), 0L, 1L);
    }

    // ========== PHASE 3: HALLWAY ==========
    private static void playPhase3_Hallway(BuckshotGame game, ArenaData arenaData, List<BuckshotPlayer> players,
            Location startLoc, Map<UUID, GameMode> originalModes, Map<UUID, Location> endLocations, Runnable onComplete) {

        Location hallwayEnd = new Location(arenaData.getWorld(),
            arenaData.getCenterX(),
            arenaData.getCenterY() + 1.6,
            arenaData.getCenterZ() + 8);
        hallwayEnd.setYaw(180);
        hallwayEnd.setPitch(-5);

        new BukkitRunnable() {
            int ticks = 0;
            int footstepTimer = 0;

            @Override
            public void run() {
                if (!game.isGameActive()) { cancel(); return; }

                double progress = (double) ticks / PHASE_HALLWAY;
                double easeProgress = easeInOutCubic(progress);
                double currentZ = startLoc.getZ() - ((startLoc.getZ() - hallwayEnd.getZ()) * easeProgress);

                // Walking motion
                double walkCycle = Math.sin(ticks * 0.35) * 0.1;
                double swayX = Math.sin(ticks * 0.175) * 0.04;
                float pitchNod = (float) (Math.sin(ticks * 0.35) * 1.5);
                float yawSway = (float) (Math.sin(ticks * 0.175) * 2);

                for (BuckshotPlayer bp : players) {
                    if (!bp.isBot()) {
                        Player p = Bukkit.getPlayer(bp.getUuid());
                        if (p != null) {
                            Location loc = new Location(arenaData.getWorld(),
                                startLoc.getX() + swayX,
                                startLoc.getY() + walkCycle,
                                currentZ);
                            loc.setYaw(180 + yawSway);
                            loc.setPitch(pitchNod);
                            p.teleport(loc);

                            // Footstep - tapi tidak sering
                            footstepTimer++;
                            if (footstepTimer >= 15) {
                                footstepTimer = 0;
                                p.playSound(p.getLocation(), Sound.BLOCK_DEEPSLATE_BRICKS_STEP, 0.2f, 0.8f);
                            }

                            // Heartbeat jarang
                            if (ticks == 50) {
                                p.playSound(p.getLocation(), Sound.ENTITY_WARDEN_HEARTBEAT, 0.3f, 0.7f);
                            }
                        }
                    }
                }

                ticks++;

                if (ticks >= PHASE_HALLWAY) {
                    cancel();
                    playPhase4_Door(game, arenaData, players, hallwayEnd, originalModes, endLocations, onComplete);
                }
            }
        }.runTaskTimer(BuckshotRoulette.getInstance(), 0L, 1L);
    }

    // ========== PHASE 4: DOOR ==========
    private static void playPhase4_Door(BuckshotGame game, ArenaData arenaData, List<BuckshotPlayer> players,
            Location startLoc, Map<UUID, GameMode> originalModes, Map<UUID, Location> endLocations, Runnable onComplete) {

        new BukkitRunnable() {
            int ticks = 0;
            boolean doorSoundPlayed = false;

            @Override
            public void run() {
                if (!game.isGameActive()) { cancel(); return; }

                double progress = (double) ticks / PHASE_DOOR;

                for (BuckshotPlayer bp : players) {
                    if (!bp.isBot()) {
                        Player p = Bukkit.getPlayer(bp.getUuid());
                        if (p != null) {
                            Location loc = startLoc.clone();
                            float doorYaw = (float) (180 + Math.sin(progress * Math.PI) * 15);
                            loc.setYaw(doorYaw);
                            loc.setPitch((float) (Math.sin(progress * Math.PI * 0.5) * 5));

                            if (ticks % 6 == 0) {
                                loc.setX(loc.getX() + (Math.random() - 0.5) * 0.01);
                            }

                            p.teleport(loc);

                            // Door sound sekali aja
                            if (progress > 0.3 && !doorSoundPlayed) {
                                doorSoundPlayed = true;
                                broadcastSound(players, Sound.BLOCK_WOODEN_DOOR_OPEN, 0.5f, 0.4f);
                            }

                            if (ticks == PHASE_DOOR - 5) {
                                p.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 5, 0, false, false, false));
                            }
                        }
                    }
                }

                ticks++;

                if (ticks >= PHASE_DOOR) {
                    cancel();
                    playPhase5_Enter(game, arenaData, players, originalModes, endLocations, onComplete);
                }
            }
        }.runTaskTimer(BuckshotRoulette.getInstance(), 0L, 1L);
    }

    // ========== PHASE 5: ENTER ==========
    private static void playPhase5_Enter(BuckshotGame game, ArenaData arenaData, List<BuckshotPlayer> players,
            Map<UUID, GameMode> originalModes, Map<UUID, Location> endLocations, Runnable onComplete) {

        Location roomEntry = new Location(arenaData.getWorld(),
            arenaData.getCenterX(),
            arenaData.getCenterY() + 1.6,
            arenaData.getCenterZ() + 5);
        roomEntry.setYaw(180);
        roomEntry.setPitch(0);

        Location tableView = new Location(arenaData.getWorld(),
            arenaData.getCenterX(),
            arenaData.getCenterY() + 1.3,
            arenaData.getCenterZ() + 2);
        tableView.setYaw(180);
        tableView.setPitch(10);

        new BukkitRunnable() {
            int ticks = 0;
            boolean dealerAnnounced = false;

            @Override
            public void run() {
                if (!game.isGameActive()) { cancel(); return; }

                double progress = (double) ticks / PHASE_ENTER;
                double easeProgress = easeOutCubic(progress);

                double currentZ = roomEntry.getZ() - ((roomEntry.getZ() - tableView.getZ()) * easeProgress);
                double currentPitch = roomEntry.getPitch() + (tableView.getPitch() - roomEntry.getPitch()) * easeProgress;
                float yawDrift = (float) (Math.sin(progress * Math.PI * 0.5) * 5);

                for (BuckshotPlayer bp : players) {
                    if (!bp.isBot()) {
                        Player p = Bukkit.getPlayer(bp.getUuid());
                        if (p != null) {
                            Location loc = new Location(arenaData.getWorld(),
                                roomEntry.getX(),
                                roomEntry.getY() + Math.sin(progress * Math.PI) * 0.08,
                                currentZ);
                            loc.setYaw(180 + yawDrift);
                            loc.setPitch((float) (roomEntry.getPitch() + (tableView.getPitch() - roomEntry.getPitch()) * easeProgress));
                            p.teleport(loc);

                            // Dealer muncul - broadcast ke semua
                            if (progress >= 0.6 && !dealerAnnounced) {
                                dealerAnnounced = true;
                                broadcastTitle(players, "§c§lDEALER", "\"Welcome... take a seat.\"", 10, 50, 20);
                                broadcastSound(players, Sound.BLOCK_BELL_USE, 0.4f, 0.6f);
                                broadcastSound(players, Sound.ENTITY_WARDEN_HEARTBEAT, 0.5f, 0.4f);
                            }
                        }
                    }
                }

                ticks++;

                if (ticks >= PHASE_ENTER) {
                    cancel();
                    playPhase6_Dealer(game, arenaData, players, tableView, originalModes, endLocations, onComplete);
                }
            }
        }.runTaskTimer(BuckshotRoulette.getInstance(), 0L, 1L);
    }

    // ========== PHASE 6: DEALER ==========
    private static void playPhase6_Dealer(BuckshotGame game, ArenaData arenaData, List<BuckshotPlayer> players,
            Location tableView, Map<UUID, GameMode> originalModes, Map<UUID, Location> endLocations, Runnable onComplete) {

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!game.isGameActive()) { cancel(); return; }

                double progress = (double) ticks / PHASE_DEALER;

                for (BuckshotPlayer bp : players) {
                    if (!bp.isBot()) {
                        Player p = Bukkit.getPlayer(bp.getUuid());
                        if (p != null) {
                            Location loc = tableView.clone();
                            float yawTrack = (float) (180 + Math.sin(progress * Math.PI) * 8);
                            float pitchTrack = (float) (10 - progress * 10);
                            loc.setYaw(yawTrack);
                            loc.setPitch(pitchTrack);

                            if (ticks % 8 == 0) {
                                loc.setX(loc.getX() + (Math.random() - 0.5) * 0.015);
                            }

                            p.teleport(loc);

                            // Heartbeat jarang
                            if (ticks == 30) {
                                p.playSound(p.getLocation(), Sound.ENTITY_WARDEN_HEARTBEAT, 0.4f, 0.6f);
                            }
                        }
                    }
                }

                ticks++;

                if (ticks >= PHASE_DEALER) {
                    cancel();
                    playPhase7_Table(game, arenaData, players, originalModes, endLocations, onComplete);
                }
            }
        }.runTaskTimer(BuckshotRoulette.getInstance(), 0L, 1L);
    }

    // ========== PHASE 7: TABLE ==========
    private static void playPhase7_Table(BuckshotGame game, ArenaData arenaData, List<BuckshotPlayer> players,
            Map<UUID, GameMode> originalModes, Map<UUID, Location> endLocations, Runnable onComplete) {

        Location lookDown = new Location(arenaData.getWorld(),
            arenaData.getCenterX(),
            arenaData.getCenterY() + 1.3,
            arenaData.getCenterZ() + 1);
        lookDown.setYaw(180);
        lookDown.setPitch(15);

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!game.isGameActive()) { cancel(); return; }

                double progress = (double) ticks / PHASE_TABLE;

                for (BuckshotPlayer bp : players) {
                    if (!bp.isBot()) {
                        Player p = Bukkit.getPlayer(bp.getUuid());
                        if (p != null) {
                            Location loc = lookDown.clone();
                            float pitchLook = (float) (5 + progress * 25);
                            loc.setPitch(pitchLook);
                            loc.setYaw(180f + (float) Math.sin(ticks * 0.05) * 1.5f);

                            if (ticks % 4 == 0) {
                                loc.setX(loc.getX() + (Math.random() - 0.5) * 0.02 * (1 + progress));
                            }

                            p.teleport(loc);
                        }
                    }
                }

                ticks++;

                if (ticks >= PHASE_TABLE) {
                    cancel();
                    playPhase8_Sit(game, arenaData, players, lookDown, originalModes, endLocations, onComplete);
                }
            }
        }.runTaskTimer(BuckshotRoulette.getInstance(), 0L, 1L);
    }

    // ========== PHASE 8: SIT ==========
    private static void playPhase8_Sit(BuckshotGame game, ArenaData arenaData, List<BuckshotPlayer> players,
            Location lookDown, Map<UUID, GameMode> originalModes, Map<UUID, Location> endLocations, Runnable onComplete) {

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!game.isGameActive()) { cancel(); return; }

                double progress = (double) ticks / PHASE_SIT;

                for (BuckshotPlayer bp : players) {
                    if (!bp.isBot()) {
                        Player p = Bukkit.getPlayer(bp.getUuid());
                        if (p != null && endLocations.containsKey(p.getUniqueId())) {
                            Location seatLoc = endLocations.get(p.getUniqueId());

                            if (ticks == 0) {
                                // Sit down - broadcast ke semua
                                broadcastTitle(players, "", "§cSign the waiver...", 5, 40, 15);
                                broadcastSound(players, Sound.BLOCK_WOODEN_TRAPDOOR_CLOSE, 0.4f, 0.6f);
                            }

                            if (ticks == PHASE_SIT - 5) {
                                // Remove effects and set game mode to SURVIVAL
                                p.removePotionEffect(PotionEffectType.DARKNESS);
                                p.removePotionEffect(PotionEffectType.BLINDNESS);
                                p.setGameMode(GameMode.SURVIVAL);
                                p.teleport(seatLoc);
                                p.playSound(seatLoc, Sound.ENTITY_WARDEN_HEARTBEAT, 0.4f, 0.5f);
                            }
                        }
                    }
                }

                ticks++;

                if (ticks >= PHASE_SIT) {
                    cancel();
                    if (onComplete != null) {
                        Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), onComplete, 20L);
                    }
                }
            }
        }.runTaskTimer(BuckshotRoulette.getInstance(), 0L, 1L);
    }

    // ========== HELPER METHODS ==========

    // Broadcast title ke SEMUA player (bukan cuma host)
    private static void broadcastTitle(List<BuckshotPlayer> players, String title, String subtitle, int fadeIn, int stay, int fadeOut) {
        for (BuckshotPlayer bp : players) {
            if (!bp.isBot()) {
                Player p = Bukkit.getPlayer(bp.getUuid());
                if (p != null) {
                    p.sendTitle(title, subtitle, fadeIn, stay, fadeOut);
                }
            }
        }
    }

    // Broadcast sound ke SEMUA player
    private static void broadcastSound(List<BuckshotPlayer> players, Sound sound, float volume, float pitch) {
        for (BuckshotPlayer bp : players) {
            if (!bp.isBot()) {
                Player p = Bukkit.getPlayer(bp.getUuid());
                if (p != null) {
                    p.playSound(p.getLocation(), sound, volume, pitch);
                }
            }
        }
    }

    // ========== OUTRO CUTSCENE ==========
    public static void playOutroCutscene(BuckshotGame game, ArenaData arenaData, boolean playerWon, Runnable onComplete) {
        if (arenaData == null || arenaData.getWorld() == null) {
            if (onComplete != null) onComplete.run();
            return;
        }

        List<BuckshotPlayer> players = game.getPlayers();
        Map<UUID, Location> startLocations = new HashMap<>();

        for (BuckshotPlayer bp : players) {
            if (!bp.isBot()) {
                Player p = Bukkit.getPlayer(bp.getUuid());
                if (p != null) {
                    startLocations.put(p.getUniqueId(), p.getLocation().clone());
                    p.setGameMode(GameMode.SPECTATOR);
                    // Reduced darkness for outro
                    p.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 150, 1, false, false, false));
                    p.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, 150, 0, false, false, false));

                    if (playerWon) {
                        p.sendTitle("§a§lYOU SURVIVED", "§7The money is yours...", 10, 100, 30);
                    } else {
                        p.sendTitle("§4§lGAME OVER", "§7Better luck next time...", 10, 100, 30);
                    }
                }
            }
        }

        new BukkitRunnable() {
            int ticks = 0;
            final int duration = 100;

            @Override
            public void run() {
                if (!game.isGameActive() || ticks >= duration) {
                    cancel();
                    for (BuckshotPlayer bp : players) {
                        if (!bp.isBot()) {
                            Player p = Bukkit.getPlayer(bp.getUuid());
                            if (p != null) {
                                // Reduced final blackout
                                p.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 40, 1, false, false, false));
                            }
                        }
                    }
                    Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
                        if (onComplete != null) onComplete.run();
                    }, 40L);
                    return;
                }

                double progress = (double) ticks / duration;

                for (BuckshotPlayer bp : players) {
                    if (!bp.isBot()) {
                        Player p = Bukkit.getPlayer(bp.getUuid());
                        if (p != null && startLocations.containsKey(p.getUniqueId())) {
                            Location startLoc = startLocations.get(p.getUniqueId());

                            if (playerWon) {
                                double walkZ = startLoc.getZ() - progress * 5;
                                Location loc = startLoc.clone();
                                loc.setZ(walkZ);
                                loc.setPitch((float) (10 - progress * 10));
                                loc.setYaw(180 + (float) Math.sin(ticks * 0.05) * 3);
                                p.teleport(loc);
                            } else {
                                Location loc = startLoc.clone();
                                if (progress < 0.4) {
                                    loc.setPitch((float) (startLoc.getPitch() + progress * 60));
                                } else {
                                    loc.setPitch(85);
                                }
                                p.teleport(loc);
                            }
                        }
                    }
                }
                ticks++;
            }
        }.runTaskTimer(BuckshotRoulette.getInstance(), 0L, 1L);
    }

    // ========== EASING FUNCTIONS ==========
    private static double easeInOutCubic(double t) {
        return t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2;
    }

    private static double easeOutCubic(double t) {
        return 1 - Math.pow(1 - t, 3);
    }

    private static double easeInOutQuad(double t) {
        return t < 0.5 ? 2 * t * t : 1 - Math.pow(-2 * t + 2, 2) / 2;
    }

    private static double easeInQuad(double t) {
        return t * t;
    }

    private static double easeOutQuad(double t) {
        return 1 - (1 - t) * (1 - t);
    }
}
