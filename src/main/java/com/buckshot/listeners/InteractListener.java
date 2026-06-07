package com.buckshot.listeners;

import com.buckshot.BuckshotRoulette;
import com.buckshot.gui.TargetGUI;
import com.buckshot.game.BuckshotGame;
import com.buckshot.game.BuckshotPlayer;
import org.bukkit.Bukkit;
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

        boolean isGameItem = modelData >= BuckshotGame.SHOTGUN_MODEL_DATA && modelData <= BuckshotGame.EXPIRED_MEDICINE_MODEL_DATA;

        // Check if it's the player's turn
        if (!game.isPlayerTurn(player)) {
            if (isGameItem) {
                event.setCancelled(true);
                // Simple cooldown to prevent spam if they somehow trigger it rapidly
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
                player.sendMessage("§c⚠ Harap tunggu item sebelumnya selesai diproses!");
            }
            return;
        }

        if (isGameItem) {
            event.setCancelled(true); // Cancel default behavior for game items
        }

        switch (modelData) {
            case BuckshotGame.SHOTGUN_MODEL_DATA -> handleShotgun(event, player, game);
            case BuckshotGame.MAGNIFYING_GLASS_MODEL_DATA -> {
                if (game.useMagnifyingGlass(player)) consumeItemInHand(player);
                // CRITICAL FIX: Restore shotgun after using item
                game.refreshPlayerShotgun(player);
            }
            case BuckshotGame.CIGARETTE_MODEL_DATA -> {
                if (game.useCigarette(player)) consumeItemInHand(player);
                game.refreshPlayerShotgun(player);
            }
            case BuckshotGame.BEER_MODEL_DATA -> {
                if (game.useBeer(player)) consumeItemInHand(player);
                game.refreshPlayerShotgun(player);
            }
            case BuckshotGame.HANDCUFFS_MODEL_DATA -> {
                // Authentic: auto-target next alive player (no GUI)
                if (game.useHandcuffsAutoTarget(player)) consumeItemInHand(player);
                game.refreshPlayerShotgun(player);
            }
            case BuckshotGame.HANDSAW_MODEL_DATA -> {
                if (game.useHandsaw(player)) consumeItemInHand(player);
                game.refreshPlayerShotgun(player);
            }
            case BuckshotGame.BURNER_PHONE_MODEL_DATA -> {
                if (game.useBurnerPhone(player)) consumeItemInHand(player);
                game.refreshPlayerShotgun(player);
            }
            case BuckshotGame.INVERTER_MODEL_DATA -> {
                if (game.useInverter(player)) consumeItemInHand(player);
                game.refreshPlayerShotgun(player);
            }
            case BuckshotGame.EXPIRED_MEDICINE_MODEL_DATA -> {
                if (game.useExpiredMedicine(player)) consumeItemInHand(player);
                game.refreshPlayerShotgun(player);
            }
            case BuckshotGame.ADRENALINE_MODEL_DATA -> {
                game.useAdrenaline(player); // Handled by GUI
                game.refreshPlayerShotgun(player);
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

    private void handleShotgun(PlayerInteractEvent event, Player player, BuckshotGame game) {
        if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            // Right click = shoot self
            game.shootSelf(player);
        } else if (event.getAction() == Action.LEFT_CLICK_AIR || event.getAction() == Action.LEFT_CLICK_BLOCK) {
            // Left click = open target GUI
            TargetGUI.openTargetSelection(player);
        }
    }
}