package com.buckshot.listeners;

import com.buckshot.BuckshotRoulette;
import com.buckshot.game.BuckshotGame;
import com.buckshot.game.BuckshotPlayer;
import com.buckshot.gui.TargetGUI;
import java.util.List;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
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

        // Handle Bot Control GUI
        if (title.startsWith(TargetGUI.BOT_CONTROL_TITLE_PREFIX)) {
            event.setCancelled(true);
            if (event.getClickedInventory() == event.getView().getTopInventory()) {
                handleBotControlClick(player, event);
            }
            return;
        }

        // Handle Bot Target Selection GUI
        if (title.startsWith(TargetGUI.BOT_TARGET_TITLE_PREFIX)) {
            event.setCancelled(true);
            if (event.getClickedInventory() == event.getView().getTopInventory()) {
                handleBotTargetClick(player, event);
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
                player.closeInventory();
                player.sendMessage("§c⚠ Kamu tidak bisa menembak dirimu sendiri dari GUI!");
                return;
            }

            // Remove shotgun from player before shooting
            InteractListener.removeShotgunFromPlayerStatic(player, game);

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

            // Consume the handcuffs item from player's hand/inventory
            int handcuffSlot = -1;
            for (int slot = 0; slot < 9; slot++) {
                if (slot == 4) continue;
                org.bukkit.inventory.ItemStack item = player.getInventory().getItem(slot);
                if (item != null && item.hasItemMeta() && item.getItemMeta().hasCustomModelData()) {
                    if (item.getItemMeta().getCustomModelData() == BuckshotGame.HANDCUFFS_MODEL_DATA) {
                        handcuffSlot = slot;
                        break;
                    }
                }
            }
            if (handcuffSlot != -1) {
                org.bukkit.inventory.ItemStack handcuffItem = player.getInventory().getItem(handcuffSlot);
                if (handcuffItem.getAmount() > 1) {
                    handcuffItem.setAmount(handcuffItem.getAmount() - 1);
                } else {
                    player.getInventory().setItem(handcuffSlot, null);
                }
            }

            player.closeInventory();
            game.useHandcuffs(game.getBuckshotPlayer(player.getUniqueId()), targetBp);
            game.refreshPlayerShotgun(player);
            player.setMetadata("item_use_cooldown", new org.bukkit.metadata.FixedMetadataValue(BuckshotRoulette.getInstance(), System.currentTimeMillis()));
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
                game.broadcastToPlayers("§8[§d💉§8] §e" + player.getName() + " §7mencuri " + clickedItem.getItemMeta().getDisplayName() + " §7dari §e" + targetBp.getName() + " §7menggunakan Adrenalin");
                game.broadcastTitleToPlayers("§d💉 " + player.getName(), "§7mencuri " + clickedItem.getItemMeta().getDisplayName() + " §7dari §e" + targetBp.getName(), 10, 40, 10);
                
                if (!targetBp.isBot()) {
                    Player targetPlayer = Bukkit.getPlayer(targetBp.getUuid());
                    if (targetPlayer != null) {
                        targetPlayer.sendMessage("§c⚠ " + player.getName() + " mencuri " + clickedItem.getItemMeta().getDisplayName() + " §cmilikmu menggunakan Adrenalin!");
                        targetPlayer.sendTitle("§c⚠️ KECURIAN!", "§f" + player.getName() + " mencuri " + clickedItem.getItemMeta().getDisplayName(), 10, 40, 10);
                        targetPlayer.playSound(targetPlayer.getLocation(), Sound.ENTITY_WITHER_SPAWN, 0.6f, 1.5f);
                    }
                }
                game.refreshPlayerShotgun(player);
                player.setMetadata("item_use_cooldown", new org.bukkit.metadata.FixedMetadataValue(BuckshotRoulette.getInstance(), System.currentTimeMillis()));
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

    private void handleBotControlClick(Player player, InventoryClickEvent event) {
        BuckshotGame game = BuckshotRoulette.getInstance().getGameManager().getPlayerGame(player);
        if (game == null || !game.isGameActive()) return;

        BuckshotPlayer bot = game.getCurrentPlayer();
        if (bot == null || !bot.isBot()) {
            player.closeInventory();
            return;
        }

        int slot = event.getSlot();
        if (slot == 11) { // Tembak Lawan
            player.closeInventory();
            List<BuckshotPlayer> opponents = game.getAlivePlayers().stream()
                .filter(bp -> !bp.getUuid().equals(bot.getUuid()))
                .collect(java.util.stream.Collectors.toList());

            if (opponents.isEmpty()) {
                player.sendMessage("§c⚠ Tidak ada lawan hidup!");
            } else if (opponents.size() == 1) {
                game.shootTarget(bot, opponents.get(0));
            } else {
                TargetGUI.openBotTargetSelection(player, bot);
            }
        } else if (slot == 15) { // Tembak Diri Sendiri
            player.closeInventory();
            game.shootSelf(bot);
        } else if (slot >= 18 && slot < 18 + bot.getBotItems().size()) {
            int itemIndex = slot - 18;
            BuckshotGame.ItemType itemType = bot.getBotItems().get(itemIndex);
            
            bot.getBotItems().remove(itemIndex);
            player.closeInventory();
            
            // Execute item use
            game.botUseItem(bot, itemType);
            
            // Reopen GUI after 35 ticks (1.75s) to allow visuals to finish
            Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
                if (game.isGameActive() && game.getCurrentPlayer() == bot) {
                    TargetGUI.openBotControlPanel(player, bot);
                }
            }, 35L);
        }
    }

    private void handleBotTargetClick(Player player, InventoryClickEvent event) {
        BuckshotGame game = BuckshotRoulette.getInstance().getGameManager().getPlayerGame(player);
        if (game == null || !game.isGameActive()) return;

        BuckshotPlayer bot = game.getCurrentPlayer();
        if (bot == null || !bot.isBot()) {
            player.closeInventory();
            return;
        }

        ItemStack clickedItem = event.getCurrentItem();
        UUID targetUuid = TargetGUI.getTargetUUIDFromSkull(clickedItem);
        if (targetUuid == null) return;

        BuckshotPlayer target = game.getBuckshotPlayer(targetUuid);
        if (target != null) {
            player.closeInventory();
            game.shootTarget(bot, target);
        }
    }
}