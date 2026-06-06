package com.buckshot.game;

import com.buckshot.BuckshotRoulette;
import com.buckshot.utils.ArenaBuilder;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;
import java.util.stream.Collectors;

public class BuckshotGame {

    private final UUID gameId;
    private final List<BuckshotPlayer> players;
    private LinkedList<Boolean> bullets; // true = LIVE, false = BLANK
    private final Map<UUID, Location> originalLocations;
    private final Map<UUID, ItemStack[]> originalInventories;
    private final Map<UUID, Integer> originalHealth; // Tracks if player has inverter active
    private final Map<UUID, GameMode> originalGameModes;
    private int currentTurnIndex;
    private boolean gameActive;
    private int turnTimeLeft;
    private BukkitRunnable turnTimer;
    private List<ItemType> centerItems;
    private ArenaBuilder arenaBuilder;
    private int currentRound;
    private int maxRounds;
    private boolean isDoubleOrNothing;
    private int subRound; // tracks reloads within a round

    // Item configs - Custom Model Data
    public static final int SHOTGUN_MODEL_DATA = 10001;
    public static final int MAGNIFYING_GLASS_MODEL_DATA = 10002;
    public static final int CIGARETTE_MODEL_DATA = 10003;
    public static final int BEER_MODEL_DATA = 10004;
    public static final int HANDCUFFS_MODEL_DATA = 10005;
    public static final int HANDSAW_MODEL_DATA = 10006;
    public static final int BURNER_PHONE_MODEL_DATA = 10007;
    public static final int INVERTER_MODEL_DATA = 10008;
    public static final int ADRENALINE_MODEL_DATA = 10009;
    public static final int EXPIRED_MEDICINE_MODEL_DATA = 10010;

    public enum ItemType {
        MAGNIFYING_GLASS,
        CIGARETTE,
        BEER,
        HANDCUFFS,
        HANDSAW,
        BURNER_PHONE,
        INVERTER,
        ADRENALINE,
        EXPIRED_MEDICINE
    }

    public BuckshotGame(UUID gameId, List<Player> players) {
        this.gameId = gameId;
        this.players = new ArrayList<>();
        this.originalLocations = new HashMap<>();
        this.originalInventories = new HashMap<>();
        this.originalHealth = new HashMap<>();
        this.originalGameModes = new HashMap<>();
        this.gameActive = true;
        this.centerItems = new ArrayList<>();
        this.currentRound = 1;
        this.maxRounds = 3; // 3 rounds like the original game
        this.isDoubleOrNothing = false;
        this.subRound = 0;

        for (Player p : players) {
            originalLocations.put(p.getUniqueId(), p.getLocation().clone());
            originalInventories.put(p.getUniqueId(), p.getInventory().getContents());
            originalHealth.put(p.getUniqueId(), (int) p.getHealth());
            originalGameModes.put(p.getUniqueId(), p.getGameMode());
            BuckshotPlayer bp = new BuckshotPlayer(p.getUniqueId(), p.getName(), players.indexOf(p));
            bp.setHp(2); // Round 1: 2 HP (authentic)
            bp.setMaxHp(2);
            this.players.add(bp);

            // CRITICAL FIX: Don't clear inventory or sync health here!
            // Do it in start() after teleporting to arena
            // This prevents shotgun from disappearing before game starts
        }
    }

    public void syncPlayerHealth(Player player) {
        BuckshotPlayer bp = getBuckshotPlayer(player.getUniqueId());
        if (bp != null) {
            syncPlayerHealth(bp);
        }
    }

    public void syncPlayerHealth(BuckshotPlayer bp) {
        if (bp.isBot()) return;
        Player player = Bukkit.getPlayer(bp.getUuid());
        if (player == null) return;
        org.bukkit.attribute.AttributeInstance maxHealthAttr = player.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH);
        if (maxHealthAttr != null) {
            maxHealthAttr.setBaseValue(bp.getMaxHp() * 2);
        }
        // Avoid setting health to 0 to prevent vanilla death screen and spectator teleport bugs
        double health = bp.getHp() * 2;
        if (bp.isDead()) {
            player.setHealth(1.0);
        } else {
            player.setHealth(Math.max(1.0, Math.min(health, bp.getMaxHp() * 2)));
        }
    }

    public void addBot(String name) {
        UUID botUuid = UUID.randomUUID();
        int seatIndex = this.players.size();
        BuckshotPlayer bot = new BuckshotPlayer(botUuid, name, seatIndex, true);
        // Set round 1 HP (same as human players)
        bot.setHp(2);
        bot.setMaxHp(2);
        this.players.add(bot);
    }

    public Location getPlayerLocation(BuckshotPlayer bp) {
        if (!bp.isBot()) {
            Player p = Bukkit.getPlayer(bp.getUuid());
            if (p != null) {
                return p.getLocation();
            }
        }
        if (arenaBuilder != null) {
            var data = arenaBuilder.getArenaData(gameId);
            if (data != null) {
                int radius = 12;
                double angle = Math.toRadians(bp.getSeatIndex() * (360.0 / Math.max(players.size(), 1)));
                int seatX = data.getCenterX() + (int) (Math.cos(angle) * radius);
                int seatZ = data.getCenterZ() + (int) (Math.sin(angle) * radius);
                return new Location(data.getWorld(), seatX + 0.5, data.getCenterY() + 1.5, seatZ + 0.5);
            }
        }
        return null;
    }

    private void distributeItemsToPlayers() {
        // Authentic Buckshot Roulette: Items per round
        // Round 1: 0 items, Round 2: 2 items, Round 3: 4 items
        int itemsPerPlayer;
        switch (currentRound) {
            case 1: itemsPerPlayer = 0; break;
            case 2: itemsPerPlayer = 2; break;
            case 3: itemsPerPlayer = 4; break;
            default: itemsPerPlayer = 4; break;
        }

        if (itemsPerPlayer == 0) return; // Round 1: no items

        for (BuckshotPlayer bp : getAlivePlayers()) {
            // Check how many item slots are available (max 8 total: slots 0-3 and 5-8)
            int currentItemCount = countPlayerItems(bp);
            int canGive = Math.min(itemsPerPlayer, 8 - currentItemCount);

            for (int i = 0; i < canGive; i++) {
                ItemType itemType = getRandomItemType();
                if (bp.isBot()) {
                    if (bp.getBotItems().size() < 8) {
                        bp.getBotItems().add(itemType);
                    }
                } else {
                    Player p = Bukkit.getPlayer(bp.getUuid());
                    if (p != null) {
                        givePlayerItem(p, itemType);
                    }
                }
            }
        }
    }

    private int countPlayerItems(BuckshotPlayer bp) {
        if (bp.isBot()) {
            return bp.getBotItems().size();
        }
        Player p = Bukkit.getPlayer(bp.getUuid());
        if (p == null) return 0;
        int count = 0;
        for (int slot = 0; slot < 9; slot++) {
            if (slot == 4) continue; // Shotgun slot
            ItemStack item = p.getInventory().getItem(slot);
            if (item != null && item.getType() != Material.AIR && item.hasItemMeta() && item.getItemMeta().hasCustomModelData()) {
                count++;
            }
        }
        return count;
    }

    private ItemType getRandomItemType() {
        ItemType[] common = {ItemType.MAGNIFYING_GLASS, ItemType.CIGARETTE, ItemType.BEER, ItemType.HANDCUFFS};
        ItemType[] rare = {ItemType.HANDSAW, ItemType.BURNER_PHONE, ItemType.INVERTER};
        ItemType[] risky = {ItemType.ADRENALINE, ItemType.EXPIRED_MEDICINE};

        Random rand = new Random();
        int roll = rand.nextInt(100);
        if (roll < 60) {
            return common[rand.nextInt(common.length)];
        } else if (roll < 90) {
            return rare[rand.nextInt(rare.length)];
        } else {
            return risky[rand.nextInt(risky.length)];
        }
    }

    public void givePlayerItem(Player player, ItemType item) {
        ItemStack itemStack = createItemStack(item);
        if (itemStack == null) return;

        int targetSlot = -1;
        for (int slot = 0; slot < 9; slot++) {
            if (slot == 4) continue;
            ItemStack current = player.getInventory().getItem(slot);
            if (current == null || current.getType() == Material.AIR) {
                targetSlot = slot;
                break;
            }
        }

        if (targetSlot != -1) {
            player.getInventory().setItem(targetSlot, itemStack);
            player.sendMessage("§e[+] §fKamu mendapatkan " + getItemIcon(item) + " " + getItemDisplayName(item).split(" §7")[0]);
        } else {
            player.sendMessage("§c⚠ Inventory penuh! Item " + getItemIcon(item) + " dibuang.");
        }
    }

    private void showCenterItems() {
        if (centerItems.isEmpty()) {
            broadcastToPlayers("§8[§e📦§8] §7Meja kosong.");
            return;
        }

        List<String> items = new ArrayList<>();
        for (ItemType type : centerItems) {
            switch (type) {
                case MAGNIFYING_GLASS: items.add("Magnifying Glass"); break;
                case CIGARETTE: items.add("Cigarette"); break;
                case BEER: items.add("Beer"); break;
                case HANDCUFFS: items.add("Handcuffs"); break;
                case HANDSAW: items.add("Handsaw"); break;
                case BURNER_PHONE: items.add("Burner Phone"); break;
                case INVERTER: items.add("Inverter"); break;
                case ADRENALINE: items.add("Adrenaline"); break;
                case EXPIRED_MEDICINE: items.add("Expired Medicine"); break;
            }
        }
        broadcastToPlayers("§8[§e📦§8] §7Item di meja: §f" + String.join("§8, §f", items));
    }

    public static ItemStack createItemStack(ItemType item) {
        switch (item) {
            case MAGNIFYING_GLASS: return com.buckshot.utils.ItemBuilder.magnifyingGlass();
            case CIGARETTE: return com.buckshot.utils.ItemBuilder.cigarette();
            case BEER: return com.buckshot.utils.ItemBuilder.beer();
            case HANDCUFFS: return com.buckshot.utils.ItemBuilder.handcuffs();
            case HANDSAW: return com.buckshot.utils.ItemBuilder.handsaw();
            case BURNER_PHONE: return com.buckshot.utils.ItemBuilder.burnerPhone();
            case INVERTER: return com.buckshot.utils.ItemBuilder.inverter();
            case ADRENALINE: return com.buckshot.utils.ItemBuilder.adrenaline();
            case EXPIRED_MEDICINE: return com.buckshot.utils.ItemBuilder.expiredMedicine();
            default: return null;
        }
    }

    public void givePlayerItem(BuckshotPlayer bp, ItemType item) {
        if (bp.isBot()) {
            if (bp.getBotItems().size() < 8) {
                bp.getBotItems().add(item);
            }
            return;
        }
        Player p = Bukkit.getPlayer(bp.getUuid());
        if (p != null) {
            givePlayerItem(p, item);
        }
    }

    public void consumeItemFromInventory(BuckshotPlayer bp, int customModelData) {
        if (bp.isBot()) {
            ItemType type = getItemTypeFromModelData(customModelData);
            if (type != null) {
                bp.getBotItems().remove(type);
            }
            return;
        }
        Player p = Bukkit.getPlayer(bp.getUuid());
        if (p != null) {
            consumeItemFromInventory(p, customModelData);
        }
    }

    public ItemType getItemTypeFromModelData(int model) {
        switch (model) {
            case MAGNIFYING_GLASS_MODEL_DATA: return ItemType.MAGNIFYING_GLASS;
            case CIGARETTE_MODEL_DATA: return ItemType.CIGARETTE;
            case BEER_MODEL_DATA: return ItemType.BEER;
            case HANDCUFFS_MODEL_DATA: return ItemType.HANDCUFFS;
            case HANDSAW_MODEL_DATA: return ItemType.HANDSAW;
            case BURNER_PHONE_MODEL_DATA: return ItemType.BURNER_PHONE;
            case INVERTER_MODEL_DATA: return ItemType.INVERTER;
            case ADRENALINE_MODEL_DATA: return ItemType.ADRENALINE;
            case EXPIRED_MEDICINE_MODEL_DATA: return ItemType.EXPIRED_MEDICINE;
            default: return null;
        }
    }

    private void showPlayerItems(Player player) {
        List<String> items = new ArrayList<>();
        for (int slot = 0; slot < 9; slot++) {
            if (slot == 4) continue;
            ItemStack item = player.getInventory().getItem(slot);
            if (item != null && item.getType() != Material.AIR && item.hasItemMeta() && item.getItemMeta().hasCustomModelData()) {
                items.add(item.getItemMeta().getDisplayName());
            }
        }
        
        if (items.isEmpty()) {
            player.sendMessage("§8[§e📦§8] §eItem milikmu: §7[Tidak ada]");
        } else {
            player.sendMessage("§8[§e📦§8] §eItem milikmu: §7" + String.join("§8, §7", items));
        }
    }

    public void consumeItemFromInventory(Player player, int customModelData) {
        for (int slot = 0; slot < 9; slot++) {
            ItemStack item = player.getInventory().getItem(slot);
            if (item != null && item.hasItemMeta() && item.getItemMeta().hasCustomModelData()) {
                if (item.getItemMeta().getCustomModelData() == customModelData) {
                    if (item.getAmount() > 1) {
                        item.setAmount(item.getAmount() - 1);
                    } else {
                        player.getInventory().setItem(slot, null);
                    }
                    break;
                }
            }
        }
    }

    public boolean hasItemsToSteal(Player target) {
        for (int slot = 0; slot < 9; slot++) {
            if (slot == 4) continue;
            ItemStack item = target.getInventory().getItem(slot);
            if (item != null && item.getType() != Material.AIR && item.hasItemMeta() && item.getItemMeta().hasCustomModelData()) {
                int model = item.getItemMeta().getCustomModelData();
                if (model >= BuckshotGame.MAGNIFYING_GLASS_MODEL_DATA && model <= BuckshotGame.EXPIRED_MEDICINE_MODEL_DATA) {
                    return true;
                }
            }
        }
        return false;
    }

    private void initializeBullets() {
        bullets = new LinkedList<>();
        for (BuckshotPlayer p : players) {
            p.clearKnownBullet();
        }
        // Authentic Buckshot Roulette: bullet count scales per round
        int bulletCount;
        switch (currentRound) {
            case 1: bulletCount = 2 + new Random().nextInt(3); break; // 2-4 bullets
            case 2: bulletCount = 4 + new Random().nextInt(3); break; // 4-6 bullets
            case 3: bulletCount = 4 + new Random().nextInt(5); break; // 4-8 bullets
            default: bulletCount = 4 + new Random().nextInt(5); break;
        }
        // At least 1 live, at least 1 blank
        int liveCount = 1 + new Random().nextInt(Math.max(1, bulletCount - 1));
        if (liveCount >= bulletCount) liveCount = bulletCount - 1;

        List<Boolean> bulletList = new ArrayList<>();
        for (int i = 0; i < bulletCount; i++) {
            bulletList.add(i < liveCount);
        }
        Collections.shuffle(bulletList);
        bullets.addAll(bulletList);

        // Sound effect for loading
        for (BuckshotPlayer bp : players) {
            if (bp.isDead()) continue;
            Player p = Bukkit.getPlayer(bp.getUuid());
            if (p != null) {
                if (!originalLocations.containsKey(p.getUniqueId())) continue;
                p.playSound(p.getLocation(), Sound.BLOCK_CHEST_LOCKED, 1.0f, 0.5f);
            }
        }
    }

    private void spawnInitialItems() {
        centerItems.clear();
        // Spawn items based on round
        int itemCount = 2 + new Random().nextInt(3); // 2-4 items
        for (int i = 0; i < itemCount; i++) {
            spawnRandomItem();
        }
    }

    private void spawnRandomItem() {
        // Weighted random - common items more likely
        ItemType[] common = {ItemType.MAGNIFYING_GLASS, ItemType.CIGARETTE, ItemType.BEER, ItemType.HANDCUFFS};
        ItemType[] rare = {ItemType.HANDSAW, ItemType.BURNER_PHONE, ItemType.INVERTER};
        ItemType[] risky = {ItemType.ADRENALINE, ItemType.EXPIRED_MEDICINE};

        if (new Random().nextInt(10) < 7) {
            // 70% common
            centerItems.add(common[new Random().nextInt(common.length)]);
        } else if (new Random().nextInt(10) < 8) {
            // 24% rare
            centerItems.add(rare[new Random().nextInt(rare.length)]);
        } else {
            // 6% risky
            centerItems.add(risky[new Random().nextInt(risky.length)]);
        }
    }

    public void start() {
        // Initialize game values now that all players (and bots) are added!
        initializeBullets();
        currentTurnIndex = new Random().nextInt(this.players.size());

        // Build arena FIRST and teleport all players
        if (BuckshotRoulette.getInstance().getArenaBuilder() != null) {
            arenaBuilder = BuckshotRoulette.getInstance().getArenaBuilder();
            arenaBuilder.buildArena(gameId, players);

            // CRITICAL FIX: Teleport all players to arena BEFORE giving items
            // and spawn shotgun for ALL players (not just current turn player)
            for (BuckshotPlayer bp : players) {
                if (!bp.isBot()) {
                    Player p = Bukkit.getPlayer(bp.getUuid());
                    if (p != null) {
                        // Teleport to arena position
                        Location loc = getPlayerLocation(bp);
                        if (loc != null) {
                            p.teleport(loc);
                        }

                        // Clear inventory and give shotgun + items
                        p.getInventory().clear();
                        ItemStack shotgun = createShotgunItem();
                        p.getInventory().setItem(4, shotgun);

                        // Sync health to arena mode
                        syncPlayerHealth(bp);
                    }
                }
            }
        }

        // Give items to all players BEFORE intro
        distributeItemsToPlayers();

        // Make sure first turn lands on an alive player
        // Adjust index so that when startTurn does NOT advance, we're on the right player
        // We need to go back one step because advanceToNextAlivePlayer will move forward
        currentTurnIndex = (currentTurnIndex - 1 + players.size()) % players.size();

        // DRAMATIC INTRO - Like the original game
        playIntroSequence();
    }

    private void playIntroSequence() {
        // Phase 1: Title
        for (BuckshotPlayer bp : players) {
            Player p = Bukkit.getPlayer(bp.getUuid());
            if (p != null) {
                p.sendTitle("§c§lBUCKSHOT ROULETTE", "§7A game of chance and survival...", 20, 80, 20);
                p.playSound(p.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 0.5f, 0.5f);
            }
        }

        // Phase 2: Dramatic pause and dealer speaks
        Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
            broadcastToPlayers("§8[§cDealer§8] §f\"Welcome to Buckshot Roulette...\"");
            broadcastToPlayers("§8[§cDealer§8] §f\"A game of chance... and survival.\"");
            broadcastToPlayers("");
            broadcastToPlayers("§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            broadcastToPlayers("§e§l         ⚔ RONDE 1 ⚔");
            broadcastToPlayers("§7         HP: §c2 ❤  §7| Item: §80");
            broadcastToPlayers("§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            playDealerSound();

            Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
                // Show bullet loading
                broadcastToPlayers("§8[§c🔫§8] §7Memuat: §c" + getLiveBulletCount() + " LIVE §f| §a" + getBlankBulletCount() + " BLANK");
                playPumpActionSound();

                Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
                    // Rules
                    broadcastToPlayers("§8[§e📋§8] §7Kiri = §cTembak Musuh §7| Kanan = §aTembak Diri Sendiri");

                    Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
                        // Start first turn
                        advanceTurn();
                    }, 40L);
                }, 40L);
            }, 40L);
        }, 20L);
    }

    private void playDealerSound() {
        for (BuckshotPlayer bp : players) {
            Player p = Bukkit.getPlayer(bp.getUuid());
            if (p != null) {
                if (!originalLocations.containsKey(p.getUniqueId())) continue;
                p.playSound(p.getLocation(), Sound.BLOCK_BELL_USE, 0.5f, 1.0f);
            }
        }
    }

    private void playPumpActionSound() {
        for (BuckshotPlayer bp : players) {
            Player p = Bukkit.getPlayer(bp.getUuid());
            if (p != null) {
                if (!originalLocations.containsKey(p.getUniqueId())) continue;
                p.playSound(p.getLocation(), Sound.ITEM_CROSSBOW_LOADING_START, 0.8f, 1.2f);
            }
        }
    }

    private void playShotgunFireSound(boolean isLive) {
        for (BuckshotPlayer bp : players) {
            Player p = Bukkit.getPlayer(bp.getUuid());
            if (p != null) {
                if (!originalLocations.containsKey(p.getUniqueId())) continue;
                if (isLive) {
                    p.playSound(p.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 1.0f, 0.7f);
                } else {
                    p.playSound(p.getLocation(), Sound.BLOCK_WOODEN_BUTTON_CLICK_ON, 0.5f, 1.5f);
                }
            }
        }
    }



    private String getItemIcon(ItemType item) {
        switch (item) {
            case MAGNIFYING_GLASS: return "🔍";
            case CIGARETTE: return "🚬";
            case BEER: return "🍺";
            case HANDCUFFS: return "🔗";
            case HANDSAW: return "🪚";
            case BURNER_PHONE: return "📱";
            case INVERTER: return "🔄";
            case ADRENALINE: return "💉";
            case EXPIRED_MEDICINE: return "💊";
            default: return "❓";
        }
    }

    private String getItemDisplayName(ItemType item) {
        switch (item) {
            case MAGNIFYING_GLASS: return "Kaca Pembesar §7- §fLihat peluru BERIKUTNYA";
            case CIGARETTE: return "Rokok §7- §a+1 HP";
            case BEER: return "Bir §7- §fEject peluru SAAT INI";
            case HANDCUFFS: return "Borgol §7- §fSkip giliran target";
            case HANDSAW: return "Gergaji §7- §c2x Damage";
            case BURNER_PHONE: return "HP Tersembunyi §7- §fLihat peluru RANDOM";
            case INVERTER: return "Inverter §7- §fInvert peluru (LIVE↔BLANK)";
            case ADRENALINE: return "Adrenalin §7- §fCuri item lawan";
            case EXPIRED_MEDICINE: return "Obat Kadaluarsa §7- §a+2 HP §catau §c-1 HP";
            default: return "Unknown";
        }
    }

    private void startTurn() {
        if (!gameActive) return;

        // Do NOT advance here — advanceTurn() already does it before calling startTurn().
        // advanceToNextAlivePlayer(); // REMOVED: was causing double-advance

        if (getAlivePlayers().size() <= 1) {
            endGame();
            return;
        }

        // Auto-reload if bullets ran out
        if (bullets == null || bullets.isEmpty()) {
            reloadBullets();
            return;
        }

        BuckshotPlayer currentBuckshotPlayer = players.get(currentTurnIndex);
        
        // Notify all players about the turn
        broadcastToPlayers("");
        broadcastToPlayers("§8[§e⏳§8] §e§lGiliran: §f" + currentBuckshotPlayer.getName() + " §8| §c" + getLiveBulletCount() + " Live §8/ §a" + getBlankBulletCount() + " Blank");

        // Show HP status
        showHealthStatus();

        // Update arena display
        if (arenaBuilder != null) {
            arenaBuilder.updateArenaDisplay(gameId, getLiveBulletCount(), getBlankBulletCount(),
                currentBuckshotPlayer.getName(), getAlivePlayers().size());
        }

        if (currentBuckshotPlayer.isBot()) {
            if (turnTimer != null) {
                turnTimer.cancel();
            }
            // Trigger Bot AI turn cycle
            runBotTurn(currentBuckshotPlayer);
            return;
        }

        Player currentBukkit = Bukkit.getPlayer(currentBuckshotPlayer.getUuid());
        if (currentBukkit == null) {
            advanceTurn();
            return;
        }

        // CRITICAL FIX: Ensure shotgun is in slot 4 AND refresh it every turn
        // This fixes the issue where shotgun disappears after using items
        // First, clear any existing shotguns in inventory to prevent duplicates
        for (int i = 0; i < currentBukkit.getInventory().getSize(); i++) {
            org.bukkit.inventory.ItemStack invItem = currentBukkit.getInventory().getItem(i);
            if (invItem != null && invItem.hasItemMeta() && invItem.getItemMeta().hasCustomModelData() && 
                invItem.getItemMeta().getCustomModelData() == SHOTGUN_MODEL_DATA) {
                currentBukkit.getInventory().setItem(i, null);
            }
        }
        
        ItemStack shotgun = createShotgunItem();
        currentBukkit.getInventory().setItem(4, shotgun);

        // Make sure player is holding the shotgun by forcing their active slot to 4
        currentBukkit.getInventory().setHeldItemSlot(4);

        turnTimeLeft = 45; // 45 seconds per turn - set BEFORE displaying and starting timer

        // Title notification for current player
        currentBukkit.sendTitle("§e§l⚔ GILIRAN KAMU ⚔", "§7Ambil item atau tembak!", 10, 40, 10);

        // Notify other players
        for (BuckshotPlayer bp : players) {
            Player p = Bukkit.getPlayer(bp.getUuid());
            if (p != null && !p.equals(currentBukkit)) {
                p.sendTitle("§cGiliran: " + currentBukkit.getName(), "§7Tunggu...", 10, 30, 10);
            }
        }

        startTurnTimer();
    }

    private void showHealthStatus() {
        StringBuilder status = new StringBuilder("§8[§c❤§8] ");
        for (BuckshotPlayer bp : players) {
            if (bp.isDead()) {
                status.append("§8§m").append(bp.getName()).append("§r§8:§c☠ ");
                continue;
            }
            String hpBar = getHealthBar(bp);
            boolean isCurrent = players.get(currentTurnIndex).getUuid().equals(bp.getUuid());
            String prefix = isCurrent ? "§a►" : "§8";
            String name = isCurrent ? "§e" + bp.getName() : "§7" + bp.getName();
            String cuffed = bp.isHandcuffed() ? "§c🔗" : "";
            status.append(prefix).append(name).append(":").append(hpBar).append(cuffed).append(" ");
        }
        broadcastToPlayers(status.toString());
    }

    private String getHealthBar(BuckshotPlayer bp) {
        int hp = bp.getHp();
        int maxHp = bp.getMaxHp();
        StringBuilder bar = new StringBuilder();
        for (int i = 0; i < maxHp; i++) {
            if (i < hp) {
                bar.append("§c❤");
            } else {
                bar.append("§7♡");
            }
        }
        return bar.toString();
    }

    private String getHealthBar(Player p) {
        BuckshotPlayer bp = getBuckshotPlayer(p.getUniqueId());
        if (bp != null) {
            return getHealthBar(bp);
        }
        return "§7♡♡♡";
    }

    private void startTurnTimer() {
        if (turnTimer != null) {
            turnTimer.cancel();
        }

        turnTimer = new BukkitRunnable() {
            @Override
            public void run() {
                if (!gameActive) {
                    cancel();
                    return;
                }

                Player current = Bukkit.getPlayer(currentPlayer().getUuid());
                turnTimeLeft--;

                // Warning at 10 seconds
                if (turnTimeLeft == 10 && current != null) {
                    current.sendMessage("§c⚠ 10 detik tersisa!");
                    current.playSound(current.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 0.5f, 1.0f);
                }

                // Update time every 15 seconds
                if (turnTimeLeft % 15 == 0 && current != null) {
                    current.sendMessage("§e⏱️ Sisa waktu: §c" + turnTimeLeft + " detik");
                }

                if (turnTimeLeft <= 0) {
                    if (current != null) {
                        current.sendMessage("§c⏰ Waktu habis! §7Menembak diri sendiri...");
                        playPumpActionSound();
                        shootSelf(current);
                    }
                    cancel();
                }
            }
        };
        turnTimer.runTaskTimer(Bukkit.getPluginManager().getPlugin("BuckshotRoulette"), 20L, 20L);
    }

    public boolean isPlayerTurn(Player player) {
        if (currentTurnIndex >= players.size()) return false;
        return players.get(currentTurnIndex).getUuid().equals(player.getUniqueId());
    }

    public BuckshotPlayer currentPlayer() {
        if (currentTurnIndex >= players.size()) return null;
        return players.get(currentTurnIndex);
    }

    // ========== SHOOT SELF ==========
    // ========== SHOOT SELF ==========
    public void shootSelf(Player shooter) {
        BuckshotPlayer bp = getBuckshotPlayer(shooter.getUniqueId());
        if (bp != null) {
            shootSelf(bp);
        }
    }

    public void shootSelf(BuckshotPlayer shooter) {
        if (!gameActive || !currentPlayer().getUuid().equals(shooter.getUuid())) return;

        stopTurnTimer();

        broadcastToPlayers("§8[§c🔫§8] §c" + shooter.getName() + " §7MENEMBAK DIRI SENDIRI...");

        Boolean bullet = bullets.pollFirst();
        for (BuckshotPlayer p : players) {
            p.setKnownNextBullet(null);
        } // Reset knowledge
        onBulletRemoved();

        if (bullet == null) {
            // Shotgun empty - dramatic reload (reloadBullets handles next turn)
            broadcastToPlayers("§8[§e💨§8] §7CLICK! Shotgun kosong...");
            playEmptyClickSound(shooter);
            reloadBullets();
            return; // reloadBullets() will call startTurn() after delay
        }

        playShotgunFireSound(bullet);

        if (bullet) {
            // LIVE BULLET - Take damage
            int damage = shooter.hasSaw() ? 2 : 1;
            shooter.damage(damage);
            syncPlayerHealth(shooter);
            playLiveEffects(shooter);

            String damageMsg = damage > 1 ? " §c(x" + damage + " DMG)" : "";
            broadcastToPlayers("§8[§4💥§8] §4LIVE! §c" + shooter.getName() + " §7-" + damage + " HP" + damageMsg);

            // Consume saw after use
            clearPlayerSaw(shooter);

            broadcastHealthStatus();

            if (shooter.isDead()) {
                handleDeath(shooter);
            } else {
                // Live bullet = turn passes to next player
                advanceTurn();
            }
        } else {
            // BLANK BULLET - Lucky!
            playBlankEffects(shooter);
            broadcastToPlayers("§8[§a✅§8] §aBLANK! §7" + shooter.getName() + " aman! Giliran lagi!");

            // Consume saw even on blank
            clearPlayerSaw(shooter);

            broadcastHealthStatus();

            // Blank = SAME player gets another turn (don't advance!)
            // Just restart the turn for the current player
            startTurn();
        }
    }

    private void playEmptyClickSound(BuckshotPlayer bp) {
        Location loc = getPlayerLocation(bp);
        if (loc != null && loc.getWorld() != null) {
            loc.getWorld().playSound(loc, Sound.BLOCK_WOODEN_BUTTON_CLICK_OFF, 1.0f, 1.0f);
        }
    }

    private void playEmptyClickSound(Player p) {
        BuckshotPlayer bp = getBuckshotPlayer(p.getUniqueId());
        if (bp != null) {
            playEmptyClickSound(bp);
        }
    }

    private void clearPlayerSaw(BuckshotPlayer bp) {
        bp.setHasSaw(false);
    }

    // ========== SHOOT TARGET ==========
    public void shootTarget(Player shooter, Player target) {
        BuckshotPlayer shooterBp = getBuckshotPlayer(shooter.getUniqueId());
        BuckshotPlayer targetBp = getBuckshotPlayer(target.getUniqueId());
        if (shooterBp != null && targetBp != null) {
            shootTarget(shooterBp, targetBp);
        }
    }

    public void shootTarget(BuckshotPlayer shooter, BuckshotPlayer target) {
        if (!gameActive || !currentPlayer().getUuid().equals(shooter.getUuid())) return;

        stopTurnTimer();

        broadcastToPlayers("§8[§c🔫§8] §c" + shooter.getName() + " §7MENEMBAK §c" + target.getName() + "§7!");

        Boolean bullet = bullets.pollFirst();
        for (BuckshotPlayer p : players) {
            p.setKnownNextBullet(null);
        } // Reset knowledge
        onBulletRemoved();

        if (bullet == null) {
            broadcastToPlayers("§8[§e💨§8] §7CLICK! Shotgun kosong...");
            playEmptyClickSound(shooter);
            reloadBullets();
            return; // reloadBullets() handles next turn
        }

        playShotgunFireSound(bullet);

        int damageMultiplier = shooter.hasSaw() ? 2 : 1;

        if (bullet) {
            // LIVE - damage target
            target.damage(damageMultiplier);
            syncPlayerHealth(target);
            playLiveEffects(target);

            String damageMsg = damageMultiplier > 1 ? " §c(x" + damageMultiplier + " DMG)" : "";
            broadcastToPlayers("§8[§4💥§8] §4LIVE! §c" + target.getName() + " §7-" + damageMultiplier + " HP" + damageMsg);

            // Consume saw
            clearPlayerSaw(shooter);

            broadcastHealthStatus();

            if (target.isDead()) {
                handleDeath(target);
            } else if (gameActive) {
                // Shooting others = turn always passes (live or blank)
                advanceTurn();
            }
        } else {
            // BLANK - target safe but shooter loses turn
            playBlankEffects(target);
            broadcastToPlayers("§8[§a✅§8] §aBLANK! §7" + target.getName() + " aman!");

            // Consume saw even on blank
            clearPlayerSaw(shooter);

            broadcastHealthStatus();

            if (gameActive) {
                advanceTurn();
            }
        }
    }

    // ========== USE ITEMS ==========
    public void useItemFromTable(Player player, int slot) {
        // Obsolete shared pool method
    }

    public boolean useMagnifyingGlass(Player player) {
        BuckshotPlayer bp = getBuckshotPlayer(player.getUniqueId());
        return bp != null && useMagnifyingGlass(bp);
    }

    public boolean useMagnifyingGlass(BuckshotPlayer bp) {
        if (bullets.isEmpty()) {
            if (!bp.isBot()) {
                Player p = Bukkit.getPlayer(bp.getUuid());
                if (p != null) p.sendMessage("§c⚠ Shotgun kosong!");
            }
            return false;
        }

        Boolean nextBullet = bullets.peekFirst();
        if (nextBullet == null) return false;

        broadcastToPlayers("§8[§e🔍§8] §e" + bp.getName() + " §7menggunakan Kaca Pembesar");
        
        Location loc = getPlayerLocation(bp);
        if (loc != null && loc.getWorld() != null) {
            loc.getWorld().playSound(loc, Sound.BLOCK_RESPAWN_ANCHOR_CHARGE, 1.0f, 1.5f);
        }

        if (bp.isBot()) {
            bp.setKnownNextBullet(nextBullet);
        } else {
            Player p = Bukkit.getPlayer(bp.getUuid());
            if (p != null) {
                Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
                    String bulletType = nextBullet ?
                        "§4🔴 LIVE! (§cPeluru ini akan membunuh!)" :
                        "§2🟢 BLANK! (§aKamu aman!)";
                    p.sendMessage("");
                    p.sendMessage("§7Peluru berikutnya adalah: " + bulletType);
                    p.playSound(p.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 0.5f, 1.5f);
                }, 30L);
            }
        }
        return true;
    }

    public boolean useCigarette(Player player) {
        BuckshotPlayer bp = getBuckshotPlayer(player.getUniqueId());
        return bp != null && useCigarette(bp);
    }

    public boolean useCigarette(BuckshotPlayer bp) {
        int maxHp = bp.getMaxHp();
        if (bp.getHp() >= maxHp) {
            if (!bp.isBot()) {
                Player p = Bukkit.getPlayer(bp.getUuid());
                if (p != null) p.sendMessage("§c⚠ HP sudah penuh! (" + bp.getHp() + "/" + maxHp + ")");
            }
            return false;
        }

        bp.heal(1);
        syncPlayerHealth(bp);
        broadcastToPlayers("§8[§a🚬§8] §e" + bp.getName() + " §7menggunakan Rokok (+1 HP)");
        
        Location loc = getPlayerLocation(bp);
        if (loc != null && loc.getWorld() != null) {
            loc.getWorld().playSound(loc, Sound.ENTITY_GENERIC_BURN, 1.0f, 1.0f);
            loc.getWorld().spawnParticle(Particle.CLOUD, loc.clone().add(0, 0.5, 0), 20, 0.3, 0.5, 0.3, 0.02);
        }
        return true;
    }

    public boolean useBeer(Player player) {
        BuckshotPlayer bp = getBuckshotPlayer(player.getUniqueId());
        return bp != null && useBeer(bp);
    }

    public boolean useBeer(BuckshotPlayer bp) {
        if (bullets.isEmpty()) {
            if (!bp.isBot()) {
                Player p = Bukkit.getPlayer(bp.getUuid());
                if (p != null) p.sendMessage("§c⚠ Shotgun kosong!");
            }
            return false;
        }

        Boolean ejectedBullet = bullets.pollFirst();
        for (BuckshotPlayer p : players) {
            p.setKnownNextBullet(null);
        } // Reset bot knowledge
        onBulletRemoved();

        if (ejectedBullet == null) return false;
        String bulletType = ejectedBullet ? "§4🔴 LIVE!" : "§2🟢 BLANK!";

        broadcastToPlayers("§8[§6🍺§8] §e" + bp.getName() + " §7membuang peluru: " + bulletType);

        Location loc = getPlayerLocation(bp);
        if (loc != null && loc.getWorld() != null) {
            loc.getWorld().playSound(loc, Sound.ENTITY_GENERIC_DRINK, 1.0f, 0.8f);
            loc.getWorld().spawnParticle(Particle.BUBBLE, loc.clone().add(0, 0.5, 0), 15, 0.3, 0.3, 0.3, 0.05);
        }

        playPumpActionSound();

        if (bullets.isEmpty()) {
            reloadBullets();
        }
        return true;
    }

    public boolean useHandsaw(Player player) {
        BuckshotPlayer bp = getBuckshotPlayer(player.getUniqueId());
        return bp != null && useHandsaw(bp);
    }

    public boolean useHandsaw(BuckshotPlayer bp) {
        if (bp.hasSaw()) {
            if (!bp.isBot()) {
                Player p = Bukkit.getPlayer(bp.getUuid());
                if (p != null) p.sendMessage("§c⚠ Gergaji sudah aktif!");
            }
            return false;
        }

        bp.setHasSaw(true);
        broadcastToPlayers("§8[§c🪚§8] §e" + bp.getName() + " §7menggunakan Gergaji");
        
        Location loc = getPlayerLocation(bp);
        if (loc != null && loc.getWorld() != null) {
            loc.getWorld().playSound(loc, Sound.BLOCK_ANVIL_USE, 1.0f, 0.8f);
            loc.getWorld().spawnParticle(Particle.WITCH, loc.clone().add(0, 0.5, 0), 25, 0.5, 0.5, 0.5, 0.1);
        }
        return true;
    }

    public boolean useBurnerPhone(Player player) {
        BuckshotPlayer bp = getBuckshotPlayer(player.getUniqueId());
        return bp != null && useBurnerPhone(bp);
    }

    public boolean useBurnerPhone(BuckshotPlayer bp) {
        if (bullets.isEmpty()) {
            if (!bp.isBot()) {
                Player p = Bukkit.getPlayer(bp.getUuid());
                if (p != null) p.sendMessage("§c⚠ Shotgun kosong!");
            }
            return false;
        }
        if (bullets.size() <= 1) {
            if (!bp.isBot()) {
                Player p = Bukkit.getPlayer(bp.getUuid());
                if (p != null) p.sendMessage("§c⚠ Hanya ada 1 peluru tersisa!");
            }
            return false;
        }

        List<Boolean> bulletList = new ArrayList<>(bullets);
        int randomIndex = 1 + new Random().nextInt(bulletList.size() - 1);
        Boolean randomBullet = bulletList.get(randomIndex);

        broadcastToPlayers("§8[§b📱§8] §e" + bp.getName() + " §7menggunakan HP Tersembunyi");
        
        Location loc = getPlayerLocation(bp);
        if (loc != null && loc.getWorld() != null) {
            loc.getWorld().playSound(loc, Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.5f);
        }

        if (bp.isBot()) {
            bp.setKnownBulletIndex(randomIndex);
            bp.setKnownBulletValue(randomBullet);
        } else {
            Player p = Bukkit.getPlayer(bp.getUuid());
            if (p != null) {
                Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
                    String bulletType = randomBullet ?
                        "§4🔴 LIVE! (§cDi posisi #" + (randomIndex + 1) + "!)" :
                        "§2🟢 BLANK! (§aDi posisi #" + (randomIndex + 1) + "!)";
                    p.sendMessage("");
                    p.sendMessage("§b📱 Pesan: §f\"" + bulletType + "\"");
                    p.sendMessage("§7(Ini peluru di posisi §e#" + (randomIndex + 1) + " §7dari §e" + bullets.size() + "§7)");
                }, 20L);
            }
        }
        return true;
    }

    public boolean useInverter(Player player) {
        BuckshotPlayer bp = getBuckshotPlayer(player.getUniqueId());
        return bp != null && useInverter(bp);
    }

    public boolean useInverter(BuckshotPlayer bp) {
        if (bullets.isEmpty()) {
            if (!bp.isBot()) {
                Player p = Bukkit.getPlayer(bp.getUuid());
                if (p != null) p.sendMessage("§c⚠ Shotgun kosong!");
            }
            return false;
        }

        boolean currentBullet = bullets.removeFirst();
        boolean invertedBullet = !currentBullet;
        bullets.addFirst(invertedBullet);

        for (BuckshotPlayer p : players) {
            if (p.getKnownNextBullet() != null) {
                p.setKnownNextBullet(!p.getKnownNextBullet());
            }
        }

        broadcastToPlayers("§8[§d🔄§8] §e" + bp.getName() + " §7menggunakan Inverter");

        Location loc = getPlayerLocation(bp);
        if (loc != null && loc.getWorld() != null) {
            loc.getWorld().playSound(loc, Sound.BLOCK_BEACON_DEACTIVATE, 1.0f, 1.0f);
            loc.getWorld().spawnParticle(Particle.WITCH, loc.clone().add(0, 0.5, 0), 20, 0.4, 0.4, 0.4, 0.05);
        }
        return true;
    }

    public boolean useAdrenaline(BuckshotPlayer bp) {
        if (!bp.isBot()) {
            Player p = Bukkit.getPlayer(bp.getUuid());
            if (p != null) return useAdrenaline(p);
        }
        return false;
    }

    public boolean useAdrenaline(Player player) {
        List<BuckshotPlayer> targets = getAlivePlayers().stream()
            .filter(bp -> !bp.getUuid().equals(player.getUniqueId()))
            .collect(Collectors.toList());

        boolean targetsHaveItems = false;
        for (BuckshotPlayer bp : targets) {
            if (bp.isBot()) {
                if (!bp.getBotItems().isEmpty()) {
                    targetsHaveItems = true;
                    break;
                }
            } else {
                Player target = Bukkit.getPlayer(bp.getUuid());
                if (target != null && hasItemsToSteal(target)) {
                    targetsHaveItems = true;
                    break;
                }
            }
        }

        if (!targetsHaveItems) {
            player.sendMessage("§c⚠ Tidak ada pemain lain yang memiliki item untuk dicuri!");
            return false;
        }

        // Open target selection GUI for Adrenaline
        com.buckshot.gui.TargetGUI.openAdrenalineTargetSelection(player);
        return true;
    }

    public boolean useExpiredMedicine(Player player) {
        BuckshotPlayer bp = getBuckshotPlayer(player.getUniqueId());
        return bp != null && useExpiredMedicine(bp);
    }

    public boolean useExpiredMedicine(BuckshotPlayer bp) {
        broadcastToPlayers("§8[§5💊§8] §e" + bp.getName() + " §7meminum Obat Kadaluarsa...");
        
        Location loc = getPlayerLocation(bp);
        if (loc != null && loc.getWorld() != null) {
            loc.getWorld().playSound(loc, Sound.ENTITY_ZOMBIE_INFECT, 0.5f, 1.0f);
        }

        Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
            Random rand = new Random();
            if (rand.nextBoolean()) {
                bp.heal(2); // Authentic: +2 HP on success
                syncPlayerHealth(bp);
                broadcastToPlayers("§8[§a✅§8] §7Obat bekerja! §a" + bp.getName() + " +2 HP");
                if (loc != null) {
                    loc.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, loc.clone().add(0, 0.5, 0), 15, 0.5, 0.5, 0.5, 0.1);
                }
            } else {
                bp.damage(1);
                syncPlayerHealth(bp);
                broadcastToPlayers("§8[§c❌§8] §7Obat basi! §c" + bp.getName() + " -1 HP");
                if (loc != null) {
                    loc.getWorld().playSound(loc, Sound.ENTITY_WITCH_HURT, 1.0f, 1.0f);
                    loc.getWorld().spawnParticle(Particle.ITEM_SNOWBALL, loc.clone().add(0, 0.5, 0), 10, 0.3, 0.3, 0.3, 0.1);
                }

                if (bp.isDead()) {
                    handleDeath(bp);
                }
            }
        }, 30L);
        return true;
    }

    public boolean useHandcuffs(Player player, Player target) {
        BuckshotPlayer shooterBp = getBuckshotPlayer(player.getUniqueId());
        BuckshotPlayer targetBp = getBuckshotPlayer(target.getUniqueId());
        if (shooterBp != null && targetBp != null) {
            return useHandcuffs(shooterBp, targetBp);
        }
        return false;
    }

    public boolean useHandcuffs(BuckshotPlayer bp, BuckshotPlayer targetBp) {
        if (targetBp.isHandcuffed()) {
            if (!bp.isBot()) {
                Player p = Bukkit.getPlayer(bp.getUuid());
                if (p != null) p.sendMessage("§c⚠ " + targetBp.getName() + " sudah diborgol!");
            }
            return false;
        }

        targetBp.setHandcuffed(true);
        broadcastToPlayers("§8[§e🔗§8] §e" + bp.getName() + " §7memborgol §e" + targetBp.getName() + "§7!");

        Location loc = getPlayerLocation(bp);
        Location targetLoc = getPlayerLocation(targetBp);

        if (targetLoc != null && targetLoc.getWorld() != null) {
            targetLoc.getWorld().playSound(targetLoc, Sound.BLOCK_CHAIN_PLACE, 1.0f, 1.0f);
            targetLoc.getWorld().spawnParticle(Particle.ITEM_SNOWBALL, targetLoc.clone().add(0, 0.5, 0), 20, 0.5, 0.5, 0.5, 0.05);
        }
        if (loc != null && loc.getWorld() != null) {
            loc.getWorld().playSound(loc, Sound.BLOCK_CHAIN_PLACE, 1.0f, 1.0f);
        }

        // Handcuffs are consumed by the caller (InteractListener/GUIListener/Bot)
        return true;
    }

    /**
     * Authentic Buckshot Roulette: Handcuffs auto-target the NEXT alive player.
     * No GUI needed.
     */
    public boolean useHandcuffsAutoTarget(Player player) {
        BuckshotPlayer bp = getBuckshotPlayer(player.getUniqueId());
        if (bp == null) return false;
        return useHandcuffsAutoTarget(bp);
    }

    public boolean useHandcuffsAutoTarget(BuckshotPlayer bp) {
        // Find the next alive player after the current player
        BuckshotPlayer nextPlayer = getNextAlivePlayerAfter(bp);
        if (nextPlayer == null) {
            if (!bp.isBot()) {
                Player p = Bukkit.getPlayer(bp.getUuid());
                if (p != null) p.sendMessage("§c⚠ Tidak ada pemain lain untuk diborgol!");
            }
            return false;
        }
        return useHandcuffs(bp, nextPlayer);
    }

    private BuckshotPlayer getNextAlivePlayerAfter(BuckshotPlayer current) {
        int startIdx = players.indexOf(current);
        if (startIdx == -1) return null;
        int attempts = 0;
        int idx = startIdx;
        while (attempts < players.size()) {
            idx = (idx + 1) % players.size();
            BuckshotPlayer candidate = players.get(idx);
            if (candidate.getHp() > 0 && !candidate.getUuid().equals(current.getUuid())) {
                return candidate;
            }
            attempts++;
        }
        return null;
    }

    private void onBulletRemoved() {
        for (BuckshotPlayer p : players) {
            p.decrementKnownBulletIndex();
        }
    }

    private void runBotTurn(BuckshotPlayer bot) {
        if (!gameActive || !currentPlayer().getUuid().equals(bot.getUuid())) return;

        broadcastToPlayers("");
        broadcastToPlayers("§e🤖 " + bot.getName() + " sedang memikirkan langkah...");

        // Start the decision cycle
        new org.bukkit.scheduler.BukkitRunnable() {
            @Override
            public void run() {
                if (!gameActive || !currentPlayer().getUuid().equals(bot.getUuid())) {
                    cancel();
                    return;
                }

                // 1. Check health and try to heal
                if (bot.getHp() < bot.getMaxHp()) {
                    if (bot.getBotItems().contains(ItemType.CIGARETTE)) {
                        bot.getBotItems().remove(ItemType.CIGARETTE);
                        useCigarette(bot);
                        scheduleNext(bot, this);
                        return;
                    }
                    if (bot.getHp() == 1 && bot.getBotItems().contains(ItemType.EXPIRED_MEDICINE)) {
                        bot.getBotItems().remove(ItemType.EXPIRED_MEDICINE);
                        useExpiredMedicine(bot);
                        scheduleNext(bot, this);
                        return;
                    }
                }

                // 2. Use utility items to gain information
                Boolean nextKnown = isNextBulletKnown(bot);
                if (nextKnown == null) {
                    if (bot.getBotItems().contains(ItemType.MAGNIFYING_GLASS)) {
                        bot.getBotItems().remove(ItemType.MAGNIFYING_GLASS);
                        useMagnifyingGlass(bot);
                        scheduleNext(bot, this);
                        return;
                    }
                    if (bullets.size() > 1 && bot.getBotItems().contains(ItemType.BURNER_PHONE)) {
                        bot.getBotItems().remove(ItemType.BURNER_PHONE);
                        useBurnerPhone(bot);
                        scheduleNext(bot, this);
                        return;
                    }
                }

                // 3. Action modification based on known bullet
                nextKnown = isNextBulletKnown(bot);
                if (nextKnown != null) {
                    if (nextKnown) { // LIVE
                        // Use Handcuffs to secure next turn (auto-target next player)
                        BuckshotPlayer nextOpponent = getNextAlivePlayerAfter(bot);
                        if (nextOpponent != null && !nextOpponent.isHandcuffed() && bot.getBotItems().contains(ItemType.HANDCUFFS)) {
                            bot.getBotItems().remove(ItemType.HANDCUFFS);
                            useHandcuffsAutoTarget(bot);
                            scheduleNext(bot, this);
                            return;
                        }
                        // Use Handsaw to double damage
                        if (!bot.hasSaw() && bot.getBotItems().contains(ItemType.HANDSAW)) {
                            useHandsaw(bot);
                            scheduleNext(bot, this);
                            return;
                        }
                    } else { // BLANK
                        // Inverter turns blank to live!
                        if (bot.getBotItems().contains(ItemType.INVERTER)) {
                            bot.getBotItems().remove(ItemType.INVERTER);
                            useInverter(bot);
                            // After inverting, re-evaluate from the top (nextKnown changed)
                            scheduleNext(bot, this);
                            return;
                        }
                        // If blank and no inverter, shoot self to get extra turn
                        executeBotShot(bot);
                        return;
                    }
                }

                // 4. Use Beer to eject bullet if we don't know it but we have Beer and want to play safe
                if (nextKnown == null && bot.getBotItems().contains(ItemType.BEER)) {
                    double liveChance = (double) getLiveBulletCount() / bullets.size();
                    if (liveChance < 0.7) {
                        bot.getBotItems().remove(ItemType.BEER);
                        useBeer(bot);
                        scheduleNext(bot, this);
                        return;
                    }
                }

                // 5. Final action: SHOOT!
                executeBotShot(bot);
            }

            private void scheduleNext(BuckshotPlayer bot, org.bukkit.scheduler.BukkitRunnable currentTask) {
                new org.bukkit.scheduler.BukkitRunnable() {
                    @Override
                    public void run() {
                        currentTask.run();
                    }
                }.runTaskLater(BuckshotRoulette.getInstance(), 35L);
            }
        }.runTaskLater(BuckshotRoulette.getInstance(), 30L);
    }

    private Boolean isNextBulletKnown(BuckshotPlayer bot) {
        if (bot.getKnownNextBullet() != null) return bot.getKnownNextBullet();
        if (getLiveBulletCount() > 0 && getBlankBulletCount() == 0) return true; // It's Live!
        if (getBlankBulletCount() > 0 && getLiveBulletCount() == 0) return false; // It's Blank!
        return null;
    }

    private BuckshotPlayer getFirstAliveOpponent(BuckshotPlayer bot) {
        for (BuckshotPlayer bp : getAlivePlayers()) {
            if (!bp.getUuid().equals(bot.getUuid())) {
                return bp;
            }
        }
        return null;
    }

    private void executeBotShot(BuckshotPlayer bot) {
        if (!gameActive) return;

        Boolean nextKnown = isNextBulletKnown(bot);
        if (nextKnown != null) {
            if (nextKnown) {
                BuckshotPlayer opponent = getFirstAliveOpponent(bot);
                if (opponent != null) {
                    shootTarget(bot, opponent);
                }
            } else {
                shootSelf(bot);
            }
        } else {
            int live = getLiveBulletCount();
            int blank = getBlankBulletCount();
            if (live >= blank) {
                BuckshotPlayer opponent = getFirstAliveOpponent(bot);
                if (opponent != null) {
                    shootTarget(bot, opponent);
                }
            } else {
                shootSelf(bot);
            }
        }
    }

    private void advanceTurn() {
        if (!gameActive) return;

        advanceToNextAlivePlayer();

        if (getAlivePlayers().size() <= 1) {
            endGame();
            return;
        }

        startTurn();
    }

    private void advanceToNextAlivePlayer() {
        int attempts = 0;
        while (attempts < players.size() * 2) {
            currentTurnIndex = (currentTurnIndex + 1) % players.size();
            BuckshotPlayer current = players.get(currentTurnIndex);

            if (current.getHp() > 0) {
                if (!current.isHandcuffed()) {
                    break;
                } else {
                    current.setHandcuffed(false);
                    broadcastToPlayers("§c⏭️ " + current.getName() + " §7diborgol - diskip satu giliran!");
                    if (!current.isBot()) {
                        Player p = Bukkit.getPlayer(current.getUuid());
                        if (p != null) {
                            p.sendTitle("§c🔗 DIBORGOL!", "§7Kamu diskip!", 10, 30, 10);
                        }
                    }
                }
            }
            attempts++;
        }
    }

    private void reloadBullets() {
        if (!gameActive) return;

        // Check if we should advance to the next round
        if (currentRound < maxRounds) {
            // Advance to next round
            currentRound++;
            startNewRound();
        } else {
            // Already at max round — just reload bullets within same round
            subRound++;
            broadcastToPlayers("§8[§e🔄§8] §7Dealer melakukan reload...");
            playPumpActionSound();

            Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
                if (!gameActive) return;
                initializeBullets();
                broadcastToPlayers("§8[§c🔫§8] §7Memuat: §c" + getLiveBulletCount() + " LIVE §f| §a" + getBlankBulletCount() + " BLANK");
                distributeItemsToPlayers();
                advanceTurn();
            }, 40L);
        }
    }

    private void startNewRound() {
        // Determine HP for new round
        int newMaxHp;
        switch (currentRound) {
            case 2: newMaxHp = 4; break;
            case 3: newMaxHp = 6; break;
            default: newMaxHp = 4; break;
        }

        // Dramatic round transition
        broadcastToPlayers("");
        broadcastToPlayers("§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        broadcastToPlayers("§e§l         ⚔ RONDE " + currentRound + " ⚔");
        broadcastToPlayers("§6§l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        broadcastToPlayers("");

        // Title for all alive players
        for (BuckshotPlayer bp : getAlivePlayers()) {
            if (!bp.isBot()) {
                Player p = Bukkit.getPlayer(bp.getUuid());
                if (p != null) {
                    p.sendTitle("§e§l⚔ RONDE " + currentRound + " ⚔", "§7HP: §c" + newMaxHp + " ❤", 20, 60, 20);
                    p.playSound(p.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 0.5f, 0.8f);
                }
            }
        }

        Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
            if (!gameActive) return;

            // Reset HP for all alive players
            for (BuckshotPlayer bp : getAlivePlayers()) {
                bp.setMaxHp(newMaxHp);
                bp.setHp(newMaxHp);
                bp.setHandcuffed(false);
                bp.setHasSaw(false);
                syncPlayerHealth(bp);
            }

            // Clear old items and give new ones
            for (BuckshotPlayer bp : getAlivePlayers()) {
                if (!bp.isBot()) {
                    Player p = Bukkit.getPlayer(bp.getUuid());
                    if (p != null) {
                        // Clear items but keep shotgun
                        for (int slot = 0; slot < 9; slot++) {
                            if (slot == 4) continue; // Keep shotgun
                            p.getInventory().setItem(slot, null);
                        }
                    }
                } else {
                    bp.getBotItems().clear();
                }
            }

            // Load new bullets and distribute items
            initializeBullets();
            broadcastToPlayers("§8[§c🔫§8] §7Memuat: §c" + getLiveBulletCount() + " LIVE §f| §a" + getBlankBulletCount() + " BLANK");
            distributeItemsToPlayers();

            // Show health status
            showHealthStatus();

            // Start next turn
            advanceTurn();
        }, 60L);
    }

    private void handleDeath(Player player) {
        BuckshotPlayer bp = getBuckshotPlayer(player.getUniqueId());
        if (bp != null) {
            handleDeath(bp);
        }
    }

    private void handleDeath(BuckshotPlayer bp) {
        // Dramatic death sequence
        Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
            broadcastToPlayers("§8[§c💀§8] §c§l" + bp.getName() + " §7telah tereliminasi!");
        }, 5L);

        Location loc = getPlayerLocation(bp);
        if (loc != null && loc.getWorld() != null) {
            loc.getWorld().playSound(loc, Sound.ENTITY_WITHER_DEATH, 1.0f, 0.8f);
            loc.getWorld().spawnParticle(Particle.SOUL, loc, 50, 0.5, 1, 0.5, 0.1);
            loc.getWorld().spawnParticle(Particle.LARGE_SMOKE, loc.clone().add(0, 0.5, 0), 30, 0.5, 0.5, 0.5, 0.05);
        }

        if (!bp.isBot()) {
            Player p = Bukkit.getPlayer(bp.getUuid());
            if (p != null) {
                // CRITICAL: Save the player's current arena location BEFORE changing gamemode
                // GameMode.SPECTATOR auto-teleports to world spawn, so we must counter that
                final Location arenaLoc = p.getLocation().clone();
                p.getInventory().clear();
                p.sendTitle("§4§l💀 MATI! 💀", "§7Kamu sudah tereliminasi!", 20, 60, 20);
                p.setGameMode(GameMode.SPECTATOR);
                // Teleport back to arena seat immediately after gamemode change
                Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
                    if (p.isOnline()) {
                        p.teleport(arenaLoc);
                    }
                }, 1L);
            }
        }

        broadcastToPlayers("§8[§a👥§8] §7Pemain tersisa: §a" + getAlivePlayers().size() + "§7/§f" + players.size());

        // Guard against double endGame - only end if still active
        if (gameActive && getAlivePlayers().size() <= 1) {
            Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
                if (gameActive) { // Double-check inside delayed task
                    endGame();
                }
            }, 40L);
        } else if (gameActive) {
            // Dead player was killed, advance turn to next alive player
            Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
                if (gameActive) {
                    advanceTurn();
                }
            }, 40L);
        }
    }

    public void endGame() {
        gameActive = false;
        stopTurnTimer();

        List<BuckshotPlayer> alive = getAlivePlayers();

        Bukkit.getScheduler().runTaskLater(BuckshotRoulette.getInstance(), () -> {
            if (alive.isEmpty()) {
                // Draw - everyone died
                broadcastToPlayers("§8[§4💀§8] §4§lGAME OVER - TIDAK ADA PEMENANG!");
                broadcastToPlayers("§8[§4💀§8] §cSemua pemain telah mati...");

                for (BuckshotPlayer bp : players) {
                    Player p = Bukkit.getPlayer(bp.getUuid());
                    if (p != null) {
                        p.sendTitle("§4§l💀 GAME OVER 💀", "§7Tidak ada survivor...", 20, 60, 20);
                    }
                }
            } else {
                // We have a winner!
                BuckshotPlayer winnerBp = alive.get(0);
                Player winner = Bukkit.getPlayer(winnerBp.getUuid());

                broadcastToPlayers("");
                broadcastToPlayers("                   §e§l🏆 VICTORY 🏆");
                broadcastToPlayers("                 §6🎯 PEMENANG: §f" + winnerBp.getName());
                broadcastToPlayers("                  §7Survivor terakhir!");
                broadcastToPlayers("");

                if (winner != null) {
                    winner.sendTitle("§6§l🏆🏆🏆 KAMU MENANG! 🏆🏆🏆", "§eSelamat, survivor!", 20, 100, 20);
                    winner.playSound(winner.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);

                    // Epic victory effects
                    for (int i = 0; i < 5; i++) {
                        final int fi = i;
                        new BukkitRunnable() {
                            @Override
                            public void run() {
                                if (winner != null && winner.isOnline()) {
                                    winner.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, winner.getLocation().add(0, 2, 0), 50, 0.5, 1, 0.5, 0.1);
                                    winner.getWorld().spawnParticle(Particle.FIREWORK, winner.getLocation().add(0, 2, 0), 30, 0.5, 0.5, 0.5, 0.05);
                                    winner.playSound(winner.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 0.5f, 1.0f);
                                }
                            }
                        }.runTaskLater(BuckshotRoulette.getInstance(), i * 10L);
                    }
                }

                // Notify all other players
                for (BuckshotPlayer bp : players) {
                    Player p = Bukkit.getPlayer(bp.getUuid());
                    if (p != null && !bp.getUuid().equals(winnerBp.getUuid())) {
                        p.sendTitle("§e" + winnerBp.getName() + " Menang!", "§7Kamu kalah...", 20, 60, 20);
                    }
                }
            }

            // Schedule restore
            new BukkitRunnable() {
                @Override
                public void run() {
                    restoreAllPlayers();
                    BuckshotRoulette.getInstance().getGameManager().removeGame(gameId);
                }
            }.runTaskLater(BuckshotRoulette.getInstance(), 120L);
        }, 20L);
    }

    private void restoreAllPlayers() {
        for (BuckshotPlayer bp : players) {
            if (bp.isBot()) continue;
            Player p = Bukkit.getPlayer(bp.getUuid());
            if (p != null) {
                if (!originalLocations.containsKey(p.getUniqueId())) continue;

                // CRITICAL: Restore GameMode FIRST so the player is back in Survival
                // before we try to set health, inventory, and teleport
                GameMode originalGM = originalGameModes.get(p.getUniqueId());
                if (originalGM != null) {
                    p.setGameMode(originalGM);
                }

                // Now restore max health
                org.bukkit.attribute.AttributeInstance maxHealthAttr = p.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH);
                if (maxHealthAttr != null) {
                    maxHealthAttr.setBaseValue(20.0);
                }

                // Restore health
                Integer originalH = originalHealth.get(p.getUniqueId());
                p.setHealth(originalH != null ? Math.min(originalH, 20) : 20);

                // Restore inventory
                ItemStack[] originalInv = originalInventories.get(p.getUniqueId());
                if (originalInv != null) {
                    p.getInventory().setContents(originalInv);
                }

                // Teleport back to original location
                Location originalLoc = originalLocations.get(p.getUniqueId());
                if (originalLoc != null) {
                    p.teleport(originalLoc);
                }

                p.sendMessage("§8[§a✅§8] §aKembali ke lokasi awal!");
            }
        }
    }

    private void playLiveEffects(BuckshotPlayer bp) {
        Location loc = getPlayerLocation(bp);
        if (loc != null && loc.getWorld() != null) {
            loc.getWorld().spawnParticle(Particle.EXPLOSION, loc, 1);
            loc.getWorld().spawnParticle(Particle.LAVA, loc.clone().add(0, 0.5, 0), 40, 0.5, 0.5, 0.5, 0.1);
            loc.getWorld().spawnParticle(Particle.SMOKE, loc.clone().add(0, 0.5, 0), 20, 0.3, 0.3, 0.3, 0.05);
        }
    }

    private void playBlankEffects(BuckshotPlayer bp) {
        Location loc = getPlayerLocation(bp);
        if (loc != null && loc.getWorld() != null) {
            loc.getWorld().spawnParticle(Particle.CRIT, loc.clone().add(0, 0.5, 0), 25, 0.3, 0.3, 0.3, 0.05);
            loc.getWorld().spawnParticle(Particle.CLOUD, loc.clone().add(0, 0.5, 0), 15, 0.3, 0.3, 0.3, 0.02);
        }
    }

    private void broadcastHealthStatus() {
        showHealthStatus();
    }

    public void broadcastToPlayers(String message) {
        for (BuckshotPlayer bp : players) {
            Player p = Bukkit.getPlayer(bp.getUuid());
            if (p != null) {
                if (!originalLocations.containsKey(p.getUniqueId())) continue;
                p.sendMessage(message);
            }
        }
    }

    public void giveItems(Player player) {
        player.getInventory().clear();
        ItemStack shotgun = createShotgunItem();
        player.getInventory().setItem(4, shotgun);
    }

    private ItemStack createShotgunItem() {
        ItemStack item = com.buckshot.utils.ItemBuilder.shotgun();
        ItemMeta meta = item.getItemMeta();
        meta.setLore(java.util.Arrays.asList(
            "§7━━━━━━━━━━━━━━━━━━━━━",
            "§f⚫ §7Klik Kanan: §aTembak Diri",
            "§f⚪ §7Klik Kiri: §6Pilih Target",
            "§7━━━━━━━━━━━━━━━━━━━━━",
            "§7Peluru: §c" + getLiveBulletCount() + " §f| §a" + getBlankBulletCount()
        ));
        item.setItemMeta(meta);
        return item;
    }

    private void stopTurnTimer() {
        if (turnTimer != null) {
            turnTimer.cancel();
            turnTimer = null;
        }
    }

    // CRITICAL FIX: Method to refresh shotgun in player's inventory
    public void refreshPlayerShotgun(Player player) {
        if (player == null || !gameActive) return;

        // Find existing shotguns and remove them completely to prevent duplicates
        for (int i = 0; i < player.getInventory().getSize(); i++) {
            ItemStack invItem = player.getInventory().getItem(i);
            if (invItem != null && invItem.hasItemMeta() && invItem.getItemMeta().hasCustomModelData() && 
                invItem.getItemMeta().getCustomModelData() == SHOTGUN_MODEL_DATA) {
                player.getInventory().setItem(i, null);
            }
        }

        // Update shotgun in slot 4 with current bullet counts
        ItemStack shotgun = createShotgunItem();
        player.getInventory().setItem(4, shotgun);

        // Force player to hold slot 4 (shotgun) if they aren't holding it
        if (player.getInventory().getHeldItemSlot() != 4) {
            player.getInventory().setHeldItemSlot(4);
        }
    }

    // Getters
    public void removePlayer(Player player) {
        BuckshotPlayer bp = getBuckshotPlayer(player.getUniqueId());
        if (bp == null) return;
        
        // Restore GameMode FIRST
        GameMode originalGM = originalGameModes.get(player.getUniqueId());
        if (originalGM != null) {
            player.setGameMode(originalGM);
        }

        // Restore player health
        org.bukkit.attribute.AttributeInstance maxHealthAttr = player.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH);
        if (maxHealthAttr != null) {
            maxHealthAttr.setBaseValue(20.0);
        }
        Integer originalH = originalHealth.get(player.getUniqueId());
        player.setHealth(originalH != null ? Math.min(originalH, 20) : 20);
        
        ItemStack[] originalInv = originalInventories.get(player.getUniqueId());
        if (originalInv != null) {
            player.getInventory().setContents(originalInv);
        }
        
        Location originalLoc = originalLocations.get(player.getUniqueId());
        if (originalLoc != null) {
            player.teleport(originalLoc);
        }
        
        BuckshotRoulette.getInstance().getGameManager().removePlayerFromGame(player);
        originalHealth.remove(player.getUniqueId());
        originalInventories.remove(player.getUniqueId());
        originalLocations.remove(player.getUniqueId());
        originalGameModes.remove(player.getUniqueId());
        bp.setHp(0); // Mark as dead
        
        broadcastToPlayers("§8[§c⚠§8] §c" + player.getName() + " §7keluar dari game!");
        
        if (currentPlayer() != null && currentPlayer().getUuid().equals(player.getUniqueId())) {
            stopTurnTimer();
            advanceTurn();
        } else if (getAlivePlayers().size() <= 1) {
            endGame();
        }
    }

    public UUID getGameId() { return gameId; }
    public List<BuckshotPlayer> getPlayers() { return players; }
    public boolean isGameActive() { return gameActive; }
    public int getLiveBulletCount() { return (int) bullets.stream().filter(b -> b).count(); }
    public int getBlankBulletCount() { return (int) bullets.stream().filter(b -> !b).count(); }
    public LinkedList<Boolean> getBullets() { return bullets; }
    public List<ItemType> getCenterItems() { return centerItems; }

    public List<BuckshotPlayer> getAlivePlayers() {
        List<BuckshotPlayer> alive = new ArrayList<>();
        for (BuckshotPlayer bp : players) {
            if (bp.getHp() > 0) {
                if (bp.isBot()) {
                    // Bots don't have real Bukkit Player - always count if alive
                    alive.add(bp);
                } else {
                    Player p = Bukkit.getPlayer(bp.getUuid());
                    if (p != null) {
                        alive.add(bp);
                    }
                }
            }
        }
        return alive;
    }

    public BuckshotPlayer getBuckshotPlayer(UUID uuid) {
        for (BuckshotPlayer bp : players) {
            if (bp.getUuid().equals(uuid)) {
                return bp;
            }
        }
        return null;
    }

    public boolean isPlayerInGame(UUID uuid) {
        return getBuckshotPlayer(uuid) != null;
    }
}
