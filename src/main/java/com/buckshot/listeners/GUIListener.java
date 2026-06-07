package com.buckshot.listeners;

import com.buckshot.BuckshotRoulette;
import com.buckshot.game.BuckshotGame;
import com.buckshot.game.BuckshotPlayer;
import com.buckshot.gui.TargetGUI;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

public class GUIListener implements Listener {

    private final BuckshotRoulette plugin;

    public GUIListener(BuckshotRoulette plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        // Null safety check
        if (BuckshotRoulette.getInstance() == null) return;

        String title = event.getView().getTitle();

        // Handle Target Selection GUI
        if (title.equals(TargetGUI.TARGET_GUI_TITLE)) {
            event.setCancelled(true);
            if (event.getClickedInventory() == event.getView().getTopInventory()) {
                handleTargetSelection(player, event);
            }
            return;
        }

        // Handle Handcuff Selection GUI
        if (title.equals(TargetGUI.HANDCUFF_GUI_TITLE)) {
            event.setCancelled(true);
            if (event.getClickedInventory() == event.getView().getTopInventory()) {
                handleHandcuffSelection(player, event);
            }
            return;
        }

        // Handle Adrenaline Target Selection GUI
        if (title.equals(TargetGUI.ADRENALINE_TARGET_GUI_TITLE)) {
            event.setCancelled(true);
            if (event.getClickedInventory() == event.getView().getTopInventory()) {
                handleAdrenalineTargetSelection(player, event);
            }
            return;
        }

        // Handle Adrenaline Steal Item Selection GUI
        if (title.startsWith(TargetGUI.ADRENALINE_STEAL_GUI_PREFIX)) {
            event.setCancelled(true);
            if (event.getClickedInventory() == event.getView().getTopInventory()) {
                handleAdrenalineStealSelection(player, event, title);
            }
            return;
        }

        // Block game inventory interactions
        BuckshotGame game = BuckshotRoulette.getInstance().getGameManager().getPlayerGame(player);
        if (game != null && game.isGameActive()) {
            // Block all clicks during game to prevent inventory manipulation
            event.setCancelled(true);
            
            // Also block GUI interactions if game is reloading
            if (game.isReloading()) {
                player.closeInventory();
                return;
            }
        }
    }

    @EventHandler
    public void onPlayerDropItem(org.bukkit.event.player.PlayerDropItemEvent event) {
        if (BuckshotRoulette.getInstance() == null) return;
        Player player = event.getPlayer();
        BuckshotGame game = BuckshotRoulette.getInstance().getGameManager().getPlayerGame(player);
        if (game != null && game.isGameActive()) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInventoryDrag(org.bukkit.event.inventory.InventoryDragEvent event) {
        if (BuckshotRoulette.getInstance() == null) return;
        if (event.getWhoClicked() instanceof Player player) {
            BuckshotGame game = BuckshotRoulette.getInstance().getGameManager().getPlayerGame(player);
            if (game != null && game.isGameActive()) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onPlayerSwapHandItems(org.bukkit.event.player.PlayerSwapHandItemsEvent event) {
        if (BuckshotRoulette.getInstance() == null) return;
        Player player = event.getPlayer();
        BuckshotGame game = BuckshotRoulette.getInstance().getGameManager().getPlayerGame(player);
        if (game != null && game.isGameActive()) {
            event.setCancelled(true);
        }
    }

    private void handleTargetSelection(Player player, InventoryClickEvent event) {
        if (event.getCurrentItem() == null || event.getCurrentItem().getType().name().contains("STAINED_GLASS")) {
            return;
        }

        UUID targetUuid = TargetGUI.getTargetUUIDFromSkull(event.getCurrentItem());
        if (targetUuid == null) {
            player.sendMessage("§c⚠ Target tidak ditemukan!");
            return;
        }

        BuckshotGame game = BuckshotRoulette.getInstance().getGameManager().getPlayerGame(player);
        if (game != null) {
            if (!game.isPlayerTurn(player)) {
                player.closeInventory();
                player.sendMessage("§c⚠ Bukan giliranmu!");
                return;
            }
            BuckshotPlayer targetBp = game.getBuckshotPlayer(targetUuid);
            if (targetBp == null) {
                player.sendMessage("§c⚠ Target tidak ditemukan!");
                return;
            }

            if (targetBp.getUuid().equals(player.getUniqueId())) {
                player.sendMessage("§c⚠ Kamu tidak bisa menembak dirimu sendiri dari GUI!");
                return;
            }

            player.closeInventory();
            player.sendMessage("§6🎯 Target: §c" + targetBp.getName());
            game.shootTarget(game.getBuckshotPlayer(player.getUniqueId()), targetBp);
        }
    }

    private void handleHandcuffSelection(Player player, InventoryClickEvent event) {
        if (event.getCurrentItem() == null || event.getCurrentItem().getType().name().contains("STAINED_GLASS")) {
            return;
        }

        UUID targetUuid = TargetGUI.getTargetUUIDFromSkull(event.getCurrentItem());
        if (targetUuid == null) {
            player.sendMessage("§c⚠ Target tidak ditemukan!");
            return;
        }

        BuckshotGame game = BuckshotRoulette.getInstance().getGameManager().getPlayerGame(player);
        if (game != null) {
            if (!game.isPlayerTurn(player)) {
                player.closeInventory();
                player.sendMessage("§c⚠ Bukan giliranmu!");
                return;
            }
            BuckshotPlayer targetBp = game.getBuckshotPlayer(targetUuid);
            if (targetBp == null) {
                player.sendMessage("§c⚠ Target tidak ditemukan!");
                return;
            }

            player.closeInventory();
            game.useHandcuffs(game.getBuckshotPlayer(player.getUniqueId()), targetBp);
        }
    }

    private void handleAdrenalineTargetSelection(Player player, InventoryClickEvent event) {
        if (event.getCurrentItem() == null || event.getCurrentItem().getType().name().contains("STAINED_GLASS")) {
            return;
        }

        UUID targetUuid = TargetGUI.getTargetUUIDFromSkull(event.getCurrentItem());
        if (targetUuid == null) {
            player.sendMessage("§c⚠ Target tidak ditemukan!");
            return;
        }

        BuckshotGame game = BuckshotRoulette.getInstance().getGameManager().getPlayerGame(player);
        if (game != null) {
            if (!game.isPlayerTurn(player)) {
                player.closeInventory();
                player.sendMessage("§c⚠ Bukan giliranmu!");
                return;
            }
            BuckshotPlayer targetBp = game.getBuckshotPlayer(targetUuid);
            if (targetBp == null) {
                player.sendMessage("§c⚠ Target tidak ditemukan!");
                return;
            }

            player.closeInventory();
            TargetGUI.openAdrenalineStealItemSelection(player, targetBp);
        }
    }

    private void handleAdrenalineStealSelection(Player player, InventoryClickEvent event, String title) {
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() == org.bukkit.Material.BLACK_STAINED_GLASS_PANE) {
            return;
        }

        String targetName = title.substring(TargetGUI.ADRENALINE_STEAL_GUI_PREFIX.length());
        BuckshotGame game = BuckshotRoulette.getInstance().getGameManager().getPlayerGame(player);
        if (game == null) {
            player.closeInventory();
            return;
        }

        if (!game.isPlayerTurn(player)) {
            player.closeInventory();
            player.sendMessage("§c⚠ Bukan giliranmu!");
            return;
        }

        BuckshotPlayer targetBp = null;
        for (BuckshotPlayer bp : game.getPlayers()) {
            if (bp.getName().equals(targetName)) {
                targetBp = bp;
                break;
            }
        }

        if (targetBp == null) {
            player.sendMessage("§c⚠ Target tidak ditemukan!");
            player.closeInventory();
            return;
        }

        int modelData = clickedItem.hasItemMeta() && clickedItem.getItemMeta().hasCustomModelData() ?
            clickedItem.getItemMeta().getCustomModelData() : 0;

        if (modelData >= BuckshotGame.MAGNIFYING_GLASS_MODEL_DATA && modelData <= BuckshotGame.EXPIRED_MEDICINE_MODEL_DATA) {
            BuckshotPlayer shooterBp = game.getBuckshotPlayer(player.getUniqueId());
            boolean success = false;
            
            // Try to use the item first
            switch (modelData) {
                case BuckshotGame.MAGNIFYING_GLASS_MODEL_DATA -> success = game.useMagnifyingGlass(shooterBp);
                case BuckshotGame.CIGARETTE_MODEL_DATA -> success = game.useCigarette(shooterBp);
                case BuckshotGame.BEER_MODEL_DATA -> success = game.useBeer(shooterBp);
                case BuckshotGame.HANDSAW_MODEL_DATA -> success = game.useHandsaw(shooterBp);
                case BuckshotGame.BURNER_PHONE_MODEL_DATA -> success = game.useBurnerPhone(shooterBp);
                case BuckshotGame.INVERTER_MODEL_DATA -> success = game.useInverter(shooterBp);
                case BuckshotGame.EXPIRED_MEDICINE_MODEL_DATA -> success = game.useExpiredMedicine(shooterBp);
                case BuckshotGame.ADRENALINE_MODEL_DATA -> success = game.useAdrenaline(shooterBp);
                case BuckshotGame.HANDCUFFS_MODEL_DATA -> success = game.useHandcuffs(shooterBp, targetBp);
            }
            
            if (success) {
                // If successful, consume the stolen item from target and Adrenaline from the thief
                game.consumeItemFromInventory(targetBp, modelData);
                game.consumeItemFromInventory(shooterBp, BuckshotGame.ADRENALINE_MODEL_DATA);
                
                player.closeInventory();
                player.sendMessage("§a✅ Kamu mencuri dan menggunakan " + clickedItem.getItemMeta().getDisplayName() + " §adari " + targetBp.getName() + "!");
                
                if (!targetBp.isBot()) {
                    Player targetPlayer = Bukkit.getPlayer(targetBp.getUuid());
                    if (targetPlayer != null) {
                        targetPlayer.sendMessage("§c⚠ " + player.getName() + " mencuri " + clickedItem.getItemMeta().getDisplayName() + " §cmilikmu menggunakan Adrenalin!");
                    }
                }
                game.refreshPlayerShotgun(player);
            } else {
                player.closeInventory();
                // If it fails, do nothing. The player keeps their Adrenaline.
            }
        }
    }

    private boolean isGameItem(ItemStack item) {
        if (item == null || !item.hasItemMeta() || !item.getItemMeta().hasCustomModelData()) {
            return false;
        }
        int modelData = item.getItemMeta().getCustomModelData();
        return modelData >= BuckshotGame.SHOTGUN_MODEL_DATA &&
               modelData <= BuckshotGame.EXPIRED_MEDICINE_MODEL_DATA;
    }
}