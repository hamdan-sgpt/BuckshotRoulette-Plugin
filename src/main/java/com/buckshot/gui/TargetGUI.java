package com.buckshot.gui;

import com.buckshot.BuckshotRoulette;
import com.buckshot.game.BuckshotGame;
import com.buckshot.game.BuckshotPlayer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.NamespacedKey;
import org.bukkit.persistence.PersistentDataType;

import org.bukkit.inventory.meta.SkullMeta;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class TargetGUI {

    public static final String TARGET_GUI_TITLE = "§c§lPILIH TARGET";
    public static final String HANDCUFF_GUI_TITLE = "§e§lPILIH UNTUK DIBORGOL";

    public static void openTargetSelection(Player player) {
        if (player == null || BuckshotRoulette.getInstance() == null) return;
        BuckshotGame game = BuckshotRoulette.getInstance().getGameManager().getPlayerGame(player);
        if (game == null) return;

        openTargetSelectionWithShotgun(player, game);
    }

    public static void openTargetSelectionWithShotgun(Player player, BuckshotGame game) {
        if (player == null || game == null) return;

        List<BuckshotPlayer> alivePlayers = new ArrayList<>();
        for (BuckshotPlayer bp : game.getPlayers()) {
            if (bp.getHp() > 0 && !bp.getUuid().equals(player.getUniqueId())) {
                alivePlayers.add(bp);
            }
        }

        if (alivePlayers.isEmpty()) {
            player.sendMessage("§c⚠ Tidak ada pemain lain untuk ditembak!");
            return;
        }

        // Calculate size (multiples of 9, max 54)
        int size = Math.min(54, ((alivePlayers.size() / 9) + 1) * 9);

        Inventory gui = Bukkit.createInventory(null, size, TARGET_GUI_TITLE);

        int slot = 0;
        for (BuckshotPlayer bp : alivePlayers) {
            ItemStack skull = createPlayerSkull(bp);
            gui.setItem(slot, skull);
            slot++;
        }

        // Add filler for empty slots
        ItemStack filler = createFiller();
        for (int i = slot; i < size; i++) {
            gui.setItem(i, filler);
        }

        player.openInventory(gui);
    }

    public static void openHandcuffSelection(Player player) {
        if (player == null || BuckshotRoulette.getInstance() == null) return;
        BuckshotGame game = BuckshotRoulette.getInstance().getGameManager().getPlayerGame(player);
        if (game == null) return;

        List<BuckshotPlayer> otherPlayers = new ArrayList<>();
        for (BuckshotPlayer bp : game.getPlayers()) {
            if (bp.getHp() > 0 && !bp.getUuid().equals(player.getUniqueId())) {
                otherPlayers.add(bp);
            }
        }

        if (otherPlayers.isEmpty()) {
            player.sendMessage("§c⚠ Tidak ada pemain lain!");
            return;
        }

        int size = Math.min(54, ((otherPlayers.size() / 9) + 1) * 9);
        Inventory gui = Bukkit.createInventory(null, size, HANDCUFF_GUI_TITLE);

        int slot = 0;
        for (BuckshotPlayer bp : otherPlayers) {
            ItemStack skull = createHandcuffSkull(bp);
            gui.setItem(slot, skull);
            slot++;
        }

        ItemStack filler = createFiller();
        for (int i = slot; i < size; i++) {
            gui.setItem(i, filler);
        }

        player.openInventory(gui);
    }

    private static ItemStack createPlayerSkull(BuckshotPlayer bp) {
        ItemStack skull = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) skull.getItemMeta();

        String hpDisplay = "";
        int hp = bp.getHp();
        int maxHp = bp.getMaxHp();
        if (hp > 0) {
            hpDisplay = "§a❤ ".repeat(hp) + "§7❤ ".repeat(maxHp - hp);
        } else {
            hpDisplay = "§c💀 Mati";
        }

        meta.setDisplayName("§c" + bp.getName());
        meta.setLore(
            java.util.Arrays.asList(
                "§7HP: " + hpDisplay,
                "",
                "§aKlik untuk menembak!"
            )
        );

        if (!bp.isBot()) {
            Player target = Bukkit.getPlayer(bp.getUuid());
            if (target != null) {
                meta.setOwningPlayer(target);
            }
        } else {
            meta.setOwningPlayer(Bukkit.getOfflinePlayer("MHF_Steve"));
        }

        NamespacedKey key = new NamespacedKey(BuckshotRoulette.getInstance(), "target_uuid");
        meta.getPersistentDataContainer().set(key, PersistentDataType.STRING, bp.getUuid().toString());

        skull.setItemMeta(meta);
        return skull;
    }

    private static ItemStack createHandcuffSkull(BuckshotPlayer bp) {
        ItemStack skull = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) skull.getItemMeta();

        String status = bp.isHandcuffed() ? "§c(Sudah diborgol)" : "§aTersedia";
        List<String> lore = bp.isHandcuffed() ?
            Arrays.asList("§7Status: " + status, "§cSudah diborgol!") :
            Arrays.asList("§7Status: " + status, "§aKlik untuk memborgol!");

        meta.setDisplayName("§e" + bp.getName());
        meta.setLore(lore);

        if (!bp.isBot()) {
            Player target = Bukkit.getPlayer(bp.getUuid());
            if (target != null) {
                meta.setOwningPlayer(target);
            }
        } else {
            meta.setOwningPlayer(Bukkit.getOfflinePlayer("MHF_Steve"));
        }

        NamespacedKey key = new NamespacedKey(BuckshotRoulette.getInstance(), "target_uuid");
        meta.getPersistentDataContainer().set(key, PersistentDataType.STRING, bp.getUuid().toString());

        skull.setItemMeta(meta);
        return skull;
    }

    private static ItemStack createFiller() {
        ItemStack filler = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        org.bukkit.inventory.meta.ItemMeta meta = filler.getItemMeta();
        meta.setDisplayName(" ");
        filler.setItemMeta(meta);
        return filler;
    }

    public static UUID getTargetUUIDFromSkull(ItemStack item) {
        if (item == null || item.getType() != Material.PLAYER_HEAD) {
            return null;
        }
        SkullMeta meta = (SkullMeta) item.getItemMeta();
        if (meta == null) {
            return null;
        }

        NamespacedKey key = new NamespacedKey(BuckshotRoulette.getInstance(), "target_uuid");
        if (meta.getPersistentDataContainer().has(key, PersistentDataType.STRING)) {
            String uuidStr = meta.getPersistentDataContainer().get(key, PersistentDataType.STRING);
            if (uuidStr != null) {
                return UUID.fromString(uuidStr);
            }
        }

        if (meta.getOwningPlayer() != null) {
            return meta.getOwningPlayer().getUniqueId();
        }
        return null;
    }

    public static final String ADRENALINE_TARGET_GUI_TITLE = "§4§lADRENALIN: PILIH LAWAN";
    public static final String ADRENALINE_STEAL_GUI_PREFIX = "§4§lCURI DARI: ";

    public static void openAdrenalineTargetSelection(Player player) {
        if (player == null || BuckshotRoulette.getInstance() == null) return;
        BuckshotGame game = BuckshotRoulette.getInstance().getGameManager().getPlayerGame(player);
        if (game == null) return;

        List<BuckshotPlayer> otherPlayers = new ArrayList<>();
        for (BuckshotPlayer bp : game.getPlayers()) {
            if (bp.getHp() > 0 && !bp.getUuid().equals(player.getUniqueId())) {
                if (bp.isBot()) {
                    if (!bp.getBotItems().isEmpty()) {
                        otherPlayers.add(bp);
                    }
                } else {
                    Player p = Bukkit.getPlayer(bp.getUuid());
                    if (p != null && game.hasItemsToSteal(p)) {
                        otherPlayers.add(bp);
                    }
                }
            }
        }

        if (otherPlayers.isEmpty()) {
            player.sendMessage("§c⚠ Tidak ada lawan yang memiliki item untuk dicuri!");
            return;
        }

        int size = Math.min(54, ((otherPlayers.size() / 9) + 1) * 9);
        Inventory gui = Bukkit.createInventory(null, size, ADRENALINE_TARGET_GUI_TITLE);

        int slot = 0;
        for (BuckshotPlayer bp : otherPlayers) {
            ItemStack skull = createPlayerSkullForStealing(bp);
            gui.setItem(slot, skull);
            slot++;
        }

        ItemStack filler = createFiller();
        for (int i = slot; i < size; i++) {
            gui.setItem(i, filler);
        }

        player.openInventory(gui);
    }

    private static ItemStack createPlayerSkullForStealing(BuckshotPlayer bp) {
        ItemStack skull = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) skull.getItemMeta();
        meta.setDisplayName("§c" + bp.getName());
        meta.setLore(Arrays.asList("§7Klik untuk melihat dan mencuri item!"));

        if (!bp.isBot()) {
            Player target = Bukkit.getPlayer(bp.getUuid());
            if (target != null) {
                meta.setOwningPlayer(target);
            }
        } else {
            meta.setOwningPlayer(Bukkit.getOfflinePlayer("MHF_Steve"));
        }

        NamespacedKey key = new NamespacedKey(BuckshotRoulette.getInstance(), "target_uuid");
        meta.getPersistentDataContainer().set(key, PersistentDataType.STRING, bp.getUuid().toString());

        skull.setItemMeta(meta);
        return skull;
    }

    public static void openAdrenalineStealItemSelection(Player player, BuckshotPlayer target) {
        if (player == null || target == null) return;
        Inventory gui = Bukkit.createInventory(null, 9, ADRENALINE_STEAL_GUI_PREFIX + target.getName());

        if (target.isBot()) {
            int slot = 0;
            for (BuckshotGame.ItemType itemType : target.getBotItems()) {
                if (slot == 4) {
                    gui.setItem(slot, createFiller()); // Shotgun slot cannot be stolen
                    slot++;
                }
                if (slot >= 9) break;

                ItemStack item = BuckshotGame.createItemStack(itemType);
                if (item != null) {
                    gui.setItem(slot, item);
                }
                slot++;
            }
            // Fill remaining slots
            ItemStack filler = createFiller();
            for (int i = 0; i < 9; i++) {
                if (gui.getItem(i) == null) {
                    gui.setItem(i, filler);
                }
            }
        } else {
            Player targetPlayer = Bukkit.getPlayer(target.getUuid());
            if (targetPlayer != null) {
                for (int slot = 0; slot < 9; slot++) {
                    if (slot == 4) {
                        gui.setItem(slot, createFiller()); // Shotgun slot cannot be stolen
                        continue;
                    }
                    ItemStack targetItem = targetPlayer.getInventory().getItem(slot);
                    if (targetItem != null && targetItem.getType() != Material.AIR && targetItem.hasItemMeta() && targetItem.getItemMeta().hasCustomModelData()) {
                        int model = targetItem.getItemMeta().getCustomModelData();
                        if (model >= BuckshotGame.MAGNIFYING_GLASS_MODEL_DATA && model <= BuckshotGame.EXPIRED_MEDICINE_MODEL_DATA) {
                            gui.setItem(slot, targetItem.clone());
                            continue;
                        }
                    }
                    gui.setItem(slot, createFiller());
                }
            } else {
                // Fill with filler if target player is not online
                ItemStack filler = createFiller();
                for (int i = 0; i < 9; i++) {
                    gui.setItem(i, filler);
                }
            }
        }

        player.openInventory(gui);
    }

    public static final String BOT_CONTROL_TITLE_PREFIX = "§d§lKONTROL BOT: ";
    public static final String BOT_TARGET_TITLE_PREFIX = "§c§lBOT TEMBAK: ";

    public static void openBotControlPanel(Player host, BuckshotPlayer bot) {
        if (host == null || bot == null || BuckshotRoulette.getInstance() == null) return;
        
        Inventory gui = Bukkit.createInventory(null, 27, BOT_CONTROL_TITLE_PREFIX + bot.getName());
        
        // Filler
        ItemStack filler = createFiller();
        for (int i = 0; i < 27; i++) {
            gui.setItem(i, filler);
        }
        
        // Shoot Target item (Red Wool)
        ItemStack shootLawan = new ItemStack(Material.RED_WOOL);
        var metaLawan = shootLawan.getItemMeta();
        metaLawan.setDisplayName("§c§lTEMBAK LAWAN");
        metaLawan.setLore(Arrays.asList(
            "§7Pilih lawan untuk ditembak",
            "§7oleh " + bot.getName() + "."
        ));
        shootLawan.setItemMeta(metaLawan);
        gui.setItem(11, shootLawan);
        
        // Shoot Self item (Green Wool)
        ItemStack shootSelf = new ItemStack(Material.GREEN_WOOL);
        var metaSelf = shootSelf.getItemMeta();
        metaSelf.setDisplayName("§a§lTEMBAK DIRI SENDIRI");
        metaSelf.setLore(Arrays.asList(
            "§7Suruh " + bot.getName() + " menembak",
            "§7diri sendiri."
        ));
        shootSelf.setItemMeta(metaSelf);
        gui.setItem(15, shootSelf);
        
        // Bot items row (row 3: slots 18-26)
        int slot = 18;
        for (BuckshotGame.ItemType itemType : bot.getBotItems()) {
            if (slot >= 27) break;
            
            ItemStack item = BuckshotGame.createItemStack(itemType);
            if (item != null) {
                var meta = item.getItemMeta();
                if (meta != null) {
                    List<String> lore = meta.getLore();
                    if (lore == null) lore = new ArrayList<>();
                    else lore = new ArrayList<>(lore); // mutable
                    lore.add("");
                    lore.add("§eKlik untuk menyuruh bot menggunakan item ini!");
                    meta.setLore(lore);
                    item.setItemMeta(meta);
                }
                gui.setItem(slot, item);
            }
            slot++;
        }
        
        host.openInventory(gui);
    }

    public static void openBotTargetSelection(Player host, BuckshotPlayer bot) {
        if (host == null || bot == null || BuckshotRoulette.getInstance() == null) return;
        BuckshotGame game = BuckshotRoulette.getInstance().getGameManager().getPlayerGame(host);
        if (game == null) return;
        
        List<BuckshotPlayer> otherPlayers = new ArrayList<>();
        for (BuckshotPlayer bp : game.getPlayers()) {
            if (bp.getHp() > 0 && !bp.getUuid().equals(bot.getUuid())) {
                otherPlayers.add(bp);
            }
        }
        
        if (otherPlayers.isEmpty()) {
            host.sendMessage("§c⚠ Tidak ada lawan untuk ditembak!");
            return;
        }
        
        int size = Math.min(54, ((otherPlayers.size() / 9) + 1) * 9);
        Inventory gui = Bukkit.createInventory(null, size, BOT_TARGET_TITLE_PREFIX + bot.getName());
        
        int slot = 0;
        for (BuckshotPlayer bp : otherPlayers) {
            ItemStack skull = createPlayerSkull(bp); // Reuse existing head creation
            gui.setItem(slot, skull);
            slot++;
        }
        
        ItemStack filler = createFiller();
        for (int i = slot; i < size; i++) {
            gui.setItem(i, filler);
        }
        
        host.openInventory(gui);
    }
}