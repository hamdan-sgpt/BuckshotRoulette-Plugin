package com.buckshot.utils;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;
import java.util.List;
import com.buckshot.game.BuckshotGame;

public class ItemBuilder {

    private final ItemStack item;
    private ItemMeta meta;

    public ItemBuilder(Material material) {
        this.item = new ItemStack(material);
        this.meta = item.getItemMeta();
    }

    public ItemBuilder name(String name) {
        if (meta != null) {
            meta.setDisplayName(name);
        }
        return this;
    }

    public ItemBuilder lore(String... lore) {
        if (meta != null) {
            meta.setLore(Arrays.asList(lore));
        }
        return this;
    }

    public ItemBuilder lore(List<String> lore) {
        if (meta != null) {
            meta.setLore(lore);
        }
        return this;
    }

    public ItemBuilder modelData(int data) {
        if (meta != null) {
            meta.setCustomModelData(data);
        }
        return this;
    }

    public ItemBuilder glowing() {
        if (meta != null) {
            meta.addEnchant(Enchantment.UNBREAKING, 1, true);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        }
        return this;
    }

    public ItemBuilder unbreakable() {
        if (meta != null) {
            meta.setUnbreakable(true);
            meta.addItemFlags(ItemFlag.HIDE_UNBREAKABLE);
        }
        return this;
    }

    public ItemBuilder hideAttributes() {
        if (meta != null) {
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        }
        return this;
    }

    public ItemBuilder amount(int amount) {
        item.setAmount(amount);
        return this;
    }

    public ItemStack build() {
        if (meta != null) {
            item.setItemMeta(meta);
        }
        return item;
    }

    // ========== SHOTGUN ==========
    public static ItemStack shotgun() {
        return new ItemBuilder(Material.CROSSBOW)
            .name("§c§l🔫 SHOTGUN")
            .lore(
                "§7━━━━━━━━━━━━━━━━━━━━━",
                "§f⚫ §7Shift + Klik Kanan: §aTembak Diri",
                "§f⚪ §7Klik Kiri: §6Pilih Target",
                "§7━━━━━━━━━━━━━━━━━━━━━",
                "§8Pump-action shotgun"
            )
            .modelData(BuckshotGame.SHOTGUN_MODEL_DATA)
            .glowing()
            .unbreakable()
            .hideAttributes()
            .build();
    }

    // ========== MAGNIFYING GLASS ==========
    public static ItemStack magnifyingGlass() {
        return new ItemBuilder(Material.SPYGLASS)
            .name("§e§l🔍 Kaca Pembesar")
            .lore(
                "§7━━━━━━━━━━━━━━━━━━━━━",
                "§fLihat peluru BERIKUTNYA",
                "§7dalam shotgun",
                "§7━━━━━━━━━━━━━━━━━━━━━",
                "§8Tidak seperti kaca pembesar biasa..."
            )
            .modelData(BuckshotGame.MAGNIFYING_GLASS_MODEL_DATA)
            .glowing()
            .unbreakable()
            .build();
    }

    // ========== CIGARETTE ==========
    public static ItemStack cigarette() {
        return new ItemBuilder(Material.PAPER)
            .name("§a§l🚬 Rokok")
            .lore(
                "§7━━━━━━━━━━━━━━━━━━━━━",
                "§a+1 HP",
                "§7━━━━━━━━━━━━━━━━━━━━━",
                "§8Memperpanjang hidup..."
            )
            .modelData(BuckshotGame.CIGARETTE_MODEL_DATA)
            .glowing()
            .unbreakable()
            .build();
    }

    // ========== BEER ==========
    public static ItemStack beer() {
        return new ItemBuilder(Material.HONEY_BOTTLE)
            .name("§6§l🍺 Bir")
            .lore(
                "§7━━━━━━━━━━━━━━━━━━━━━",
                "§fEject peluru SAAT INI",
                "§7dari shotgun",
                "§7━━━━━━━━━━━━━━━━━━━━━",
                "§8Kocok dan minum..."
            )
            .modelData(BuckshotGame.BEER_MODEL_DATA)
            .glowing()
            .unbreakable()
            .build();
    }

    // ========== HANDCUFFS ==========
    public static ItemStack handcuffs() {
        return new ItemBuilder(Material.IRON_INGOT)
            .name("§e§l🔗 Borgol")
            .lore(
                "§7━━━━━━━━━━━━━━━━━━━━━",
                "§fSkip satu giliran",
                "§7target yang dipilih",
                "§7━━━━━━━━━━━━━━━━━━━━━",
                "§8Dealer approves"
            )
            .modelData(BuckshotGame.HANDCUFFS_MODEL_DATA)
            .glowing()
            .unbreakable()
            .build();
    }

    // ========== HANDSAW ==========
    public static ItemStack handsaw() {
        return new ItemBuilder(Material.IRON_AXE)
            .name("§c§l🪚 Gergaji Tangan")
            .lore(
                "§7━━━━━━━━━━━━━━━━━━━━━",
                "§cDAMAGE x2!",
                "§7Untuk tembakan berikutnya",
                "§c⚠ SANGAT BERBAHAYA!",
                "§7━━━━━━━━━━━━━━━━━━━━━",
                "§8Semakin kecil... semakin sakit"
            )
            .modelData(BuckshotGame.HANDSAW_MODEL_DATA)
            .glowing()
            .unbreakable()
            .hideAttributes()
            .build();
    }

    // ========== BURNER PHONE (Double or Nothing item) ==========
    public static ItemStack burnerPhone() {
        return new ItemBuilder(Material.BLAZE_ROD)
            .name("§b§l📱 HP Tersembunyi")
            .lore(
                "§7━━━━━━━━━━━━━━━━━━━━━",
                "§fLihat peluru di",
                "§fposisi RANDOM",
                "§7━━━━━━━━━━━━━━━━━━━━━",
                "§8Pesan misterius dari dealer..."
            )
            .modelData(BuckshotGame.BURNER_PHONE_MODEL_DATA)
            .glowing()
            .unbreakable()
            .build();
    }

    // ========== INVERTER (Double or Nothing item) ==========
    public static ItemStack inverter() {
        return new ItemBuilder(Material.DAYLIGHT_DETECTOR)
            .name("§d§l🔄 Inverter")
            .lore(
                "§7━━━━━━━━━━━━━━━━━━━━━",
                "§fInvert peluru saat ini",
                "§7LIVE ↔ BLANK",
                "§7━━━━━━━━━━━━━━━━━━━━━",
                "§8Dealer: \"Nice try...\""
            )
            .modelData(BuckshotGame.INVERTER_MODEL_DATA)
            .glowing()
            .unbreakable()
            .build();
    }

    // ========== ADRENALINE (Double or Nothing item) ==========
    public static ItemStack adrenaline() {
        return new ItemBuilder(Material.BLAZE_POWDER)
            .name("§4§l💉 Adrenalin")
            .lore(
                "§7━━━━━━━━━━━━━━━━━━━━━",
                "§fCuri dan gunakan item",
                "§fdari lawan!",
                "§7━━━━━━━━━━━━━━━━━━━━━",
                "§8Jantung mau copot..."
            )
            .modelData(BuckshotGame.ADRENALINE_MODEL_DATA)
            .glowing()
            .unbreakable()
            .build();
    }

    // ========== EXPIRED MEDICINE ==========
    public static ItemStack expiredMedicine() {
        return new ItemBuilder(Material.FERMENTED_SPIDER_EYE)
            .name("§5§l💊 Obat Kadaluarsa")
            .lore(
                "§7━━━━━━━━━━━━━━━━━━━━━",
                "§a50%: +2 HP",
                "§c50%: -1 HP",
                "§7━━━━━━━━━━━━━━━━━━━━━",
                "§8Dua sisi mata uang..."
            )
            .modelData(BuckshotGame.EXPIRED_MEDICINE_MODEL_DATA)
            .glowing()
            .unbreakable()
            .build();
    }

    // ========== JAMMER (Multiplayer only) ==========
    public static ItemStack jammer() {
        return new ItemBuilder(Material.HOPPER)
            .name("§3§l📡 Jammer")
            .lore(
                "§7━━━━━━━━━━━━━━━━━━━━━",
                "§fHapus satu peluru",
                "§fsecara RANDOM",
                "§7━━━━━━━━━━━━━━━━━━━━━",
                "§8Mengacaukan shotgun..."
            )
            .glowing()
            .unbreakable()
            .build();
    }

    // ========== REMOTE (Multiplayer only) ==========
    public static ItemStack remote() {
        return new ItemBuilder(Material.BEACON)
            .name("§c§l📺 Remote")
            .lore(
                "§7━━━━━━━━━━━━━━━━━━━━━",
                "§fAmbil peluru RANDOM",
                "§fdari shotgun",
                "§7━━━━━━━━━━━━━━━━━━━━━",
                "§8Kontrol atas takdir..."
            )
            .glowing()
            .unbreakable()
            .build();
    }

    // ========== DEFIBRILLATOR ICON ==========
    public static ItemStack defibrillator() {
        return new ItemBuilder(Material.NETHER_STAR)
            .name("§c§l⚡ Defibrilator")
            .lore(
                "§7━━━━━━━━━━━━━━━━━━━━━",
                "§fRespawn setelah mati",
                "§7(berdasarkan ronde)",
                "§7━━━━━━━━━━━━━━━━━━━━━",
                "§8Awakens the dead..."
            )
            .glowing()
            .unbreakable()
            .build();
    }
}