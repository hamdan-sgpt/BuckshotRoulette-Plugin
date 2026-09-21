package com.buckshot.listeners;

import com.buckshot.BuckshotRoulette;
import com.buckshot.game.BuckshotGame;
import com.buckshot.game.BuckshotPlayer;
import com.buckshot.game.TableDisplayManager;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.block.Action;
import org.bukkit.metadata.FixedMetadataValue;

public class TableShotgunListener implements Listener {

    private final BuckshotRoulette plugin;

    public TableShotgunListener(BuckshotRoulette plugin) {
        this.plugin = plugin;
    }

    // Handle direct click on shotgun entity (ArmorStand)
    @EventHandler
    public void onTableShotgunClick(PlayerInteractAtEntityEvent event) {
        Player player = event.getPlayer();

        if (!BuckshotRoulette.getInstance().getGameManager().isPlayerInGame(player)) {
            return;
        }

        BuckshotGame game = BuckshotRoulette.getInstance().getGameManager().getPlayerGame(player);
        if (game == null || !game.isGameActive()) {
            return;
        }

        TableDisplayManager tableManager = game.getTableDisplayManager();
        if (tableManager == null) {
            return;
        }

        // BLOCK: If player already has shotgun, cannot interact with table
        if (hasShotgunInHand(player)) {
            event.setCancelled(true);
            return;
        }

        // Only trigger if clicking directly on the shotgun entity
        if (tableManager.isShotgunEntity(event.getRightClicked())) {
            handleTableShotgunClick(player, game);
        }
    }

    // Handle block click near shotgun
    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        // Only right click on block
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Player player = event.getPlayer();

        if (!BuckshotRoulette.getInstance().getGameManager().isPlayerInGame(player)) {
            return;
        }

        BuckshotGame game = BuckshotRoulette.getInstance().getGameManager().getPlayerGame(player);
        if (game == null || !game.isGameActive()) {
            return;
        }

        // BLOCK: If player already has shotgun, cannot interact with table
        if (hasShotgunInHand(player)) {
            event.setCancelled(true);
            return;
        }

        // NEW: If player is holding ANY item (not empty hand), don't pickup shotgun
        // This prevents shotgun pickup when player wants to use other items
        if (hasAnyItemInHand(player)) {
            return;
        }

        TableDisplayManager tableManager = game.getTableDisplayManager();
        if (tableManager == null) {
            return;
        }

        // Check if clicking on block near shotgun
        if (event.getClickedBlock() == null) {
            return;
        }

        Location clickedLoc = event.getClickedBlock().getLocation();
        Location shotgunLoc = tableManager.getShotgunLocation();

        double distance = clickedLoc.distance(shotgunLoc);

        // Only pickup if clicking within 2 blocks of shotgun AND clicking with empty hand
        if (distance <= 2.0) {
            handleTableShotgunClick(player, game);
        }
    }

    private boolean hasShotgunInHand(Player player) {
        org.bukkit.inventory.ItemStack item = player.getInventory().getItemInMainHand();
        if (item != null && item.hasItemMeta() && item.getItemMeta().hasCustomModelData()) {
            return item.getItemMeta().getCustomModelData() == com.buckshot.game.BuckshotGame.SHOTGUN_MODEL_DATA;
        }
        // Also check slot 4
        item = player.getInventory().getItem(4);
        if (item != null && item.hasItemMeta() && item.getItemMeta().hasCustomModelData()) {
            return item.getItemMeta().getCustomModelData() == com.buckshot.game.BuckshotGame.SHOTGUN_MODEL_DATA;
        }
        return false;
    }

    // Check if player is holding ANY item (prevents shotgun pickup while using items)
    private boolean hasAnyItemInHand(Player player) {
        org.bukkit.inventory.ItemStack mainHand = player.getInventory().getItemInMainHand();
        return mainHand != null && mainHand.getType() != org.bukkit.Material.AIR;
    }

    private void handleTableShotgunClick(Player player, BuckshotGame game) {
        if (!game.isPlayerTurn(player)) {
            player.sendMessage("§c⚠ Bukan giliranmu!");
            return;
        }

        if (hasShotgunInHand(player)) {
            return;
        }

        BuckshotPlayer bp = game.getBuckshotPlayer(player.getUniqueId());
        if (bp != null && bp.isProcessingItem()) {
            player.sendMessage("§c⚠ Harap tunggu item sebelumnya selesai diproses!");
            return;
        }

        if (game.isReloading() || game.isDistributingItems()) {
            return;
        }

        // Give shotgun to player
        giveShotgunToPlayer(player, game);

        player.sendMessage("§a🔫 Kamu mengambil shotgun!");
        player.sendMessage("§7- §aKlik Kiri: §fPilih Target");
        player.sendMessage("§7- §aShift + Klik Kanan: §fTembak Diri Sendiri");
    }

    private void giveShotgunToPlayer(Player player, BuckshotGame game) {
        player.getInventory().setItem(4, null);

        org.bukkit.inventory.ItemStack shotgun = com.buckshot.utils.ItemBuilder.shotgun();
        player.getInventory().setItem(4, shotgun);
        player.getInventory().setHeldItemSlot(4);

        if (game.getTableDisplayManager() != null) {
            game.getTableDisplayManager().onShotgunPickedUp();
        }

        player.playSound(player.getLocation(), org.bukkit.Sound.ENTITY_ITEM_PICKUP, 0.5f, 1.2f);
    }
}
