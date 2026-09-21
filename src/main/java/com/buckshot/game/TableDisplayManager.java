package com.buckshot.game;

import com.buckshot.BuckshotRoulette;
import com.buckshot.utils.ArenaBuilder.ArenaData;
import org.bukkit.*;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.EulerAngle;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class TableDisplayManager {

    private final BuckshotGame game;
    private final ArenaData arenaData;

    private ArmorStand shotgunStand;
    private ArmorStand shotgunLabel;
    private boolean spawned = false;

    private final Map<UUID, ItemDisplay> shellCasings = new ConcurrentHashMap<>();
    private BukkitTask ambientTask;

    public TableDisplayManager(BuckshotGame game, ArenaData arenaData) {
        this.game = game;
        this.arenaData = arenaData;
    }

    public void spawnShotgun() {
        if (spawned) return;
        spawned = true;

        World world = arenaData.getWorld();
        if (world == null) {
            Bukkit.getLogger().warning("[Buckshot] World is null, cannot spawn shotgun!");
            return;
        }

        // Table center position
        double centerX = arenaData.getCenterX() + 0.5;
        double centerY = arenaData.getCenterY() + 1.0;
        double centerZ = arenaData.getCenterZ() + 0.5;

        Location shotgunLoc = new Location(world, centerX, centerY, centerZ);

        Bukkit.getLogger().info("[Buckshot] Spawning shotgun at: " + centerX + ", " + centerY + ", " + centerZ);

        // Spawn armor stand for shotgun
        shotgunStand = world.spawn(shotgunLoc, ArmorStand.class);
        shotgunStand.setVisible(false);
        shotgunStand.setGravity(false);
        shotgunStand.setMarker(false);
        shotgunStand.setSmall(false);
        shotgunStand.setArms(true);
        shotgunStand.setBasePlate(false);

        // Shotgun item
        ItemStack shotgunItem = new ItemStack(Material.CROSSBOW);
        ItemMeta meta = shotgunItem.getItemMeta();
        if (meta != null) {
            meta.setCustomModelData(BuckshotGame.SHOTGUN_MODEL_DATA);
            shotgunItem.setItemMeta(meta);
        }
        shotgunStand.getEquipment().setItemInMainHand(shotgunItem);
        shotgunStand.setRightArmPose(new EulerAngle(Math.toRadians(-45), 0, 0));

        // Label above shotgun
        Location labelLoc = new Location(world, centerX, centerY + 1.5, centerZ);
        shotgunLabel = world.spawn(labelLoc, ArmorStand.class);
        shotgunLabel.setVisible(false);
        shotgunLabel.setGravity(false);
        shotgunLabel.setMarker(true);
        shotgunLabel.setSmall(true);
        shotgunLabel.setCustomName("§e§l🔫 AMBIL SHOTGUN!");
        shotgunLabel.setCustomNameVisible(true);

        Bukkit.getLogger().info("[Buckshot] Shotgun spawned successfully!");

        // Start glow effect
        startAmbientGlow();
    }

    private void startAmbientGlow() {
        if (ambientTask != null) ambientTask.cancel();

        ambientTask = new BukkitRunnable() {
            int tick = 0;
            @Override
            public void run() {
                if (shotgunStand == null || !shotgunStand.isValid()) {
                    cancel();
                    return;
                }
                tick++;
                Location loc = shotgunStand.getLocation();
                if (loc.getWorld() == null) return;

                // Glow particles around shotgun
                double offset = Math.sin(tick * 0.1) * 0.3;
                loc.getWorld().spawnParticle(Particle.END_ROD, loc.clone().add(offset, 0.3, offset), 1, 0, 0, 0, 0);

                if (tick % 10 == 0) {
                    loc.getWorld().spawnParticle(Particle.FIREWORK, loc.clone().add(0, 0.2, 0), 1, 0.1, 0.1, 0.1, 0);
                }
            }
        }.runTaskTimer(BuckshotRoulette.getInstance(), 0L, 2L);
    }

    // ========== SHOTGUN PICKUP/RETURN ==========

    // Called when player picks up shotgun from table
    public void onShotgunPickedUp() {
        if (shotgunStand != null && shotgunStand.isValid()) {
            shotgunStand.getEquipment().setItemInMainHand(null);
            Bukkit.getLogger().info("[Buckshot] Shotgun picked up from table");
        }
    }

    // Called when shotgun returns to table (after shooting)
    public void onShotgunReturned() {
        if (shotgunStand != null && shotgunStand.isValid()) {
            ItemStack shotgunItem = new ItemStack(Material.CROSSBOW);
            ItemMeta meta = shotgunItem.getItemMeta();
            if (meta != null) {
                meta.setCustomModelData(BuckshotGame.SHOTGUN_MODEL_DATA);
                shotgunItem.setItemMeta(meta);
            }
            shotgunStand.getEquipment().setItemInMainHand(shotgunItem);
            Bukkit.getLogger().info("[Buckshot] Shotgun returned to table");
        }
    }

    // Show shotgun (call after cutscene)
    public void showShotgun() {
        onShotgunReturned();
    }

    // Hide shotgun (call during cutscene)
    public void hideShotgun() {
        if (shotgunStand != null && shotgunStand.isValid()) {
            shotgunStand.getEquipment().setItemInMainHand(null);
        }
    }

    // Check if shotgun has item (visible)
    public boolean isShotgunVisible() {
        if (shotgunStand == null || !shotgunStand.isValid()) return false;
        ItemStack item = shotgunStand.getEquipment().getItemInMainHand();
        return item != null && item.getType() == Material.CROSSBOW;
    }

    // Check if entity is the shotgun
    public boolean isShotgunEntity(org.bukkit.entity.Entity entity) {
        if (entity == null || shotgunStand == null) return false;
        return entity.getUniqueId().equals(shotgunStand.getUniqueId());
    }

    // Get shotgun location for proximity check
    public Location getShotgunLocation() {
        if (shotgunStand != null && shotgunStand.isValid()) {
            return shotgunStand.getLocation();
        }
        return new Location(arenaData.getWorld(),
            arenaData.getCenterX() + 0.5,
            arenaData.getCenterY() + 1.0,
            arenaData.getCenterZ() + 0.5);
    }

    // Rotate shotgun to face a location
    public void rotateShotgunToFace(Location targetLoc) {
        if (shotgunStand == null) return;

        Location currentLoc = shotgunStand.getLocation();
        if (currentLoc.getWorld() != targetLoc.getWorld()) return;

        // Calculate direction from shotgun to target
        org.bukkit.util.Vector dir = targetLoc.toVector().subtract(currentLoc.toVector());
        dir.setY(0); // Flatten to horizontal plane
        dir.normalize();

        // Calculate yaw angle (in degrees)
        // atan2 gives angle from -PI to PI, convert to yaw
        double yawRad = Math.atan2(-dir.getX(), -dir.getZ());
        double yawDeg = Math.toDegrees(yawRad);

        final float targetYaw = (float) yawDeg;

        new BukkitRunnable() {
            int ticks = 0;
            final int duration = 15;
            float startYaw = currentLoc.getYaw();

            @Override
            public void run() {
                if (ticks >= duration || shotgunStand == null || !shotgunStand.isValid()) {
                    // Snap to final position
                    if (shotgunStand != null && shotgunStand.isValid()) {
                        Location loc = shotgunStand.getLocation().clone();
                        loc.setYaw(targetYaw);
                        shotgunStand.teleport(loc);
                    }
                    cancel();
                    return;
                }

                double progress = (double) ticks / duration;
                double eased = easeOutQuad(progress);

                // Handle yaw wrapping
                float yawDiff = targetYaw - startYaw;
                while (yawDiff > 180) yawDiff -= 360;
                while (yawDiff < -180) yawDiff += 360;

                float currentYaw = startYaw + yawDiff * (float) eased;
                Location loc = shotgunStand.getLocation().clone();
                loc.setYaw(currentYaw);
                shotgunStand.teleport(loc);

                ticks++;
            }
        }.runTaskTimer(BuckshotRoulette.getInstance(), 0L, 1L);
    }

    private double easeOutQuad(double t) {
        return 1 - (1 - t) * (1 - t);
    }

    // Play recoil animation
    public void playRecoil() {
        if (shotgunStand == null) return;

        new BukkitRunnable() {
            int ticks = 0;
            final int recoilTicks = 6;
            final int recoveryTicks = 18;

            @Override
            public void run() {
                if (ticks >= recoilTicks + recoveryTicks || shotgunStand == null || !shotgunStand.isValid()) {
                    shotgunStand.setRightArmPose(new EulerAngle(Math.toRadians(-45), 0, 0));
                    cancel();
                    return;
                }

                if (ticks < recoilTicks) {
                    double progress = (double) ticks / recoilTicks;
                    double kick = Math.sin(progress * Math.PI / 2);
                    double recoilAngle = -45 + kick * 30;
                    shotgunStand.setRightArmPose(new EulerAngle(Math.toRadians(recoilAngle), 0, 0));
                } else {
                    int recoverTicks = ticks - recoilTicks;
                    double progress = (double) recoverTicks / recoveryTicks;
                    double recovery = 1 - Math.pow(1 - progress, 2);
                    double recoilAngle = -45 + 30 * (1 - recovery);
                    shotgunStand.setRightArmPose(new EulerAngle(Math.toRadians(recoilAngle), 0, 0));
                }

                ticks++;
            }
        }.runTaskTimer(BuckshotRoulette.getInstance(), 0L, 1L);
    }

    // Play gunfire effect (bullet comes out from shotgun)
    public void playGunfireEffect(boolean isLive) {
        if (shotgunStand == null) return;

        World world = shotgunStand.getWorld();
        Location loc = shotgunStand.getLocation();
        if (world == null) return;

        // Flash at barrel position (in front of shotgun)
        world.spawnParticle(Particle.FLASH, loc.clone().add(0, 0.5, -0.8), 3, 0, 0, 0, 0);

        if (isLive) {
            // Big explosion in front of shotgun
            world.spawnParticle(Particle.EXPLOSION, loc.clone().add(0, 0.5, -1.2), 2);
            world.spawnParticle(Particle.LAVA, loc.clone().add(0, 0.5, -1.2), 25, 0.6, 0.6, 0.6, 0.05);
            world.spawnParticle(Particle.FLAME, loc.clone().add(0, 0.5, -1.2), 35, 0.7, 0.7, 0.7, 0.05);
            world.spawnParticle(Particle.ASH, loc.clone().add(0, 0.4, -1.2), 45, 0.8, 0.8, 0.8, 0.03);
            world.spawnParticle(Particle.SMOKE, loc.clone().add(0, 0.6, -1.2), 20, 0.5, 0.5, 0.5, 0.04);
            world.playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 0.8f, 0.5f);
        } else {
            // Smoke puff in front of shotgun
            world.spawnParticle(Particle.CLOUD, loc.clone().add(0, 0.5, -1.2), 35, 0.7, 0.7, 0.7, 0.05);
            world.spawnParticle(Particle.SMOKE, loc.clone().add(0, 0.6, -1.2), 25, 0.6, 0.6, 0.6, 0.04);
            world.playSound(loc, Sound.BLOCK_WOODEN_BUTTON_CLICK_ON, 0.6f, 2.0f);
        }
    }

    // Show bullet on table (HIGH UP in front of shotgun, clearly visible)
    public void showBulletOnTable(boolean isLive) {
        if (shotgunStand == null) return;

        World world = shotgunStand.getWorld();
        Location loc = shotgunStand.getLocation();
        if (world == null) return;

        Material bulletMat = isLive ? Material.RED_CANDLE : Material.LIGHT_BLUE_CANDLE;

        // Spawn bullet HIGH UP and in front of shotgun (not covered by it)
        // Y offset: +1.8 (head height), Z offset: -1.2 (in front)
        Location bulletLoc = new Location(world, loc.getX(), loc.getY() + 1.8, loc.getZ() - 1.2);
        ItemDisplay bullet = world.spawn(bulletLoc, ItemDisplay.class);
        bullet.setItemStack(new ItemStack(bulletMat));
        bullet.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.GROUND);
        bullet.setBillboard(org.bukkit.entity.Display.Billboard.CENTER);
        shellCasings.put(bullet.getUniqueId(), bullet);

        final Location startLoc = bulletLoc.clone();

        new BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (ticks >= 60 || bullet == null || !bullet.isValid()) {
                    if (bullet != null && bullet.isValid()) bullet.remove();
                    shellCasings.remove(bullet.getUniqueId());
                    cancel();
                    return;
                }
                // Float animation
                double floatY = Math.sin(ticks * 0.15) * 0.15;
                Location floatLoc = startLoc.clone();
                floatLoc.setY(startLoc.getY() + floatY);
                bullet.teleport(floatLoc);
                ticks++;
            }
        }.runTaskTimer(BuckshotRoulette.getInstance(), 1L, 1L);
    }

    // Cleanup
    public ArmorStand getShotgunDisplay() {
        return shotgunStand;
    }

    public void cleanup() {
        if (ambientTask != null) {
            ambientTask.cancel();
            ambientTask = null;
        }
        if (shotgunStand != null && shotgunStand.isValid()) {
            shotgunStand.remove();
            shotgunStand = null;
        }
        if (shotgunLabel != null && shotgunLabel.isValid()) {
            shotgunLabel.remove();
            shotgunLabel = null;
        }
        for (ItemDisplay shell : shellCasings.values()) {
            if (shell != null && shell.isValid()) shell.remove();
        }
        shellCasings.clear();
    }
}
