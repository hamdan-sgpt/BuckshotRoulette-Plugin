package com.buckshot.commands;

import com.buckshot.BuckshotRoulette;
import com.buckshot.game.BuckshotGame;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.stream.Collectors;

public class MainCommand implements CommandExecutor, TabCompleter {

    private final BuckshotRoulette plugin;

    // Pending parties
    private final java.util.Map<UUID, Party> parties;
    private final java.util.Map<UUID, UUID> partyInvites;

    public MainCommand(BuckshotRoulette plugin) {
        this.plugin = plugin;
        this.parties = new java.util.HashMap<>();
        this.partyInvites = new java.util.HashMap<>();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cCommand ini hanya untuk player!");
            return true;
        }

        if (args.length == 0) {
            sendHelp(player);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "help" -> sendHelp(player);
            case "play", "join" -> handlePlay(player, args);
            case "party" -> handleParty(player, args);
            case "start" -> handleStart(player);
            case "leave" -> handleLeave(player);
            case "stop", "forcestop" -> handleStop(player, args);
            case "status" -> handleStatus(player);
            case "info" -> sendInfo(player);
            case "testbot" -> handleTestBot(player, args);
            case "sethearts", "hearts" -> handleSetHearts(player, args);
            case "botcontrol", "bot", "controlbot" -> handleBotControl(player);
            case "control" -> handleControl(player);
            default -> player.sendMessage("§cUnknown command! Gunakan /br help");
        }

        return true;
    }

    private void sendHelp(Player player) {
        player.sendMessage("§6═══════════════════════════════════════");
        player.sendMessage("§e§l⚔ BUCKSHOT ROULETTE §7- Help Menu");
        player.sendMessage("§6═══════════════════════════════════════");
        player.sendMessage("§e/br play <jumlah_bot> §7- Main vs bot (1-9 bot)");
        player.sendMessage("§e/br play §7- Bergabung ke game (otomatis 1 bot)");
        player.sendMessage("§e/br party create §7- Buat party baru");
        player.sendMessage("§e/br party registerall §7- Undang semua pemain online");
        player.sendMessage("§e/br party invite <player> §7- Undang satu pemain");
        player.sendMessage("§e/br party accept §7- Terima undangan");
        player.sendMessage("§e/br party start §7- Mulai game (Ketua)");
        player.sendMessage("§e/br leave §7- Keluar dari game");
        player.sendMessage("§e/br stop §7- Hentikan game secara paksa");
        if (player.isOp() || player.hasPermission("buckshot.admin")) {
            player.sendMessage("§c/br stop all §7- Hentikan semua game aktif (Admin)");
        }
        player.sendMessage("§e/br status §7- Lihat status game");
        player.sendMessage("§e/br sethearts <r1> <r2> <r3> §7- Atur heart per ronde");
        player.sendMessage("§e/br botcontrol §7- Mengendalikan langkah bot (Host)");
        player.sendMessage("§e/br control §7- Buka kembali Panel Kontrol Bot");
        player.sendMessage("§6═══════════════════════════════════════");
    }

    private void handleSetHearts(Player player, String[] args) {
        if (args.length < 4) {
            player.sendMessage("§cUsage: /br sethearts <ronde1> <ronde2> <ronde3>");
            player.sendMessage("§7Contoh: /br sethearts 3 5 4");
            return;
        }

        try {
            int r1 = Integer.parseInt(args[1]);
            int r2 = Integer.parseInt(args[2]);
            int r3 = Integer.parseInt(args[3]);

            if (r1 < 1 || r1 > 10 || r2 < 1 || r2 > 10 || r3 < 1 || r3 > 10) {
                player.sendMessage("§c⚠ Jumlah heart harus di antara 1 dan 10 per ronde!");
                return;
            }

            int[] hearts = new int[]{r1, r2, r3};
            BuckshotRoulette.getInstance().getGameManager().setCustomHearts(player.getUniqueId(), hearts);
            player.sendMessage("§a✅ Berhasil mengatur heart per ronde: ");
            player.sendMessage("§7Ronde 1: §e" + r1 + " HP");
            player.sendMessage("§7Ronde 2: §e" + r2 + " HP");
            player.sendMessage("§7Ronde 3: §e" + r3 + " HP");
            player.sendMessage("§7Pengaturan ini akan diterapkan pada game berikutnya yang kamu buat.");

        } catch (NumberFormatException e) {
            player.sendMessage("§c⚠ Harap masukkan angka yang valid!");
        }
    }

    private void handleBotControl(Player player) {
        com.buckshot.game.BuckshotGame game = BuckshotRoulette.getInstance().getGameManager().getPlayerGame(player);
        if (game == null) {
            player.sendMessage("§c⚠ Kamu tidak sedang berada di dalam game!");
            return;
        }

        if (game.getHost() == null || !game.getHost().getUuid().equals(player.getUniqueId())) {
            player.sendMessage("§c⚠ Hanya pembuat game (Host) yang bisa mengaktifkan mode ini!");
            return;
        }

        game.setControlBots(!game.isControlBots());
        if (game.isControlBots()) {
            player.sendMessage("§a[⚙] Mode Kontrol Bot AKTIF! Anda akan mengendalikan setiap langkah bot saat gilirannya.");
        } else {
            player.sendMessage("§c[⚙] Mode Kontrol Bot NON-AKTIF! Bot akan bermain otomatis dengan AI.");
        }
    }

    private void handleControl(Player player) {
        com.buckshot.game.BuckshotGame game = BuckshotRoulette.getInstance().getGameManager().getPlayerGame(player);
        if (game == null) {
            player.sendMessage("§c⚠ Kamu tidak sedang berada di dalam game!");
            return;
        }

        if (game.getHost() == null || !game.getHost().getUuid().equals(player.getUniqueId())) {
            player.sendMessage("§c⚠ Hanya pembuat game (Host) yang bisa menggunakan command ini!");
            return;
        }

        com.buckshot.game.BuckshotPlayer bot = game.getCurrentPlayer();
        if (bot == null || !bot.isBot()) {
            player.sendMessage("§c⚠ Saat ini bukan giliran Bot!");
            return;
        }

        com.buckshot.gui.TargetGUI.openBotControlPanel(player, bot);
    }

    private void handleStop(Player player, String[] args) {
        if (BuckshotRoulette.getInstance() == null) {
            player.sendMessage("§c⚠ Plugin belum siap!");
            return;
        }

        // Check if player is admin/OP for special stop options
        boolean isAdmin = player.isOp() || player.hasPermission("buckshot.admin");

        if (isAdmin && args.length >= 2 && args[1].equalsIgnoreCase("all")) {
            int gameCount = BuckshotRoulette.getInstance().getGameManager().getActiveGameCount();
            if (gameCount == 0) {
                player.sendMessage("§c⚠ Tidak ada game aktif saat ini.");
                return;
            }
            BuckshotRoulette.getInstance().getGameManager().endAllGames();
            player.sendMessage("§a✅ Berhasil menghentikan semua game aktif (" + gameCount + " game).");
            return;
        }

        // Standard stop for player's own game
        BuckshotGame game = BuckshotRoulette.getInstance().getGameManager().getPlayerGame(player);
        if (game == null) {
            if (isAdmin) {
                player.sendMessage("§c⚠ Kamu tidak sedang bermain. Gunakan '/br stop all' untuk menghentikan semua game.");
            } else {
                player.sendMessage("§c⚠ Kamu tidak sedang dalam game!");
            }
            return;
        }

        game.broadcastToPlayers("§c⚠ Game dihentikan secara paksa oleh " + player.getName() + "!");
        game.endGame();
        player.sendMessage("§a✅ Game berhasil dihentikan paksa!");
    }

    private void handlePlay(Player player, String[] args) {
        if (BuckshotRoulette.getInstance() == null) {
            player.sendMessage("§c⚠ Plugin belum siap!");
            return;
        }
        if (BuckshotRoulette.getInstance().getGameManager().isPlayerInGame(player)) {
            player.sendMessage("§c⚠ Kamu sudah dalam game!");
            return;
        }

        // Check if player is in a party
        Party playerParty = getPlayerParty(player.getName());
        if (playerParty != null) {
            player.sendMessage("§e📢 Kamu di party! Gunakan /br party start untuk memulai.");
            return;
        }

        int botCount = 1;
        if (args.length >= 2) {
            try {
                botCount = Integer.parseInt(args[1]);
                if (botCount < 1) botCount = 1;
                if (botCount > 9) botCount = 9;
            } catch (NumberFormatException e) {
                botCount = 1;
            }
        }

        player.sendMessage("§a✅ Solo Test Mode vs Bot!");
        player.sendMessage("§7Kamu bermain melawan §e" + botCount + " bot§7.");
        player.sendMessage("§7Gunakan §e/br play <jumlah_bot> §7untuk mengatur jumlah bot (1-9).");

        // Create game with solo player and bots
        List<Player> players = new ArrayList<>();
        players.add(player);

        final int finalBotCount = botCount;
        Bukkit.getScheduler().runTask(plugin, () -> {
            BuckshotRoulette.getInstance().getGameManager().createGame(players, finalBotCount);
        });
    }

    private Party getPlayerParty(String playerName) {
        for (Party party : parties.values()) {
            if (party.getMembers().contains(playerName)) {
                return party;
            }
        }
        return null;
    }

    private void handleParty(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage("§cUsage: /br party <create|invite|accept|start|info>");
            return;
        }

        String partyAction = args[1].toLowerCase();

        switch (partyAction) {
            case "create" -> createParty(player);
            case "invite" -> {
                if (args.length < 3) {
                    player.sendMessage("§cUsage: /br party invite <player>");
                    return;
                }
                Player target = Bukkit.getPlayer(args[2]);
                if (target == null) {
                    player.sendMessage("§c⚠ Pemain tidak ditemukan!");
                    return;
                }
                inviteToParty(player, target);
            }
            case "accept" -> acceptInvite(player);
            case "start" -> startPartyGame(player);
            case "info" -> showPartyInfo(player);
            case "kick" -> {
                if (args.length < 3) {
                    player.sendMessage("§cUsage: /br party kick <player>");
                    return;
                }
                kickFromParty(player, args[2]);
            }
            case "leave" -> leaveParty(player);
            case "registerall" -> registerAllPlayers(player);
            default -> player.sendMessage("§cUnknown party action! Available: create, invite, accept, start, info, kick, leave, registerall");
        }
    }

    private void kickFromParty(Player kicker, String targetName) {
        UUID kickerUuid = kicker.getUniqueId();
        Party party = parties.get(kickerUuid);

        if (party == null) {
            // Check if kicker is in a party as member
            for (Party p : parties.values()) {
                if (p.getMembers().contains(kicker.getName())) {
                    party = p;
                    break;
                }
            }
        }

        if (party == null) {
            kicker.sendMessage("§c⚠ Kamu tidak ada di party!");
            return;
        }

        if (!party.getLeader().equals(kicker.getName())) {
            kicker.sendMessage("§c⚠ Hanya ketua party yang bisa kick pemain!");
            return;
        }

        if (!party.getMembers().contains(targetName)) {
            kicker.sendMessage("§c⚠ " + targetName + " tidak ada di party!");
            return;
        }

        if (targetName.equals(party.getLeader())) {
            kicker.sendMessage("§c⚠ Kamu tidak bisa kick diri sendiri!");
            return;
        }

        party.removeMember(targetName);
        kicker.sendMessage("§a✅ " + targetName + " di-kick dari party!");

        Player target = Bukkit.getPlayer(targetName);
        if (target != null) {
            target.sendMessage("§c⚠ Kamu di-kick dari party oleh " + kicker.getName());
        }
    }

    private void leaveParty(Player player) {
        for (Iterator<Map.Entry<UUID, Party>> it = parties.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<UUID, Party> entry = it.next();
            Party party = entry.getValue();

            if (party.getLeader().equals(player.getName())) {
                // Leader leaving = disband party
                player.sendMessage("§c⚠ Kamu keluar party. Party dibubarkan!");
                for (String member : party.getMembers()) {
                    if (!member.equals(player.getName())) {
                        Player m = Bukkit.getPlayer(member);
                        if (m != null) {
                            m.sendMessage("§c⚠ Party dibubarkan oleh ketua!");
                        }
                    }
                }
                it.remove();
                return;
            } else if (party.getMembers().contains(player.getName())) {
                party.removeMember(player.getName());
                player.sendMessage("§a✅ Kamu keluar dari party!");

                Player leader = Bukkit.getPlayer(party.getLeader());
                if (leader != null) {
                    leader.sendMessage("§e⚠ " + player.getName() + " keluar dari party. (" + party.getMembers().size() + "/10)");
                }
                return;
            }
        }
        player.sendMessage("§c⚠ Kamu tidak ada di party!");
    }

    private void createParty(Player player) {
        UUID uuid = player.getUniqueId();

        if (parties.containsKey(uuid)) {
            player.sendMessage("§c⚠ Kamu sudah punya party!");
            return;
        }

        Party party = new Party(uuid, player.getName());
        parties.put(uuid, party);
        player.sendMessage("§a✅ Party dibuat! Kamu adalah ketua.");
        player.sendMessage("§7Gunakan §e/br party registerall §7untuk mengundang semua pemain sekaligus!");
        player.sendMessage("§7Atau §e/br party invite <player> §7untuk mengundang satu per satu.");
        player.sendMessage("§7Party memerlukan minimal 2 pemain. Party bisa menampung hingga 10 pemain.");
    }

    private void inviteToParty(Player inviter, Player target) {
        UUID inviterUuid = inviter.getUniqueId();
        Party party = parties.get(inviterUuid);

        if (party == null) {
            inviter.sendMessage("§c⚠ Kamu tidak punya party! Buat dulu dengan /br party create");
            return;
        }

        if (!party.getLeader().equals(inviter.getName())) {
            inviter.sendMessage("§c⚠ Hanya ketua party yang bisa mengundang!");
            return;
        }

        if (party.getMembers().size() >= 10) {
            inviter.sendMessage("§c⚠ Party sudah penuh (max 10 players)!");
            return;
        }

        if (party.getMembers().contains(target.getName())) {
            inviter.sendMessage("§c⚠ " + target.getName() + " sudah ada di party!");
            return;
        }

        // Send invite
        partyInvites.put(target.getUniqueId(), inviterUuid);
        target.sendMessage("§e📨 Kamu diundang ke party oleh §c" + inviter.getName());
        target.sendMessage("§7Ketik §a/br party accept §7untuk bergabung.");
        inviter.sendMessage("§a✅ Undangan dikirim ke §c" + target.getName());

        // Auto-accept after 5 seconds if not in game (for convenience)
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (partyInvites.containsKey(target.getUniqueId()) &&
                partyInvites.get(target.getUniqueId()).equals(inviterUuid)) {
                // Still valid invite, auto-accept if player wants
                // Don't auto-accept, let player decide
            }
        }, 6000L);
    }

    private void acceptInvite(Player player) {
        UUID inviterUuid = partyInvites.remove(player.getUniqueId());

        if (inviterUuid == null) {
            player.sendMessage("§c⚠ Tidak ada undangan yang menunggu!");
            return;
        }

        Party party = parties.get(inviterUuid);
        if (party == null) {
            player.sendMessage("§c⚠ Party sudah tidak ada!");
            return;
        }

        if (party.getMembers().size() >= 10) {
            player.sendMessage("§c⚠ Party sudah penuh!");
            return;
        }

        if (BuckshotRoulette.getInstance().getGameManager().isPlayerInGame(player)) {
            player.sendMessage("§c⚠ Kamu sudah dalam game lain!");
            return;
        }

        party.addMember(player.getName());
        player.sendMessage("§a✅ Kamu bergabung dengan party!");
        showPartyInfo(player);

        // Notify party members
        Player leader = Bukkit.getPlayer(party.getLeader());
        if (leader != null) {
            leader.sendMessage("§a✅ §c" + player.getName() + " §abergabung dengan party! §7(" + party.getMembers().size() + "/10)");
        }
    }

    private void startPartyGame(Player player) {
        if (BuckshotRoulette.getInstance() == null) {
            player.sendMessage("§c⚠ Plugin belum siap!");
            return;
        }
        // Check auto-proceed config
        boolean autoProceed = BuckshotRoulette.getInstance().getConfigManager() != null &&
                              BuckshotRoulette.getInstance().getConfigManager().isAutoProceedAlwaysAllow();

        UUID uuid = player.getUniqueId();
        Party party = parties.get(uuid);

        if (party == null) {
            player.sendMessage("§c⚠ Kamu tidak punya party!");
            return;
        }

        if (!party.getLeader().equals(player.getName())) {
            player.sendMessage("§c⚠ Hanya ketua party yang bisa memulai game!");
            return;
        }

        if (party.getMembers().size() < 2) {
            player.sendMessage("§c⚠ Minimal 2 pemain untuk memulai!");
            return;
        }

        // Get all players from party
        List<Player> players = new ArrayList<>();
        for (String memberName : party.getMembers()) {
            Player member = Bukkit.getPlayer(memberName);
            if (member != null && member.isOnline()) {
                players.add(member);
            }
        }

        if (players.size() < 2) {
            player.sendMessage("§c⚠ Tidak cukup pemain online!");
            return;
        }

        // Check if all players are ready (auto-proceed)
        if (autoProceed) {
            // Auto proceed - start game immediately
            executeStartGame(party, uuid, players, player);
        } else {
            // Check if all members ready
            boolean allReady = true;
            for (String memberName : party.getMembers()) {
                Player member = Bukkit.getPlayer(memberName);
                if (member == null || !member.isOnline()) {
                    allReady = false;
                    break;
                }
            }

            if (allReady) {
                executeStartGame(party, uuid, players, player);
            } else {
                player.sendMessage("§e⚠ Tidak semua pemain online. Semua harus join dulu.");
                player.sendMessage("§7Online: §a" + players.size() + "/" + party.getMembers().size());
            }
        }
    }

    private void executeStartGame(Party party, UUID uuid, List<Player> players, Player leader) {
        // Clear party
        parties.remove(uuid);
        partyInvites.entrySet().removeIf(e -> e.getValue().equals(uuid));

        // Broadcast start message
        String startMsg = "§a═══════════════════════════════════════";
        leader.sendMessage(startMsg);
        leader.sendMessage("§6§l🎮 BUCKSHOT ROULETTE §7- Game Starting!");
        leader.sendMessage("§7Pemain: §a" + players.size());
        leader.sendMessage("§7Auto-proceed: §aENABLED");
        leader.sendMessage(startMsg);

        // Start game immediately - register players FIRST then start
        BuckshotRoulette.getInstance().getGameManager().createGame(players);
    }

    private void registerAllPlayers(Player leader) {
        UUID leaderUuid = leader.getUniqueId();
        Party party = parties.get(leaderUuid);

        if (party == null) {
            leader.sendMessage("§c⚠ Kamu tidak punya party! Buat dulu dengan /br party create");
            return;
        }

        if (!party.getLeader().equals(leader.getName())) {
            leader.sendMessage("§c⚠ Hanya ketua party yang bisa menggunakan command ini!");
            return;
        }

        if (party.getMembers().size() >= 10) {
            leader.sendMessage("§c⚠ Party sudah penuh (max 10 players)!");
            return;
        }

        int slotsAvailable = 10 - party.getMembers().size();
        List<Player> invitedPlayers = new ArrayList<>();
        List<String> skippedPlayers = new ArrayList<>();

        for (Player target : Bukkit.getOnlinePlayers()) {
            // Skip self
            if (target.equals(leader)) continue;

            // Skip if already in party
            if (party.getMembers().contains(target.getName())) continue;

            // Skip if already invited by someone else
            UUID existingInvite = partyInvites.get(target.getUniqueId());
            if (existingInvite != null && !existingInvite.equals(leaderUuid)) continue;

            // Check if party is full
            if (invitedPlayers.size() >= slotsAvailable) {
                skippedPlayers.add(target.getName() + " §7(party penuh)");
                continue;
            }

            // Send invite and add to party directly
            partyInvites.put(target.getUniqueId(), leaderUuid);
            party.addMember(target.getName());
            invitedPlayers.add(target);

            target.sendMessage("§e📨 Kamu diundang ke party oleh §c" + leader.getName());
            target.sendMessage("§7Ketik §e/br party info §7untuk melihat party.");
        }

        // Build result message
        leader.sendMessage("§a═══════════════════════════════════════");
        leader.sendMessage("§e§l📋 REGISTER ALL RESULT");
        leader.sendMessage("§a═══════════════════════════════════════");

        if (!invitedPlayers.isEmpty()) {
            leader.sendMessage("§a✅ Berhasil diundang §e" + invitedPlayers.size() + " §apemain:");
            for (Player p : invitedPlayers) {
                leader.sendMessage("§a  ✓ §f" + p.getName());
            }
        } else {
            leader.sendMessage("§e⚠ Tidak ada pemain yang bisa diundang.");
        }

        if (!skippedPlayers.isEmpty()) {
            leader.sendMessage("§7───────────────────────");
            leader.sendMessage("§c⚠ Dilewati §7(" + skippedPlayers.size() + "):");
            for (String skipped : skippedPlayers) {
                leader.sendMessage("§c  ✗ §f" + skipped);
            }
        }

        leader.sendMessage("§a═══════════════════════════════════════");
        leader.sendMessage("§7Party sekarang: §a" + party.getMembers().size() + "/10 §7anggota");
        if (party.getMembers().size() >= 2) {
            leader.sendMessage("§a✅ Siap memulai! Gunakan §e/br party start");
        } else {
            leader.sendMessage("§e⚠ Butuh minimal 2 pemain untuk memulai.");
        }
    }

    private void showPartyInfo(Player player) {
        UUID uuid = player.getUniqueId();

        // Check if player is party leader
        Party party = parties.get(uuid);
        if (party == null) {
            // Check if player is member
            for (Party p : parties.values()) {
                if (p.getMembers().contains(player.getName())) {
                    party = p;
                    break;
                }
            }
        }

        if (party == null) {
            player.sendMessage("§c⚠ Kamu tidak ada di party manapun!");
            return;
        }

        player.sendMessage("§6═══════════════════════════════════════");
        player.sendMessage("§e§l📋 PARTY INFO");
        player.sendMessage("§6═══════════════════════════════════════");
        player.sendMessage("§7Ketua: §c" + party.getLeader());
        player.sendMessage("§7Anggota: §a" + party.getMembers().size() + "/10");
        for (String member : party.getMembers()) {
            Player m = Bukkit.getPlayer(member);
            String status = (m != null && m.isOnline()) ? "§a● Online" : "§c● Offline";
            String prefix = member.equals(party.getLeader()) ? "👑 " : "  ";
            player.sendMessage(prefix + "§7" + member + " " + status);
        }
        player.sendMessage("§6═══════════════════════════════════════");
    }

    private void handleStart(Player player) {
        if (BuckshotRoulette.getInstance() == null) {
            player.sendMessage("§c⚠ Plugin belum siap!");
            return;
        }
        if (!BuckshotRoulette.getInstance().getGameManager().isPlayerInGame(player)) {
            player.sendMessage("§c⚠ Kamu tidak dalam game!");
            return;
        }

        player.sendMessage("§c⚠ Game sudah dimulai! Gunakan /br leave untuk keluar.");
    }

    private void handleLeave(Player player) {
        if (BuckshotRoulette.getInstance() == null) {
            player.sendMessage("§c⚠ Plugin belum siap!");
            return;
        }
        BuckshotGame game = BuckshotRoulette.getInstance().getGameManager().getPlayerGame(player);
        if (game == null) {
            player.sendMessage("§c⚠ Kamu tidak dalam game!");
            return;
        }

        player.sendMessage("§e🚪 Kamu keluar dari game...");
        game.removePlayer(player);
    }

    private void handleStatus(Player player) {
        if (BuckshotRoulette.getInstance() == null) {
            player.sendMessage("§c⚠ Plugin belum siap!");
            return;
        }
        BuckshotGame game = BuckshotRoulette.getInstance().getGameManager().getPlayerGame(player);
        if (game == null) {
            player.sendMessage("§c⚠ Kamu tidak dalam game!");
            return;
        }

        player.sendMessage("§6═══════════════════════════════════════");
        player.sendMessage("§e§l📊 GAME STATUS");
        player.sendMessage("§6═══════════════════════════════════════");
        player.sendMessage("§7Peluru: §c" + game.getLiveBulletCount() + " Live §f| §a" + game.getBlankBulletCount() + " Blank");
        player.sendMessage("§7Pemain hidup: §a" + game.getAlivePlayers().size() + "/" + game.getPlayers().size());
        player.sendMessage("§6═══════════════════════════════════════");
    }

    private void sendInfo(Player player) {
        player.sendMessage("§6═══════════════════════════════════════");
        player.sendMessage("§e§l🎮 BUCKSHOT ROULETTE");
        player.sendMessage("§6═══════════════════════════════════════");
        player.sendMessage("§7Versi: §a1.0.0");
        player.sendMessage("§7Platform: §aMinecraft 1.21+");
        player.sendMessage("§7Mode: §a10 Player Free-For-All");
        player.sendMessage("§6═══════════════════════════════════════");
        player.sendMessage("§7Item:");
        player.sendMessage("§e🔍 Kaca Pembesar §7- Lihat peluru berikutnya");
        player.sendMessage("§a🚬 Rokok §7- +1 HP");
        player.sendMessage("§6🍺 Bir §7- Eject peluru");
        player.sendMessage("§e🔗 Borgol §7- Skip satu giliran");
        player.sendMessage("§c🪚 Gergaji §7- Damage x2");
        player.sendMessage("§6═══════════════════════════════════════");
    }

    private void handleTestBot(Player player, String[] args) {
        player.sendMessage("§e🤖 Sistem bot sekarang sudah terintegrasi penuh!");
        player.sendMessage("§7Untuk bermain melawan bot, silakan gunakan:");
        player.sendMessage("§e  /br play <jumlah_bot>");
        player.sendMessage("§7Contoh: §e/br play 3 §7untuk bermain melawan 3 bot.");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!(sender instanceof Player)) {
            return new ArrayList<>();
        }

        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.addAll(Arrays.asList("help", "play", "party", "start", "leave", "stop", "forcestop", "status", "info", "testbot", "sethearts", "hearts", "botcontrol", "control"));
        } else if (args.length == 2 && (args[0].equalsIgnoreCase("stop") || args[0].equalsIgnoreCase("forcestop"))) {
            if (sender.isOp() || sender.hasPermission("buckshot.admin")) {
                completions.add("all");
            }
        } else if (args.length == 2 && args[0].equalsIgnoreCase("party")) {
            completions.addAll(Arrays.asList("create", "invite", "accept", "start", "info", "kick", "leave", "registerall"));
        } else if (args.length >= 2 && args.length <= 4 && (args[0].equalsIgnoreCase("sethearts") || args[0].equalsIgnoreCase("hearts"))) {
            completions.addAll(Arrays.asList("3", "4", "5", "6", "7", "8"));
        } else if (args.length == 3 && args[0].equalsIgnoreCase("party") && args[1].equalsIgnoreCase("invite")) {
            // Return online players
            Player senderPlayer = (Player) sender;
            Party party = parties.get(senderPlayer.getUniqueId());
            
            completions = Bukkit.getOnlinePlayers().stream()
                .filter(p -> p != senderPlayer) // Not self
                .filter(p -> party == null || !party.getMembers().contains(p.getName())) // Not already in party
                .filter(p -> {
                    // Not already invited by this leader
                    UUID pendingInviteLeader = partyInvites.get(p.getUniqueId());
                    return pendingInviteLeader == null || !pendingInviteLeader.equals(senderPlayer.getUniqueId());
                })
                .map(Player::getName)
                .collect(Collectors.toList());
        } else if (args.length == 3 && args[0].equalsIgnoreCase("party") && args[1].equalsIgnoreCase("kick")) {
            Player senderPlayer = (Player) sender;
            Party party = parties.get(senderPlayer.getUniqueId());
            if (party != null) {
                completions = party.getMembers().stream()
                    .filter(name -> !name.equals(senderPlayer.getName())) // Cannot kick self
                    .collect(Collectors.toList());
            }
        }

        String current = args[args.length - 1].toLowerCase();
        return completions.stream()
            .filter(s -> s.toLowerCase().startsWith(current))
            .collect(Collectors.toList());
    }

    // Inner Party class
    private static class Party {
        private final UUID leaderUuid;
        private final String leader;
        private final List<String> members;

        public Party(UUID leaderUuid, String leader) {
            this.leaderUuid = leaderUuid;
            this.leader = leader;
            this.members = new ArrayList<>();
            this.members.add(leader);
        }

        public String getLeader() { return leader; }
        public List<String> getMembers() { return members; }
        public void addMember(String name) { members.add(name); }
        public void removeMember(String name) { members.remove(name); }
    }
}