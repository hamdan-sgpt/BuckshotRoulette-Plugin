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

        String title = event.getView().getTitle();

        // Handle Target Selection GUI
        if (title.equals(TargetGUI.TARGET_GUI_TITLE)) {
            event.setCancelled(true);
            handleTargetSelection(player, event);
            return;
        }

        // Handle Handcuff Selection GUI
        if (title.equals(TargetGUI.HANDCUFF_GUI_TITLE)) {
            event.setCancelled(true);
            handleHandcuffSelection(player, event);
            return;
        }

        // Handle Adrenaline Target Selection GUI
        if (title.equals(TargetGUI.ADRENALINE_TARGET_GUI_TITLE)) {
            event.setCancelled(true);
            handleAdrenalineTargetSelection(player, event);
            return;
        }

        // Handle Adrenaline Steal Item Selection GUI
        if (title.startsWith(TargetGUI.ADRENALINE_STEAL_GUI_PREFIX)) {
            event.setCancelled(true);
            handleAdrenalineStealSelection(player, event, title);
            return;
        }

        // Block game inventory interactions
        BuckshotGame game = BuckshotRoulette.getInstance().getGameManager().getPlayerGame(player);
        if (game != null && game.isGameActive()) {
            // Block all clicks during game to prevent inventory manipulation
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlayerDropItem(org.bukkit.event.player.PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        BuckshotGame game = BuckshotRoulette.getInstance().getGameManager().getPlayerGame(player);
        if (game != null && game.isGameActive()) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInventoryDrag(org.bukkit.event.inventory.InventoryDragEvent event) {
        if (event.getWhoClicked() instanceof Player player) {
            BuckshotGame game = BuckshotRoulette.getInstance().getGameManager().getPlayerGame(player);
            if (game != null && game.isGameActive()) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onPlayerSwapHandItems(org.bukkit.event.player.PlayerSwapHandItemsEvent event) {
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
            game.consumeItemFromInventory(targetBp, modelData);
            game.consumeItemFromInventory(game.getBuckshotPlayer(player.getUniqueId()), BuckshotGame.ADRENALINE_MODEL_DATA);

            player.closeInventory();
            player.sendMessage("§a✅ Kamu mencuri dan menggunakan " + clickedItem.getItemMeta().getDisplayName() + " §adari " + targetBp.getName() + "!");
            
            if (!targetBp.isBot()) {
                Player targetPlayer = Bukkit.getPlayer(targetBp.getUuid());
                if (targetPlayer != null) {
                    targetPlayer.sendMessage("§c⚠ " + player.getName() + " mencuri " + clickedItem.getItemMeta().getDisplayName() + " §cmilikmu menggunakan Adrenalin!");
                }
            }

            BuckshotPlayer shooterBp = game.getBuckshotPlayer(player.getUniqueId());
            switch (modelData) {
                case BuckshotGame.MAGNIFYING_GLASS_MODEL_DATA -> game.useMagnifyingGlass(shooterBp);
                case BuckshotGame.CIGARETTE_MODEL_DATA -> game.useCigarette(shooterBp);
                case BuckshotGame.BEER_MODEL_DATA -> game.useBeer(shooterBp);
                case BuckshotGame.HANDSAW_MODEL_DATA -> game.useHandsaw(shooterBp);
                case BuckshotGame.BURNER_PHONE_MODEL_DATA -> game.useBurnerPhone(shooterBp);
                case BuckshotGame.INVERTER_MODEL_DATA -> game.useInverter(shooterBp);
                case BuckshotGame.EXPIRED_MEDICINE_MODEL_DATA -> game.useExpiredMedicine(shooterBp);
                case BuckshotGame.ADRENALINE_MODEL_DATA -> game.useAdrenaline(shooterBp);
                case BuckshotGame.HANDCUFFS_MODEL_DATA -> game.useHandcuffs(shooterBp, targetBp);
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