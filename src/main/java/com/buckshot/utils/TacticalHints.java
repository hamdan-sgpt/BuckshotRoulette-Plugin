package com.buckshot.utils;

import com.buckshot.BuckshotRoulette;
import com.buckshot.game.BuckshotGame;
import com.buckshot.game.BuckshotPlayer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class TacticalHints {

    private final Map<UUID, Set<String>> shownHints;
    private final Map<UUID, Integer> gameRoundsPlayed;
    private final Random random;
    private final Map<UUID, UUID> playerGameIds; // Track which game each player is in

    // Hint categories
    private static final String CATEGORY_BASICS = "basics";
    private static final String CATEGORY_ITEMS = "items";
    private static final String CATEGORY_STRATEGY = "strategy";
    private static final String CATEGORY_DANGER = "danger";
    private static final String CATEGORY_ADVANCED = "advanced";

    public TacticalHints() {
        this.shownHints = new ConcurrentHashMap<>();
        this.gameRoundsPlayed = new ConcurrentHashMap<>();
        this.playerGameIds = new ConcurrentHashMap<>();
        this.random = new Random();
    }

    public void onGameStart(Player player, BuckshotGame game) {
        if (player == null || game == null) return;
        shownHints.put(player.getUniqueId(), new HashSet<>());
        gameRoundsPlayed.put(player.getUniqueId(), 0);
        if (game.getGameId() != null) {
            playerGameIds.put(player.getUniqueId(), game.getGameId());
        }

        // Show welcome message with tips
        sendWelcomeMessage(player);

        // Schedule initial hints
        scheduleInitialHints(player, game);
    }

    public void onRoundStart(Player player, BuckshotGame game, int round) {
        if (player == null || game == null) return;
        gameRoundsPlayed.put(player.getUniqueId(), round);

        // Round-specific tips
        switch (round) {
            case 1 -> sendRound1Tips(player);
            case 2 -> sendRound2Tips(player);
            case 3 -> sendRound3Tips(player);
        }
    }

    public void onTurnStart(Player player, BuckshotGame game) {
        if (player == null || game == null) return;
        // Send dynamic hints based on game state
        sendDynamicHints(player, game);
    }

    public void onLowHealth(Player player, BuckshotGame game) {
        if (shouldShowHint(player, "low_health_tip")) {
            sendMessage(player, "§e💡 §7Tip: HP rendah! Gunakan §aRokok §7atau §5Obat Kadaluarsa §7untuk pulih.");
            markHintShown(player, "low_health_tip");
        }
    }

    public void onHighLiveBullets(Player player, BuckshotGame game) {
        int liveBullets = game.getLiveBulletCount();
        int totalBullets = liveBullets + game.getBlankBulletCount();
        double liveRatio = (double) liveBullets / totalBullets;

        if (liveRatio >= 0.7 && shouldShowHint(player, "high_live_tip")) {
            sendMessage(player, "§c💡 §7Warning: §c" + liveBullets + "/" + totalBullets + " §7peluru LIVE! Pertimbangkan menggunakan §6Bir §7atau §dInverter§7.");
            markHintShown(player, "high_live_tip");
        }
    }

    public void onNearDeath(Player player, BuckshotGame game) {
        BuckshotPlayer bp = game.getBuckshotPlayer(player.getUniqueId());
        if (bp != null && bp.getHp() == 1 && shouldShowHint(player, "near_death_tip")) {
            sendMessage(player, "§4💡 §7Hampir mati! Jika punya §5Obat Kadaluarsa§7, mungkin worth di coba (50% +2 HP, 50% -1 HP).");
            markHintShown(player, "near_death_tip");
        }
    }

    public void onPlayerHasSaw(Player player, BuckshotGame game) {
        if (shouldShowHint(player, "saw_active_tip")) {
            sendMessage(player, "§c💡 §7Gergaji aktif! Tembakan berikutnya akan §c2x damage§7. Gunakan dengan bijak!");
            markHintShown(player, "saw_active_tip");
        }
    }

    public void onUnknownBullet(Player player, BuckshotGame game) {
        if (shouldShowHint(player, "unknown_bullet_tip")) {
            sendMessage(player, "§e💡 §7Tidak tahu peluru selanjutnya? Gunakan §e🔍Kaca Pembesar §7untuk melihat!");
            markHintShown(player, "unknown_bullet_tip");
        }
    }

    public void onTurnTimeoutWarning(Player player, int secondsLeft) {
        if (secondsLeft == 10 && shouldShowHint(player, "timeout_warning")) {
            sendMessage(player, "§c⏰ §7Waktu hampir habis! Jika tidak bertindak, kamu akan §ctembak diri sendiri§7!");
            markHintShown(player, "timeout_warning");
        }
    }

    public void onLastPlayerStanding(Player player, BuckshotGame game) {
        sendMessage(player, "§6🏆 §e§lKamu adalah survivor terakhir! §7Semoga beruntung!");
    }

    public void onAdrenalineStolenFrom(Player player, String itemName) {
        sendMessage(player, "§c⚠ §7Item §e" + itemName + " §7dicuri oleh lawan menggunakan §4Adrenalin§7!");
    }

    public void onHandcuffed(Player player) {
        sendMessage(player, "§c🔗 §7Kamu diborgol! Giliranmu akan §cdiskip§7!");
    }

    public void onInverterUsed(Player player, boolean wasLive) {
        if (wasLive) {
            sendMessage(player, "§d🔄 §7Inverter mengubah §cLIVE §7→ §aBLANK§7! Aman untuk sekarang!");
        } else {
            sendMessage(player, "§d🔄 §7Inverter mengubah §aBLANK §7→ §cLIVE§7! Hati-hati!");
        }
    }

    public void onBeerUsed(Player player, boolean wasLive) {
        if (wasLive) {
            sendMessage(player, "§6🍺 §7Bir eject §cLIVE §7peluru! §aKamu aman!");
        } else {
            sendMessage(player, "§6🍺 §7Bir eject §aBLANK §7peluru! §cLIVE §7masih di shotgun...");
        }
    }

    public void onBurnerPhoneResult(Player player, int position, boolean isLive) {
        String result = isLive ? "§cLIVE" : "§aBLANK";
        sendMessage(player, "§b📱 §7Pesan: Peluru di posisi §e#" + position + " §7adalah " + result);
    }

    public void onMagnifyingGlassResult(Player player, boolean isLive) {
        if (isLive) {
            sendMessage(player, "§e🔍 §7Peluru berikutnya: §c🔴 LIVE! §7Hati-hati!");
        } else {
            sendMessage(player, "§e🔍 §7Peluru berikutnya: §a🟢 BLANK! §7Aman!");
        }
    }

    private void sendWelcomeMessage(Player player) {
        sendMessage(player, "§6═══════════════════════════════════════");
        sendMessage(player, "§e§l🎲 BUCKSHOT ROULETTE - TIPS");
        sendMessage(player, "§6═══════════════════════════════════════");
        sendMessage(player, "§7• §f⚫ §7Shift + Klik Kanan: §aTembak Diri Sendiri");
        sendMessage(player, "§7• §f⚪ §7Klik Kiri: §6Pilih Target untuk Ditembak");
        sendMessage(player, "§7• §fPeluru §cLIVE §7= Mati, §aBLANK §7= Aman");
        sendMessage(player, "§7• §fGunakan item untuk keuntungan strategis!");
        sendMessage(player, "§6═══════════════════════════════════════");
    }

    private void sendRound1Tips(Player player) {
        sendMessage(player, "§e📋 §7RONDE 1 TIPS:");
        sendMessage(player, "§7• Tidak ada item di ronde ini - fokus pada bertahan hidup!");
        sendMessage(player, "§7• Perhatikan pola peluru yang sudah digunakan");
        sendMessage(player, "§7• HP rendah? Tembak lawan untuk tidak kehilangan giliran");
    }

    private void sendRound2Tips(Player player) {
        sendMessage(player, "§e📋 §7RONDE 2 TIPS:");
        sendMessage(player, "§7• Kamu sekarang punya §e2 item§7!");
        sendMessage(player, "§7• §e🔍Kaca Pembesar §7sangat berguna di ronde ini");
        sendMessage(player, "§7• §a🚬Rokok §7bisa memulihkan HP jika diperlukan");
    }

    private void sendRound3Tips(Player player) {
        sendMessage(player, "§c📋 §7RONDE 3 TIPS - FINAL!");
        sendMessage(player, "§7• Kamu punya §e4 item§7 - gunakan dengan bijak!");
        sendMessage(player, "§7• §c🪚Gergaji §7mengaktifkan damage x2!");
        sendMessage(player, "§7• §d🔄Inverter §7bisa mengubah nasib!");
        sendMessage(player, "§7• §4💉Adrenalin §7bisa mencuri item lawan!");
    }

    private void sendDynamicHints(Player player, BuckshotGame game) {
        if (player == null || !player.isOnline() || game == null) return;
        if (!shouldShowHint(player, "dynamic_hint")) return;

        BuckshotPlayer bp = game.getBuckshotPlayer(player.getUniqueId());
        if (bp == null) return;

        int liveBullets = game.getLiveBulletCount();
        int blankBullets = game.getBlankBulletCount();
        int totalBullets = liveBullets + blankBullets;

        // Calculate probability
        double liveProbability = totalBullets > 0 ? (double) liveBullets / totalBullets : 0;

        // Hint based on probability
        if (liveProbability >= 0.7) {
            sendMessage(player, "§c📊 Probabilitas LIVE: §c" + String.format("%.0f", liveProbability * 100) + "% §7- Sangat berbahaya!");
        } else if (liveProbability >= 0.4) {
            sendMessage(player, "§e📊 Probabilitas LIVE: §e" + String.format("%.0f", liveProbability * 100) + "% §7- Hati-hati!");
        } else {
            sendMessage(player, "§a📊 Probabilitas LIVE: §a" + String.format("%.0f", liveProbability * 100) + "% §7- Relatif aman!");
        }

        markHintShown(player, "dynamic_hint");

        // Schedule next dynamic hint
        new BukkitRunnable() {
            @Override
            public void run() {
                if (player.isOnline() && game.isPlayerTurn(player)) {
                    sendDynamicHints(player, game);
                }
            }
        }.runTaskLater(BuckshotRoulette.getInstance(), 200L);
    }

    private void scheduleInitialHints(Player player, BuckshotGame game) {
        // Hint1: After 5 seconds
        Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
            if (player.isOnline() && game.isPlayerInGame(player.getUniqueId())) {
                sendMessage(player, "§e💡 §7Gunakan §e/br status §7untuk melihat status game");
            }
        }, 100L);

        // Hint 2: After 15 seconds
        Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
            if (player.isOnline() && game.isPlayerInGame(player.getUniqueId())) {
                sendMessage(player, "§e💡 §7Tekan §aSHIFT §7saat gameplay untuk melihat item di inventory");
            }
        }, 300L);
    }

    public void sendAdvancedStrategyTips(Player player) {
        if (!shouldShowHint(player, "advanced_tips")) return;

        sendMessage(player, "§6═══════════════════════════════════════");
        sendMessage(player, "§b§l🎯 STRATEGI LANJUTAN");
        sendMessage(player, "§6═══════════════════════════════════════");
        sendMessage(player, "§7• §c🪚Gergaji §7+ §6Bir §7= Eject live, lalu tembak lawan dengan gergaji aktif");
        sendMessage(player, "§7• §d🔄Inverter §7+ §aBLANK §7= Ubah jadi LIVE, lalu tembak lawan");
        sendMessage(player, "§7• §e🔍Kaca Pembesar §7+ §dInverter §7= Cek, lalu invert jika LIVE");
        sendMessage(player, "§7• §4💉Adrenalin §7+ §cTarget Lemah §7= Curi item, lalu serang");
        sendMessage(player, "§6═══════════════════════════════════════");

        markHintShown(player, "advanced_tips");
    }

    public void sendItemCombinationTips(Player player) {
        if (!shouldShowHint(player, "combo_tips")) return;

        sendMessage(player, "§6═══════════════════════════════════════");
        sendMessage(player, "§5§l💫 KOMBINASI ITEM");
        sendMessage(player, "§6═══════════════════════════════════════");
        sendMessage(player, "§7• §e🔍 + §d🔄 §7= Cek peluru, invert jika LIVE");
        sendMessage(player, "§7• §6🍺 + §c🪚 §7= Eject, aktifkan gergaji, tembak");
        sendMessage(player, "§7• §4💉 + §a🚬 §7= Curi rokok, gunakan untuk HP");
        sendMessage(player, "§7• §b📱 + §e🔍 §7= Cek random, lalu pasti dengan kaca pembesar");
        sendMessage(player, "§6═══════════════════════════════════════");

        markHintShown(player, "combo_tips");
    }

    public void sendBulletCountingTips(Player player) {
        if (!shouldShowHint(player, "counting_tips")) return;

        sendMessage(player, "§6═══════════════════════════════════════");
        sendMessage(player, "§a§l🔢 MENGHITUNG PELURU");
        sendMessage(player, "§6═══════════════════════════════════════");
        sendMessage(player, "§7• Perhatikan peluru yang sudah digunakan");
        sendMessage(player, "§7• Jika semua BLANK terpakai, sisanya LIVE semua!");
        sendMessage(player, "§7• §6Bir §7mengurangi peluru - berguna saat sedikit");
        sendMessage(player, "§7• Hitung mundur untuk anticipate kematian");
        sendMessage(player, "§6═══════════════════════════════════════");

        markHintShown(player, "counting_tips");
    }

    public void onGameEnd(Player player) {
        if (player == null) return;
        shownHints.remove(player.getUniqueId());
        gameRoundsPlayed.remove(player.getUniqueId());
        playerGameIds.remove(player.getUniqueId());
    }

    private boolean shouldShowHint(Player player, String hintId) {
        Set<String> hints = shownHints.get(player.getUniqueId());
        return hints == null || !hints.contains(hintId);
    }

    private void markHintShown(Player player, String hintId) {
        Set<String> hints = shownHints.computeIfAbsent(player.getUniqueId(), k -> new HashSet<>());
        hints.add(hintId);
    }

    private void sendMessage(Player player, String message) {
        if (player != null && player.isOnline()) {
            player.sendMessage(message);
        }
    }

    public int getPlayerGameRounds(UUID playerId) {
        return gameRoundsPlayed.getOrDefault(playerId, 0);
    }

    public void resetPlayerHints(UUID playerId) {
        shownHints.remove(playerId);
    }
}
