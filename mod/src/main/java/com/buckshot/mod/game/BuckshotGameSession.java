package com.buckshot.mod.game;

import com.buckshot.mod.network.BuckshotNetwork;
import com.buckshot.mod.network.packet.CameraEffectPacket;
import com.buckshot.mod.network.packet.SyncGameSessionPacket;
import com.buckshot.mod.network.packet.SyncTableItemsPacket;
import com.buckshot.mod.registry.ModItems;
import com.buckshot.mod.registry.ModSounds;
import com.buckshot.mod.block.RouletteTableBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;

import java.util.*;
import java.util.stream.Collectors;

public class BuckshotGameSession {
    public static final int[] SEAT_ASSIGNMENT_ORDER = { 1, 7, 4, 9, 2, 6, 0, 8, 3, 5 };

    public record SeatLocation(double x, double y, double z, float yaw, float pitch) {}

    public static SeatLocation getSeatCoordinates(BlockPos tablePos, int seatIndex) {
        double cx = tablePos.getX() + 0.5;
        double cy = tablePos.getY();
        double cz = tablePos.getZ() + 0.5;

        return switch (seatIndex) {
            case 0 -> new SeatLocation(cx - 1.625, cy, cz - 1.85, 0.0f, 15.0f);
            case 1 -> new SeatLocation(cx - 0.5625, cy, cz - 1.85, 0.0f, 15.0f);
            case 2 -> new SeatLocation(cx + 0.5625, cy, cz - 1.85, 0.0f, 15.0f);
            case 3 -> new SeatLocation(cx + 1.625, cy, cz - 1.85, 0.0f, 15.0f);
            case 4 -> new SeatLocation(cx + 2.75, cy, cz, 90.0f, 15.0f);
            case 5 -> new SeatLocation(cx + 1.625, cy, cz + 1.85, 180.0f, 15.0f);
            case 6 -> new SeatLocation(cx + 0.5625, cy, cz + 1.85, 180.0f, 15.0f);
            case 7 -> new SeatLocation(cx - 0.5625, cy, cz + 1.85, 180.0f, 15.0f);
            case 8 -> new SeatLocation(cx - 1.625, cy, cz + 1.85, 180.0f, 15.0f);
            case 9 -> new SeatLocation(cx - 2.75, cy, cz, -90.0f, 15.0f);
            default -> new SeatLocation(cx, cy, cz - 1.85, 0.0f, 15.0f);
        };
    }

    public int getPlayerSeatIndex(int playerIndex) {
        if (playerIndex < 0 || playerIndex >= SEAT_ASSIGNMENT_ORDER.length) {
            return playerIndex % 10;
        }
        return SEAT_ASSIGNMENT_ORDER[playerIndex];
    }

    private final UUID sessionId;
    private final List<ServerPlayer> players = new ArrayList<>();
    private final Map<UUID, Integer> playerHp = new HashMap<>();
    private final Map<UUID, Integer> playerMaxHp = new HashMap<>();
    private final Map<UUID, Boolean> playerHandcuffed = new HashMap<>();

    private int round = 1;
    private final int maxRounds;
    private final int itemsPerRound;
    private final int startingHp;
    private final boolean allowSolo;
    private int currentTurnIndex = 0;

    private final LinkedList<Boolean> chamber = new LinkedList<>(); // true = LIVE, false = BLANK
    private int totalLive = 0;
    private int totalBlank = 0;

    private boolean isSawedOff = false;
    private boolean isActive = true;

    private final Random random = new Random();

    private final BlockPos tablePos;
    private final net.minecraft.server.level.ServerLevel serverLevel;

    public BuckshotGameSession(UUID sessionId, List<ServerPlayer> initialPlayers) {
        this(sessionId, initialPlayers, null, null, 2, 3, 3, true);
    }

    public BuckshotGameSession(UUID sessionId, List<ServerPlayer> initialPlayers, BlockPos tablePos, net.minecraft.server.level.ServerLevel serverLevel) {
        this(sessionId, initialPlayers, tablePos, serverLevel, 2, 3, 3, true);
    }

    public BuckshotGameSession(UUID sessionId, List<ServerPlayer> initialPlayers, BlockPos tablePos, net.minecraft.server.level.ServerLevel serverLevel,
                               int itemsPerRound, int startingHp, int maxRounds, boolean allowSolo) {
        this.sessionId = sessionId;
        this.tablePos = tablePos;
        this.serverLevel = serverLevel;
        this.itemsPerRound = Math.max(1, Math.min(4, itemsPerRound));
        this.startingHp = Math.max(1, Math.min(6, startingHp));
        this.maxRounds = Math.max(1, Math.min(5, maxRounds));
        this.allowSolo = allowSolo;
        this.players.addAll(initialPlayers);
        for (ServerPlayer p : this.players) {
            playerHp.put(p.getUUID(), this.startingHp);
            playerMaxHp.put(p.getUUID(), this.startingHp);
            playerHandcuffed.put(p.getUUID(), false);
        }
        startRound(1);
    }

    public void teleportPlayersToSeats() {
        if (tablePos == null || serverLevel == null) return;
        for (int i = 0; i < players.size(); i++) {
            ServerPlayer p = players.get(i);
            if (!isAlive(p)) continue;
            int seatIndex = getPlayerSeatIndex(i);
            SeatLocation loc = getSeatCoordinates(tablePos, seatIndex);
            p.teleportTo(serverLevel, loc.x(), loc.y(), loc.z(), loc.yaw(), loc.pitch());

            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20 * 60 * 60, 255, false, false, false));
            p.addEffect(new MobEffectInstance(MobEffects.JUMP, 20 * 60 * 60, 128, false, false, false));
        }
    }

    public void releasePlayer(ServerPlayer p) {
        if (p != null) {
            p.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            p.removeEffect(MobEffects.JUMP);
        }
    }

    public void releaseAllPlayers() {
        for (ServerPlayer p : players) {
            releasePlayer(p);
        }
    }

    public void syncTableToClients() {
        if (serverLevel == null || tablePos == null) return;
        if (serverLevel.getBlockEntity(tablePos) instanceof RouletteTableBlockEntity te) {
            SyncTableItemsPacket pkt = new SyncTableItemsPacket(tablePos, te.getCenterShotgun(), te.getTrayItems());
            for (ServerPlayer p : players) {
                BuckshotNetwork.sendToPlayer(pkt, p);
            }
            BuckshotNetwork.sendToAllAround(pkt, serverLevel, tablePos, 48.0);
        }
    }

    public void cleanup() {
        releaseAllPlayers();
        if (serverLevel != null && tablePos != null &&
                serverLevel.getBlockEntity(tablePos) instanceof RouletteTableBlockEntity te) {
            te.setCenterShotgun(ItemStack.EMPTY);
            for (int i = 0; i < 10; i++) {
                te.setSeatItems(i, Collections.emptyList());
            }
            syncTableToClients();
        }
        for (ServerPlayer p : players) {
            if (p != null) {
                p.getInventory().clearContent();
            }
        }
    }

    public void startRound(int roundNum) {
        this.round = roundNum;
        int maxHp = this.startingHp;

        for (ServerPlayer p : getAlivePlayers()) {
            playerMaxHp.put(p.getUUID(), maxHp);
            playerHp.put(p.getUUID(), maxHp);
            playerHandcuffed.put(p.getUUID(), false);
        }

        teleportPlayersToSeats();
        distributeItems();
        loadNewChamber();
        broadcastMessage("§e[Round " + round + "/" + maxRounds + "] §fAll players start with §b" + maxHp + " Defibrillator Charges§f!");
        syncAll();
        syncTableToClients();
    }

    private void distributeItems() {
        RouletteTableBlockEntity tableEntity = null;
        if (serverLevel != null && tablePos != null && serverLevel.getBlockEntity(tablePos) instanceof RouletteTableBlockEntity te) {
            tableEntity = te;
            tableEntity.triggerDispenseAnimation();
            tableEntity.setCenterShotgun(new ItemStack(ModItems.SHOTGUN.get()));
        }

        for (int i = 0; i < players.size(); i++) {
            ServerPlayer p = players.get(i);
            if (!isAlive(p)) continue;

            int seatIndex = getPlayerSeatIndex(i);

            p.getInventory().clearContent();
            p.getInventory().add(new ItemStack(ModItems.SHOTGUN.get()));

            List<ItemStack> seatItems = new ArrayList<>();
            int itemCount = Math.max(1, Math.min(4, itemsPerRound));
            for (int j = 0; j < itemCount; j++) {
                ItemStack item = getRandomTacticalItem();
                p.getInventory().add(item);
                seatItems.add(item);
            }

            if (tableEntity != null) {
                tableEntity.setSeatItems(seatIndex, seatItems);
            }
        }
    }

    private ItemStack getRandomTacticalItem() {
        int r = random.nextInt(9);
        return switch (r) {
            case 0 -> new ItemStack(ModItems.MAGNIFYING_GLASS.get());
            case 1 -> new ItemStack(ModItems.CIGARETTE.get());
            case 2 -> new ItemStack(ModItems.BEER.get());
            case 3 -> new ItemStack(ModItems.HANDCUFFS.get());
            case 4 -> new ItemStack(ModItems.HANDSAW.get());
            case 5 -> new ItemStack(ModItems.BURNER_PHONE.get());
            case 6 -> new ItemStack(ModItems.INVERTER.get());
            case 7 -> new ItemStack(ModItems.ADRENALINE.get());
            default -> new ItemStack(ModItems.EXPIRED_MEDICINE.get());
        };
    }

    public void loadNewChamber() {
        chamber.clear();
        isSawedOff = false;

        int totalShells = switch (round) {
            case 1 -> 3 + random.nextInt(3); // 3-5 shells
            case 2 -> 5 + random.nextInt(3); // 5-7 shells
            default -> 6 + random.nextInt(3); // 6-8 shells
        };

        totalLive = Math.max(1, totalShells / 2);
        totalBlank = totalShells - totalLive;

        List<Boolean> list = new ArrayList<>();
        for (int i = 0; i < totalLive; i++) list.add(true);
        for (int i = 0; i < totalBlank; i++) list.add(false);
        Collections.shuffle(list);

        chamber.addAll(list);
        broadcastMessage("§7[Dealer Table] Loaded §c" + totalLive + " LIVE §7and §9" + totalBlank + " BLANK §7shells into the shotgun.");
    }

    public void shootSelf(ServerPlayer shooter) {
        if (!isActive || chamber.isEmpty() || !isShooterTurn(shooter)) return;

        boolean isLive = chamber.pollFirst();
        int damage = isSawedOff ? 2 : 1;
        isSawedOff = false;

        UUID sId = shooter.getUUID();

        if (isLive) {
            int current = playerHp.getOrDefault(sId, 1);
            int updated = Math.max(0, current - damage);
            playerHp.put(sId, updated);

            shooter.level().playSound(null, shooter.getX(), shooter.getY(), shooter.getZ(),
                    ModSounds.SHOTGUN_FIRE.get(), SoundSource.PLAYERS, 1.0f, 1.0f);

            BuckshotNetwork.sendToPlayer(new CameraEffectPacket(CameraEffectPacket.EffectType.SHOT_LIVE_SELF), shooter);
            broadcastMessage("§c" + shooter.getName().getString() + " §7shot themselves with a §cLIVE SHELL§7! (-" + damage + " Charges)");

            if (updated <= 0) {
                eliminatePlayer(shooter);
            }
            if (isActive) passTurn();
        } else {
            shooter.level().playSound(null, shooter.getX(), shooter.getY(), shooter.getZ(),
                    ModSounds.SHOTGUN_EMPTY.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
            BuckshotNetwork.sendToPlayer(new CameraEffectPacket(CameraEffectPacket.EffectType.SHOT_BLANK_SELF), shooter);
            broadcastMessage("§a" + shooter.getName().getString() + " §7shot themselves with a §9BLANK§7! §eEXTRA TURN!");
            // Keeps turn!
            syncAll();
        }

        checkChamberEmptyOrAdvanceRound();
        syncAll();
    }

    public void shootTarget(ServerPlayer shooter, ServerPlayer target) {
        if (!isActive || chamber.isEmpty() || !isShooterTurn(shooter)) return;
        if (target.equals(shooter) || !isAlive(target)) {
            shootSelf(shooter);
            return;
        }

        boolean isLive = chamber.pollFirst();
        int damage = isSawedOff ? 2 : 1;
        isSawedOff = false;

        UUID tId = target.getUUID();

        if (isLive) {
            int current = playerHp.getOrDefault(tId, 1);
            int updated = Math.max(0, current - damage);
            playerHp.put(tId, updated);

            shooter.level().playSound(null, shooter.getX(), shooter.getY(), shooter.getZ(),
                    ModSounds.SHOTGUN_FIRE.get(), SoundSource.PLAYERS, 1.0f, 1.0f);

            BuckshotNetwork.sendToPlayer(new CameraEffectPacket(CameraEffectPacket.EffectType.RECOIL), shooter);
            BuckshotNetwork.sendToPlayer(new CameraEffectPacket(CameraEffectPacket.EffectType.SHOT_LIVE_OPPONENT), target);

            broadcastMessage("§c" + shooter.getName().getString() + " §7shot §c" + target.getName().getString() +
                    " §7with a §cLIVE SHELL§7! (-" + damage + " Charges)");

            if (updated <= 0) {
                eliminatePlayer(target);
            }
        } else {
            shooter.level().playSound(null, shooter.getX(), shooter.getY(), shooter.getZ(),
                    ModSounds.SHOTGUN_EMPTY.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
            broadcastMessage("§7*Click*... It was a §9BLANK§7 shot at " + target.getName().getString() + ".");
        }

        if (isActive) passTurn();

        checkChamberEmptyOrAdvanceRound();
        syncAll();
    }

    private void removeTableItem(ServerPlayer player, net.minecraft.world.item.Item item) {
        int playerIdx = players.indexOf(player);
        if (playerIdx == -1) return;
        int seat = getPlayerSeatIndex(playerIdx);
        if (serverLevel != null && tablePos != null &&
                serverLevel.getBlockEntity(tablePos) instanceof RouletteTableBlockEntity te) {
            for (int slot = 0; slot < 4; slot++) {
                if (te.getSeatItem(seat, slot).is(item)) {
                    te.removeSeatItem(seat, slot);
                    syncTableToClients();
                    break;
                }
            }
        }
    }

    public void useCigarette(ServerPlayer player) {
        if (!isShooterTurn(player)) return;
        UUID pId = player.getUUID();
        int max = playerMaxHp.getOrDefault(pId, 3);
        int current = playerHp.getOrDefault(pId, 1);
        if (current < max) {
            playerHp.put(pId, current + 1);
            broadcastMessage("§a" + player.getName().getString() + " §7smoked a cigarette (+1 Charge).");
        }
        removeTableItem(player, ModItems.CIGARETTE.get());
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                ModSounds.CIGARETTE_SMOKE.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
        syncAll();
    }

    public void useBeer(ServerPlayer player) {
        if (!isShooterTurn(player) || chamber.isEmpty()) return;
        boolean ejected = chamber.pollFirst();
        removeTableItem(player, ModItems.BEER.get());
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                ModSounds.BEER_DRINK.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                ModSounds.SHOTGUN_PUMP.get(), SoundSource.PLAYERS, 1.0f, 1.0f);

        broadcastMessage("§6" + player.getName().getString() + " §7chugged a beer and ejected a " +
                (ejected ? "§cLIVE" : "§9BLANK") + " §7shell!");

        if (chamber.isEmpty()) loadNewChamber();
        syncAll();
    }

    public void useHandsaw(ServerPlayer player) {
        if (!isShooterTurn(player)) return;
        this.isSawedOff = true;
        removeTableItem(player, ModItems.HANDSAW.get());
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                ModSounds.HANDSAW_CUT.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
        broadcastMessage("§c" + player.getName().getString() + " §7sawed off the shotgun barrel! (Next shot x2 DAMAGE)");
        syncAll();
    }

    public void useInverter(ServerPlayer player) {
        if (!isShooterTurn(player) || chamber.isEmpty()) return;
        boolean current = chamber.pollFirst();
        chamber.addFirst(!current);
        removeTableItem(player, ModItems.INVERTER.get());
        broadcastMessage("§d" + player.getName().getString() + " §7flipped the polarity inverter! (Shell inverted)");
        syncAll();
    }

    public void useHandcuffs(ServerPlayer player, ServerPlayer target) {
        if (!isShooterTurn(player) || target.equals(player)) return;
        playerHandcuffed.put(target.getUUID(), true);
        broadcastMessage("§e" + player.getName().getString() + " §7handcuffed §e" + target.getName().getString() + "§7! (Skips next turn)");
        syncAll();
    }

    public Boolean peekCurrentShell(ServerPlayer player) {
        if (!isShooterTurn(player)) return null;
        return chamber.peekFirst();
    }

    private void checkChamberEmptyOrAdvanceRound() {
        if (chamber.isEmpty() && isActive) {
            if (round < maxRounds) {
                broadcastMessage("§6[Table] Chamber empty! Advancing to next round...");
                startRound(round + 1);
            } else {
                if (players.size() == 1) {
                    broadcastMessage("§6★ ★ ★ SOLO PRACTICE COMPLETE! §e" + players.get(0).getName().getString() + " §6SURVIVED ALL " + maxRounds + " ROUNDS! ★ ★ ★");
                    isActive = false;
                    cleanup();
                    GameManager.endSession(sessionId);
                } else {
                    loadNewChamber();
                }
            }
        }
    }

    public void passTurn() {
        List<ServerPlayer> alive = getAlivePlayers();
        if (alive.isEmpty()) {
            checkVictory();
            return;
        }

        if (players.size() > 1 && alive.size() <= 1) {
            checkVictory();
            return;
        }

        // Advance clockwise
        int attempts = 0;
        do {
            currentTurnIndex = (currentTurnIndex + 1) % players.size();
            attempts++;
        } while (!isAlive(players.get(currentTurnIndex)) && attempts < players.size() * 2);

        ServerPlayer next = getCurrentPlayer();
        if (next != null) {
            if (playerHandcuffed.getOrDefault(next.getUUID(), false)) {
                playerHandcuffed.put(next.getUUID(), false);
                broadcastMessage("§e" + next.getName().getString() + " is handcuffed! Skipping turn...");
                passTurn();
                return;
            }
            broadcastMessage("§a►► It is now §e" + next.getName().getString() + "'s §aturn! ◄◄");
        }
        syncAll();
    }

    private void eliminatePlayer(ServerPlayer player) {
        releasePlayer(player);
        BuckshotNetwork.sendToPlayer(new CameraEffectPacket(CameraEffectPacket.EffectType.GAME_OVER), player);
        broadcastMessage("§4☠ FLATLINE! §c" + player.getName().getString() + " §7has been eliminated from the table!");
        checkVictory();
    }

    private void checkVictory() {
        List<ServerPlayer> alive = getAlivePlayers();
        if (alive.isEmpty()) {
            broadcastMessage("§4Everyone flatlined! No survivors.");
            isActive = false;
            cleanup();
            GameManager.endSession(sessionId);
        } else if (players.size() > 1 && alive.size() == 1) {
            ServerPlayer winner = alive.get(0);
            broadcastMessage("§6★ ★ ★ VICTORY! §e" + winner.getName().getString() + " §6SURVIVED BUCKSHOT ROULETTE! ★ ★ ★");
            isActive = false;
            cleanup();
            GameManager.endSession(sessionId);
        }
    }

    public void syncAll() {
        int liveCount = (int) chamber.stream().filter(b -> b).count();
        int blankCount = chamber.size() - liveCount;
        ServerPlayer currentP = getCurrentPlayer();
        String currentTurnName = currentP != null ? currentP.getName().getString() : "Unknown";

        for (ServerPlayer p : players) {
            int hp = playerHp.getOrDefault(p.getUUID(), 0);
            int maxHp = playerMaxHp.getOrDefault(p.getUUID(), 3);
            boolean isMyTurn = p.equals(currentP);

            BuckshotNetwork.sendToPlayer(new SyncGameSessionPacket(
                    hp, maxHp, liveCount, blankCount,
                    isMyTurn, isSawedOff, round, currentTurnName, getAliveCount()
            ), p);
        }
    }

    public void broadcastMessage(String msg) {
        Component text = Component.literal(msg);
        for (ServerPlayer p : players) {
            p.sendSystemMessage(text);
        }
    }

    public List<ServerPlayer> getAlivePlayers() {
        return players.stream().filter(this::isAlive).collect(Collectors.toList());
    }

    public boolean isAlive(ServerPlayer p) {
        return p != null && p.isAlive() && playerHp.getOrDefault(p.getUUID(), 0) > 0;
    }

    public boolean isShooterTurn(ServerPlayer shooter) {
        ServerPlayer current = getCurrentPlayer();
        return current != null && current.getUUID().equals(shooter.getUUID());
    }

    public boolean isPlayerTurn(ServerPlayer player) {
        return isShooterTurn(player);
    }

    public boolean isSawedOff() {
        return isSawedOff;
    }

    public BlockPos getTablePos() {
        return tablePos;
    }

    public ServerPlayer getCurrentPlayer() {
        if (currentTurnIndex >= 0 && currentTurnIndex < players.size()) {
            return players.get(currentTurnIndex);
        }
        return null;
    }

    public int getRound() { return round; }
    public int getMaxRounds() { return maxRounds; }
    public int getAliveCount() { return getAlivePlayers().size(); }
    public List<ServerPlayer> getPlayers() { return players; }
    public LinkedList<Boolean> getChamber() { return chamber; }
    public boolean isActive() { return isActive; }
    public UUID getSessionId() { return sessionId; }
}
