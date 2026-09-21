package com.buckshot.listeners;

import com.buckshot.BuckshotRoulette;
import com.buckshot.gui.TargetGUI;
import com.buckshot.game.BuckshotGame;
import com.buckshot.game.BuckshotPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public class InteractListener implements Listener {

    private final BuckshotRoulette plugin;

    public InteractListener(BuckshotRoulette plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        // Check if player is in game
        if (!BuckshotRoulette.getInstance().getGameManager().isPlayerInGame(player)) {
            return;
        }

        // Only process main hand
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        ItemStack item = event.getItem();
        if (item == null) {
            return;
        }

        BuckshotGame game = BuckshotRoulette.getInstance().getGameManager().getPlayerGame(player);
        if (game == null || !game.isGameActive()) {
            return;
        }

        int modelData = item.hasItemMeta() && item.getItemMeta().hasCustomModelData() ?
            item.getItemMeta().getCustomModelData() : 0;

        // Check for game items (including shotgun when in hand)
        boolean isGameItem = modelData >= BuckshotGame.SHOTGUN_MODEL_DATA && modelData <= BuckshotGame.EXPIRED_MEDICINE_MODEL_DATA;

        // Check if it's the player's turn
        if (!game.isPlayerTurn(player)) {
            if (isGameItem) {
                event.setCancelled(true);
                if (!player.hasMetadata("bukan_giliran_cooldown") || System.currentTimeMillis() - player.getMetadata("bukan_giliran_cooldown").get(0).asLong() > 1000) {
                    player.sendMessage("§c⚠ Bukan giliranmu!");
                    player.setMetadata("bukan_giliran_cooldown", new org.bukkit.metadata.FixedMetadataValue(BuckshotRoulette.getInstance(), System.currentTimeMillis()));
                }
            }
            return;
        }

        // Check if the player is currently processing an item
        BuckshotPlayer bp = game.getBuckshotPlayer(player.getUniqueId());
        if (bp != null && bp.isProcessingItem()) {
            if (isGameItem) {
                event.setCancelled(true);
                if (!player.hasMetadata("item_processing_msg_cooldown") || System.currentTimeMillis() - player.getMetadata("item_processing_msg_cooldown").get(0).asLong() > 1000) {
                    player.sendMessage("§c⚠ Harap tunggu item sebelumnya selesai diproses!");
                    player.setMetadata("item_processing_msg_cooldown", new org.bukkit.metadata.FixedMetadataValue(BuckshotRoulette.getInstance(), System.currentTimeMillis()));
                }
            }
            return;
        }

        // Check if the game is currently reloading bullets or distributing items
        if (game.isReloading() || game.isDistributingItems()) {
            if (isGameItem) {
                event.setCancelled(true);
            }
            return;
        }

        if (isGameItem) {
            event.setCancelled(true);
        }

        // RULE: If holding shotgun, player MUST shoot first before using items
        // This enforces: Shotgun taken → Must shoot → Shotgun returns to table → Then can use items
        if (hasShotgunInHand(player)) {
            // If trying to use item while holding shotgun - block and remind
            if (modelData != BuckshotGame.SHOTGUN_MODEL_DATA) {
                player.sendMessage("§c⚠ Kamu memegang shotgun! Tembak dulu sebelum pakai item.");
                player.sendMessage("§7- §aKlik Kiri: §fPilih Target");
                player.sendMessage("§7- §aShift + Klik Kanan: §fTembak Diri");
                event.setCancelled(true);
                return;
            }
        }

        // Only allow item usage with RIGHT click (except shotgun which handles both)
        if (modelData != BuckshotGame.SHOTGUN_MODEL_DATA &&
            event.getAction() != Action.RIGHT_CLICK_AIR &&
            event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        switch (modelData) {
            case BuckshotGame.SHOTGUN_MODEL_DATA -> handleShotgun(event, player, game);
            case BuckshotGame.MAGNIFYING_GLASS_MODEL_DATA -> {
                if (game.useMagnifyingGlass(player)) {
                    consumeItemInHand(player);
                    game.refreshPlayerShotgun(player);
                    setItemCooldown(player);
                }
            }
            case BuckshotGame.CIGARETTE_MODEL_DATA -> {
                if (game.useCigarette(player)) {
                    consumeItemInHand(player);
                    game.refreshPlayerShotgun(player);
                    setItemCooldown(player);
                }
            }
            case BuckshotGame.BEER_MODEL_DATA -> {
                if (game.useBeer(player)) {
                    consumeItemInHand(player);
                    game.refreshPlayerShotgun(player);
                    setItemCooldown(player);
                }
            }
            case BuckshotGame.HANDCUFFS_MODEL_DATA -> {
                // Open GUI to let player choose who to handcuff
                TargetGUI.openHandcuffSelection(player);
            }
            case BuckshotGame.HANDSAW_MODEL_DATA -> {
                if (game.useHandsaw(player)) {
                    consumeItemInHand(player);
                    game.refreshPlayerShotgun(player);
                    setItemCooldown(player);
                }
            }
            case BuckshotGame.BURNER_PHONE_MODEL_DATA -> {
                if (game.useBurnerPhone(player)) {
                    consumeItemInHand(player);
                    game.refreshPlayerShotgun(player);
                    setItemCooldown(player);
                }
            }
            case BuckshotGame.INVERTER_MODEL_DATA -> {
                if (game.useInverter(player)) {
                    consumeItemInHand(player);
                    game.refreshPlayerShotgun(player);
                    setItemCooldown(player);
                }
            }
            case BuckshotGame.EXPIRED_MEDICINE_MODEL_DATA -> {
                if (game.useExpiredMedicine(player)) {
                    consumeItemInHand(player);
                    game.refreshPlayerShotgun(player);
                    setItemCooldown(player);
                }
            }
            case BuckshotGame.ADRENALINE_MODEL_DATA -> {
                if (game.useAdrenaline(player)) {
                    game.refreshPlayerShotgun(player);
                    setItemCooldown(player);
                }
            }
            default -> {
                // Not a game item, allow normal behavior
                event.setCancelled(false);
            }
        }
    }

    private void consumeItemInHand(Player player) {
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item != null && item.getType() != org.bukkit.Material.AIR) {
            if (item.getAmount() > 1) {
                item.setAmount(item.getAmount() - 1);
            } else {
                player.getInventory().setItemInMainHand(null);
            }
        }
    }

    private void setItemCooldown(Player player) {
        player.setMetadata("item_use_cooldown", new org.bukkit.metadata.FixedMetadataValue(BuckshotRoulette.getInstance(), System.currentTimeMillis()));
    }

    // Check if player has shotgun in hand (main hand, off hand, or slot 4)
    private boolean hasShotgunInHand(Player player) {
        // Check main hand
        ItemStack mainHand = player.getInventory().getItemInMainHand();
        if (mainHand != null && mainHand.hasItemMeta() && mainHand.getItemMeta().hasCustomModelData()) {
            if (mainHand.getItemMeta().getCustomModelData() == BuckshotGame.SHOTGUN_MODEL_DATA) {
                return true;
            }
        }
        // Check off hand
        ItemStack offHand = player.getInventory().getItemInOffHand();
        if (offHand != null && offHand.hasItemMeta() && offHand.getItemMeta().hasCustomModelData()) {
            if (offHand.getItemMeta().getCustomModelData() == BuckshotGame.SHOTGUN_MODEL_DATA) {
                return true;
            }
        }
        // Check slot 4 (where shotgun is typically stored)
        ItemStack slot4 = player.getInventory().getItem(4);
        if (slot4 != null && slot4.hasItemMeta() && slot4.getItemMeta().hasCustomModelData()) {
            if (slot4.getItemMeta().getCustomModelData() == BuckshotGame.SHOTGUN_MODEL_DATA) {
                return true;
            }
        }
        return false;
    }

    private void handleShotgun(PlayerInteractEvent event, Player player, BuckshotGame game) {
        // Prevent spam clicks
        if (player.hasMetadata("item_use_cooldown")) {
            long lastUse = player.getMetadata("item_use_cooldown").get(0).asLong();
            if (System.currentTimeMillis() - lastUse < 300) {
                return;
            }
        }

        // Check if player is holding the shotgun (slot 4)
        ItemStack heldItem = player.getInventory().getItemInMainHand();
        if (heldItem == null || !heldItem.hasItemMeta() || !heldItem.getItemMeta().hasCustomModelData()) {
            return;
        }
        if (heldItem.getItemMeta().getCustomModelData() != BuckshotGame.SHOTGUN_MODEL_DATA) {
            return;
        }

        if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            if (player.isSneaking()) {
                // Right click + Shift = shoot self
                removeShotgunFromPlayer(player, game);
                game.shootSelf(player);
            } else {
                player.sendMessage("§e💡 §7Tekan §aShift + Klik Kanan §7untuk menembak diri sendiri!");
            }
        } else if (event.getAction() == Action.LEFT_CLICK_AIR || event.getAction() == Action.LEFT_CLICK_BLOCK) {
            // Left click = open target selection GUI
            TargetGUI.openTargetSelectionWithShotgun(player, game);
        }
    }

    private void removeShotgunFromPlayer(Player player, BuckshotGame game) {
        // Remove shotgun from player's hand
        player.getInventory().setItemInMainHand(null);

        // Return shotgun visual to table display
        if (game.getTableDisplayManager() != null) {
            game.getTableDisplayManager().onShotgunReturned();
        }

        setItemCooldown(player);
    }

    // Call this when target is selected to also remove shotgun
    public static void removeShotgunFromPlayerStatic(Player player, BuckshotGame game) {
        player.getInventory().setItemInMainHand(null);
        if (game.getTableDisplayManager() != null) {
            game.getTableDisplayManager().onShotgunReturned();
        }
        player.setMetadata("item_use_cooldown", new org.bukkit.metadata.FixedMetadataValue(BuckshotRoulette.getInstance(), System.currentTimeMillis()));
    }
}