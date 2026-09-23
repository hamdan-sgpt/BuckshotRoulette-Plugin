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
            case 0 -> new SeatLocation(cx - 2.36, cy, cz - 2.45, 0.0f, 15.0f);
            case 1 -> new SeatLocation(cx - 0.82, cy, cz - 2.45, 0.0f, 15.0f);
            case 2 -> new SeatLocation(cx + 0.82, cy, cz - 2.45, 0.0f, 15.0f);
            case 3 -> new SeatLocation(cx + 2.36, cy, cz - 2.45, 0.0f, 15.0f);
            case 4 -> new SeatLocation(cx + 4.05, cy, cz, 90.0f, 15.0f);
            case 5 -> new SeatLocation(cx + 2.36, cy, cz + 2.45, 180.0f, 15.0f);
            case 6 -> new SeatLocation(cx + 0.82, cy, cz + 2.45, 180.0f, 15.0f);
            case 7 -> new SeatLocation(cx - 0.82, cy, cz + 2.45, 180.0f, 15.0f);
            case 8 -> new SeatLocation(cx - 2.36, cy, cz + 2.45, 180.0f, 15.0f);
            case 9 -> new SeatLocation(cx - 4.05, cy, cz, -90.0f, 15.0f);
            default -> new SeatLocation(cx, cy, cz - 2.45, 0.0f, 15.0f);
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

    // Solo mode support (Player vs Dealer)
    private boolean isSoloMode = false;
    private int dealerHp = 3;
    private int dealerMaxHp = 3;
    private boolean isDealerTurn = false;
    private int dealerActionDelay = 0;
    private boolean dealerHandcuffed = false;
    private com.buckshot.mod.entity.DealerEntity soloDealer = null;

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
        this.isSoloMode = (this.players.size() == 1);
        this.dealerHp = this.startingHp;
        this.dealerMaxHp = this.startingHp;
        for (ServerPlayer p : this.players) {
            playerHp.put(p.getUUID(), this.startingHp);
            playerMaxHp.put(p.getUUID(), this.startingHp);
            playerHandcuffed.put(p.getUUID(), false);
        }
        startRound(1);
    }

    public void tick() {
        if (!isActive) return;
        if (isSoloMode && isDealerTurn) {
            if (dealerActionDelay > 0) {
                dealerActionDelay--;
                if (dealerActionDelay == 0) {
                    executeDealerTurn();
                }
            }
        }
    }

    public net.minecraft.server.level.ServerLevel getServerLevel() {
        return serverLevel;
    }

    private final Map<UUID, SeatLocation> playerSeatLocations = new HashMap<>();

    public SeatLocation getPlayerSeatLocation(UUID playerId) {
        return playerSeatLocations.get(playerId);
    }

    public void teleportPlayersToSeats() {
        if (tablePos == null || serverLevel == null) return;
        for (int i = 0; i < players.size(); i++) {
            ServerPlayer p = players.get(i);
            if (!isAlive(p)) continue;
            int seatIndex = getPlayerSeatIndex(i);
            SeatLocation loc = getSeatCoordinates(tablePos, seatIndex);
            playerSeatLocations.put(p.getUUID(), loc);
            p.teleportTo(serverLevel, loc.x(), loc.y(), loc.z(), loc.yaw(), loc.pitch());
            p.setDeltaMovement(0, 0, 0);
            // No slowness effect! Player movement input is cancelled cleanly client-side.
        }
        if (isSoloMode && serverLevel != null) {
            SeatLocation dealerSeat = getSeatCoordinates(tablePos, 7);
            if (soloDealer == null || !soloDealer.isAlive()) {
                soloDealer = new com.buckshot.mod.entity.DealerEntity(com.buckshot.mod.registry.ModEntities.DEALER.get(), serverLevel);
                soloDealer.moveTo(dealerSeat.x(), dealerSeat.y(), dealerSeat.z(), dealerSeat.yaw(), dealerSeat.pitch());
                soloDealer.setYHeadRot(dealerSeat.yaw());
                soloDealer.setYBodyRot(dealerSeat.yaw());
                serverLevel.addFreshEntity(soloDealer);
            } else {
                soloDealer.moveTo(dealerSeat.x(), dealerSeat.y(), dealerSeat.z(), dealerSeat.yaw(), dealerSeat.pitch());
                soloDealer.setYHeadRot(dealerSeat.yaw());
                soloDealer.setYBodyRot(dealerSeat.yaw());
            }
        }
    }

    public void releasePlayer(ServerPlayer p) {
        if (p != null) {
            playerSeatLocations.remove(p.getUUID());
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
        if (soloDealer != null) {
            soloDealer.discard();
            soloDealer = null;
        }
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
                if (p.getMainHandItem().is(ModItems.SHOTGUN.get())) {
                    p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                }
                for (int slot = 0; slot < p.getInventory().getContainerSize(); slot++) {
                    ItemStack item = p.getInventory().getItem(slot);
                    if (!item.isEmpty() && (item.is(ModItems.SHOTGUN.get()) || item.is(ModItems.BEER.get()) ||
                            item.is(ModItems.CIGARETTE.get()) || item.is(ModItems.HANDSAW.get()) ||
                            item.is(ModItems.HANDCUFFS.get()) || item.is(ModItems.MAGNIFYING_GLASS.get()) ||
                            item.is(ModItems.INVERTER.get()) || item.is(ModItems.BURNER_PHONE.get()) ||
                            item.is(ModItems.ADRENALINE.get()) || item.is(ModItems.EXPIRED_MEDICINE.get()))) {
                        p.getInventory().setItem(slot, ItemStack.EMPTY);
                    }
                }
                BuckshotNetwork.sendToPlayer(new SyncGameSessionPacket(
                        0, 3, 0, 0, false, false, 0, "Match Ended", 0
                ), p);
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

        if (isSoloMode) {
            this.dealerHp = maxHp;
            this.dealerMaxHp = maxHp;
            this.isDealerTurn = false;
            this.dealerActionDelay = 0;
            this.dealerHandcuffed = false;
        }

        teleportPlayersToSeats();
        distributeItems();
        loadNewChamber();
        if (isSoloMode) {
            broadcastMessage("§e[Round " + round + "/" + maxRounds + "] §fPlayer vs §4DEALER§f! Both start with §b" + maxHp + " Charges§f!");
        } else {
            broadcastMessage("§e[Round " + round + "/" + maxRounds + "] §fAll players start with §b" + maxHp + " Defibrillator Charges§f!");
        }
        currentTurnIndex = 0;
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

            // Empty hands! Players do not hold shotgun or items directly.
            p.getInventory().clearContent();

            List<ItemStack> seatItems = new ArrayList<>();
            int itemCount = Math.max(1, Math.min(4, itemsPerRound));
            for (int j = 0; j < itemCount; j++) {
                ItemStack item = getRandomTacticalItem();
                seatItems.add(item);
            }

            if (tableEntity != null) {
                tableEntity.setSeatItems(seatIndex, seatItems);
            }
        }

        if (isSoloMode && tableEntity != null) {
            List<ItemStack> dealerItems = new ArrayList<>();
            int itemCount = Math.max(1, Math.min(4, itemsPerRound));
            for (int j = 0; j < itemCount; j++) {
                dealerItems.add(getRandomTacticalItem());
            }
            tableEntity.setSeatItems(7, dealerItems); // Seat 7 is Dealer
        }

        syncTableToClients();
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
                if (isSoloMode) {
                    broadcastMessage("§4☠ FLATLINE! §cYou were defeated by the Dealer!");
                    shooter.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                    if (serverLevel != null && tablePos != null &&
                            serverLevel.getBlockEntity(tablePos) instanceof RouletteTableBlockEntity te) {
                        te.setCenterShotgun(new ItemStack(ModItems.SHOTGUN.get()));
                    }
                    syncTableToClients();
                    isActive = false;
                    cleanup();
                    GameManager.endSession(sessionId);
                    return;
                }
            }
            if (isActive) passTurn();
        } else {
            shooter.level().playSound(null, shooter.getX(), shooter.getY(), shooter.getZ(),
                    ModSounds.SHOTGUN_EMPTY.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
            BuckshotNetwork.sendToPlayer(new CameraEffectPacket(CameraEffectPacket.EffectType.SHOT_BLANK_SELF), shooter);
            broadcastMessage("§a" + shooter.getName().getString() + " §7shot themselves with a §9BLANK§7! §eEXTRA TURN!");
        }

        // Empty shooter's hand and place shotgun back onto cradle
        shooter.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        if (serverLevel != null && tablePos != null &&
                serverLevel.getBlockEntity(tablePos) instanceof RouletteTableBlockEntity te) {
            te.setCenterShotgun(new ItemStack(ModItems.SHOTGUN.get()));
        }
        syncTableToClients();

        checkChamberEmptyOrAdvanceRound();
        syncAll();
    }

    public void shootTarget(ServerPlayer shooter, ServerPlayer target) {
        if (!isActive || chamber.isEmpty() || !isShooterTurn(shooter)) return;

        boolean isLive = chamber.pollFirst();
        int damage = isSawedOff ? 2 : 1;
        isSawedOff = false;

        if (isSoloMode) {
            // Target is the Dealer
            if (isLive) {
                dealerHp = Math.max(0, dealerHp - damage);
                if (soloDealer != null && soloDealer.isAlive()) {
                    soloDealer.hurt(serverLevel.damageSources().playerAttack(shooter), (float) damage);
                }
                shooter.level().playSound(null, shooter.getX(), shooter.getY(), shooter.getZ(),
                        ModSounds.SHOTGUN_FIRE.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
                BuckshotNetwork.sendToPlayer(new CameraEffectPacket(CameraEffectPacket.EffectType.RECOIL), shooter);
                broadcastMessage("§c" + shooter.getName().getString() + " §7shot the §4DEALER §7with a §cLIVE SHELL§7! (-" + damage + " Charges, Dealer HP: " + dealerHp + "/" + dealerMaxHp + ")");

                shooter.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                if (serverLevel != null && tablePos != null &&
                        serverLevel.getBlockEntity(tablePos) instanceof RouletteTableBlockEntity te) {
                    te.setCenterShotgun(new ItemStack(ModItems.SHOTGUN.get()));
                }
                syncTableToClients();

                if (dealerHp <= 0) {
                    if (soloDealer != null) {
                        soloDealer.discard();
                        soloDealer = null;
                    }
                    broadcastMessage("§a⚡ DEALER WAS DEFIBRILLATED! ⚡");
                    if (round < maxRounds) {
                        broadcastMessage("§6Advancing to Round " + (round + 1) + "...");
                        startRound(round + 1);
                        return;
                    } else {
                        broadcastMessage("§6★ ★ ★ VICTORY! §e" + shooter.getName().getString() + " §6DEFEATED THE DEALER IN ALL " + maxRounds + " ROUNDS! ★ ★ ★");
                        isActive = false;
                        cleanup();
                        GameManager.endSession(sessionId);
                        return;
                    }
                }
            } else {
                shooter.level().playSound(null, shooter.getX(), shooter.getY(), shooter.getZ(),
                        ModSounds.SHOTGUN_EMPTY.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
                broadcastMessage("§7*Click*... It was a §9BLANK§7 shot at the Dealer.");

                shooter.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                if (serverLevel != null && tablePos != null &&
                        serverLevel.getBlockEntity(tablePos) instanceof RouletteTableBlockEntity te) {
                    te.setCenterShotgun(new ItemStack(ModItems.SHOTGUN.get()));
                }
                syncTableToClients();
            }

            passTurn();
            checkChamberEmptyOrAdvanceRound();
            syncAll();
            return;
        }

        // Multiplayer mode:
        if (target == null || !isAlive(target)) {
            for (ServerPlayer p : players) {
                if (!p.equals(shooter) && isAlive(p)) {
                    target = p;
                    break;
                }
            }
        }

        if (target == null || target.equals(shooter) || !isAlive(target)) {
            shootSelf(shooter);
            return;
        }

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

        shooter.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        if (serverLevel != null && tablePos != null &&
                serverLevel.getBlockEntity(tablePos) instanceof RouletteTableBlockEntity te) {
            te.setCenterShotgun(new ItemStack(ModItems.SHOTGUN.get()));
        }
        syncTableToClients();

        if (isActive) passTurn();
        checkChamberEmptyOrAdvanceRound();
        syncAll();
    }

    public net.minecraft.world.InteractionResult handleTableClick(ServerPlayer player, net.minecraft.world.phys.BlockHitResult hit) {
        if (!isActive || serverLevel == null || tablePos == null) return net.minecraft.world.InteractionResult.PASS;

        RouletteTableBlockEntity te = null;
        if (serverLevel.getBlockEntity(tablePos) instanceof RouletteTableBlockEntity tableEntity) {
            te = tableEntity;
        }
        if (te == null) return net.minecraft.world.InteractionResult.PASS;

        int playerIdx = players.indexOf(player);
        if (playerIdx == -1) {
            player.sendSystemMessage(Component.literal("§c[Table] You are not a registered player in this match."));
            return net.minecraft.world.InteractionResult.SUCCESS;
        }

        // Click coordinates relative to table center
        double hitX = hit.getLocation().x - (tablePos.getX() + 0.5);
        double hitZ = hit.getLocation().z - (tablePos.getZ() + 0.5);

        // Convert world hit coordinates to model space by unscaling 1.45x
        double localX = hitX / 1.45;
        double localZ = hitZ / 1.45;

        // If player is already holding the shotgun:
        if (player.getMainHandItem().is(ModItems.SHOTGUN.get())) {
            if (!isShooterTurn(player)) {
                player.sendSystemMessage(Component.literal("§c[Table] It's not your turn!"));
                return net.minecraft.world.InteractionResult.SUCCESS;
            }

            // Click cradle? Put back
            if (Math.abs(localX) <= 0.85 && Math.abs(localZ) <= 0.40 && !player.isShiftKeyDown()) {
                player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                te.setCenterShotgun(new ItemStack(ModItems.SHOTGUN.get()));
                player.sendSystemMessage(Component.literal("§7[Table] Shotgun placed back on the cradle."));
                syncTableToClients();
                return net.minecraft.world.InteractionResult.SUCCESS;
            }

            // Shift+Click table: shoot self!
            if (player.isShiftKeyDown()) {
                shootSelf(player);
                return net.minecraft.world.InteractionResult.SUCCESS;
            }

            // Click table forward: shoot target / dealer!
            shootTarget(player, null);
            return net.minecraft.world.InteractionResult.SUCCESS;
        }

        // 1. Center Shotgun Cradle (-0.85 to +0.85 X, -0.40 to +0.40 Z)
        if (Math.abs(localX) <= 0.85 && Math.abs(localZ) <= 0.40) {
            if (!isShooterTurn(player)) {
                String turnHolder = isSoloMode ? (isDealerTurn ? "Dealer" : player.getName().getString()) : (getCurrentPlayer() != null ? getCurrentPlayer().getName().getString() : "opponent");
                player.sendSystemMessage(Component.literal("§c[Table] It's not your turn! Wait for " + turnHolder + "."));
                return net.minecraft.world.InteractionResult.SUCCESS;
            }

            // Pick up the shotgun from the cradle
            if (!te.getCenterShotgun().isEmpty()) {
                te.setCenterShotgun(ItemStack.EMPTY);
                player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(ModItems.SHOTGUN.get()));
                player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                        ModSounds.SHOTGUN_PUMP.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
                player.sendSystemMessage(Component.literal("§e[Shotgun Taken] §aClick the table or opponent to shoot! §eShift+Click to shoot yourself!"));
                syncTableToClients();
                return net.minecraft.world.InteractionResult.SUCCESS;
            } else {
                player.sendSystemMessage(Component.literal("§c[Table] Shotgun is already in someone's hands!"));
                return net.minecraft.world.InteractionResult.SUCCESS;
            }
        }

        // 2. Player Seat Trays
        int mySeatIndex = getPlayerSeatIndex(playerIdx);

        int clickedSeat = -1;
        double minSeatDist = Double.MAX_VALUE;
        for (int s = 0; s < 10; s++) {
            double sx = RouletteTableBlockEntity.SEAT_OFFSETS[s][0];
            double sz = RouletteTableBlockEntity.SEAT_OFFSETS[s][1];
            double d = Math.hypot(localX - sx, localZ - sz);
            if (d < minSeatDist) {
                minSeatDist = d;
                clickedSeat = s;
            }
        }

        if (clickedSeat != -1 && minSeatDist < 0.70) {
            if (clickedSeat != mySeatIndex) {
                player.sendSystemMessage(Component.literal("§c[Table] That is not your tray!"));
                return net.minecraft.world.InteractionResult.SUCCESS;
            }

            if (!isShooterTurn(player)) {
                player.sendSystemMessage(Component.literal("§c[Table] You can only use items during your turn!"));
                return net.minecraft.world.InteractionResult.SUCCESS;
            }

            double sx = RouletteTableBlockEntity.SEAT_OFFSETS[clickedSeat][0];
            double sz = RouletteTableBlockEntity.SEAT_OFFSETS[clickedSeat][1];
            boolean isEastWest = (clickedSeat == 4 || clickedSeat == 9);

            int clickedSlot = 0;
            double minSlotDiff = Double.MAX_VALUE;
            for (int slot = 0; slot < 4; slot++) {
                double slotOffset = (slot - 1.5) * 0.22;
                double diff = isEastWest ? Math.abs((localZ - sz) - slotOffset) : Math.abs((localX - sx) - slotOffset);
                if (diff < minSlotDiff) {
                    minSlotDiff = diff;
                    clickedSlot = slot;
                }
            }

            ItemStack itemToUse = te.getSeatItem(mySeatIndex, clickedSlot);
            if (itemToUse.isEmpty()) {
                for (int slot = 0; slot < 4; slot++) {
                    ItemStack test = te.getSeatItem(mySeatIndex, slot);
                    if (!test.isEmpty()) {
                        itemToUse = test;
                        clickedSlot = slot;
                        break;
                    }
                }
            }

            if (itemToUse.isEmpty()) {
                player.sendSystemMessage(Component.literal("§7[Table] Your tray is empty!"));
                return net.minecraft.world.InteractionResult.SUCCESS;
            }

            executeItemFromTable(player, mySeatIndex, clickedSlot, itemToUse);
            return net.minecraft.world.InteractionResult.SUCCESS;
        }

        return net.minecraft.world.InteractionResult.PASS;
    }

    private void executeItemFromTable(ServerPlayer player, int seatIndex, int slotIndex, ItemStack item) {
        var itemType = item.getItem();
        RouletteTableBlockEntity te = (RouletteTableBlockEntity) serverLevel.getBlockEntity(tablePos);
        if (te == null) return;

        if (itemType == ModItems.BEER.get()) {
            if (chamber.isEmpty()) return;
            boolean ejected = chamber.pollFirst();
            te.removeSeatItem(seatIndex, slotIndex);
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.BEER_DRINK.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.SHOTGUN_PUMP.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
            broadcastMessage("§6" + player.getName().getString() + " §7chugged a beer and ejected a " +
                    (ejected ? "§cLIVE" : "§9BLANK") + " §7shell!");
            if (chamber.isEmpty()) loadNewChamber();
            syncAll();
            syncTableToClients();
        } else if (itemType == ModItems.CIGARETTE.get()) {
            UUID pId = player.getUUID();
            int max = playerMaxHp.getOrDefault(pId, 3);
            int current = playerHp.getOrDefault(pId, 1);
            if (current < max) {
                playerHp.put(pId, current + 1);
                broadcastMessage("§a" + player.getName().getString() + " §7smoked a cigarette (+1 Charge).");
            } else {
                broadcastMessage("§7" + player.getName().getString() + " §7smoked a cigarette (Already at max HP).");
            }
            te.removeSeatItem(seatIndex, slotIndex);
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.CIGARETTE_SMOKE.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
            syncAll();
            syncTableToClients();
        } else if (itemType == ModItems.HANDSAW.get()) {
            this.isSawedOff = true;
            te.removeSeatItem(seatIndex, slotIndex);
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.HANDSAW_CUT.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
            broadcastMessage("§c" + player.getName().getString() + " §7sawed off the shotgun barrel! (Next shot x2 DAMAGE)");
            syncAll();
            syncTableToClients();
        } else if (itemType == ModItems.INVERTER.get()) {
            if (chamber.isEmpty()) return;
            boolean current = chamber.pollFirst();
            chamber.addFirst(!current);
            te.removeSeatItem(seatIndex, slotIndex);
            broadcastMessage("§d" + player.getName().getString() + " §7flipped the polarity inverter! (Shell inverted)");
            syncAll();
            syncTableToClients();
        } else if (itemType == ModItems.MAGNIFYING_GLASS.get()) {
            Boolean current = peekCurrentShell(player);
            if (current != null) {
                player.sendSystemMessage(Component.literal("§e[Magnifying Glass] §7Current shell in chamber is: " +
                        (current ? "§c§lLIVE 🔴" : "§9§lBLANK 🔵")));
            }
            te.removeSeatItem(seatIndex, slotIndex);
            syncTableToClients();
        } else if (itemType == ModItems.HANDCUFFS.get()) {
            if (isSoloMode) {
                dealerHandcuffed = true;
                broadcastMessage("§e" + player.getName().getString() + " §7handcuffed §4Dealer§7! (Dealer skips next turn)");
            } else {
                ServerPlayer target = getNextOpponent(player);
                if (target != null) {
                    playerHandcuffed.put(target.getUUID(), true);
                    broadcastMessage("§e" + player.getName().getString() + " §7handcuffed §e" + target.getName().getString() + "§7! (Skips next turn)");
                }
            }
            te.removeSeatItem(seatIndex, slotIndex);
            syncAll();
            syncTableToClients();
        } else if (itemType == ModItems.BURNER_PHONE.get()) {
            if (chamber.size() >= 2) {
                int peekIdx = random.nextInt(chamber.size());
                boolean shell = chamber.get(peekIdx);
                player.sendSystemMessage(Component.literal("§b[Burner Phone] §7Shell #" + (peekIdx + 1) + " is " +
                        (shell ? "§cLIVE 🔴" : "§9BLANK 🔵") + "§7."));
            } else {
                player.sendSystemMessage(Component.literal("§b[Burner Phone] §7*Static*... How unfortunate, no future shells."));
            }
            te.removeSeatItem(seatIndex, slotIndex);
            syncTableToClients();
        } else if (itemType == ModItems.EXPIRED_MEDICINE.get()) {
            te.removeSeatItem(seatIndex, slotIndex);
            UUID pId = player.getUUID();
            if (random.nextBoolean()) {
                int max = playerMaxHp.getOrDefault(pId, 3);
                int current = playerHp.getOrDefault(pId, 1);
                playerHp.put(pId, Math.min(max, current + 2));
                broadcastMessage("§a" + player.getName().getString() + " §7took expired medicine and it WORKED! (+2 Charges)");
            } else {
                int current = playerHp.getOrDefault(pId, 1);
                int updated = Math.max(0, current - 1);
                playerHp.put(pId, updated);
                broadcastMessage("§c" + player.getName().getString() + " §7took expired medicine and got POISONED! (-1 Charge)");
                if (updated <= 0) eliminatePlayer(player);
            }
            syncAll();
            syncTableToClients();
        } else if (itemType == ModItems.ADRENALINE.get()) {
            te.removeSeatItem(seatIndex, slotIndex);
            stealOpponentItem(player, seatIndex, slotIndex);
            syncTableToClients();
        }
    }

    private ServerPlayer getNextOpponent(ServerPlayer current) {
        int idx = players.indexOf(current);
        if (idx == -1) return null;
        for (int i = 1; i < players.size(); i++) {
            ServerPlayer other = players.get((idx + i) % players.size());
            if (isAlive(other)) return other;
        }
        return null;
    }

    private void stealOpponentItem(ServerPlayer player, int mySeat, int mySlot) {
        RouletteTableBlockEntity te = (RouletteTableBlockEntity) serverLevel.getBlockEntity(tablePos);
        if (te == null) return;
        if (isSoloMode) {
            for (int slot = 0; slot < 4; slot++) {
                ItemStack st = te.getSeatItem(7, slot);
                if (!st.isEmpty()) {
                    te.removeSeatItem(7, slot);
                    te.getTrayItems().set(mySeat * 4 + mySlot, st.copy());
                    broadcastMessage("§b" + player.getName().getString() + " §7used Adrenaline and stole " + st.getHoverName().getString() + " from §4Dealer§7's tray!");
                    return;
                }
            }
            player.sendSystemMessage(Component.literal("§7[Table] Dealer has no items available to steal."));
            return;
        }
        for (int i = 0; i < players.size(); i++) {
            ServerPlayer opp = players.get(i);
            if (!opp.equals(player) && isAlive(opp)) {
                int oppSeat = getPlayerSeatIndex(i);
                for (int slot = 0; slot < 4; slot++) {
                    ItemStack st = te.getSeatItem(oppSeat, slot);
                    if (!st.isEmpty()) {
                        te.removeSeatItem(oppSeat, slot);
                        te.getTrayItems().set(mySeat * 4 + mySlot, st.copy());
                        broadcastMessage("§b" + player.getName().getString() + " §7stole " + st.getHoverName().getString() + " from §e" + opp.getName().getString() + "§7's tray!");
                        return;
                    }
                }
            }
        }
        player.sendSystemMessage(Component.literal("§7[Table] No opponent items available to steal."));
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
        if (!isActive) return;

        if (chamber.isEmpty()) {
            broadcastMessage("§e[Dealer Table] Chamber empty! Reloading fresh shells into the shotgun...");
            loadNewChamber();

            // Dispense extra tactical items to any player trays that have space
            if (serverLevel != null && tablePos != null &&
                    serverLevel.getBlockEntity(tablePos) instanceof RouletteTableBlockEntity te) {
                te.triggerDispenseAnimation();
                for (int i = 0; i < players.size(); i++) {
                    ServerPlayer p = players.get(i);
                    if (!isAlive(p)) continue;
                    int seat = getPlayerSeatIndex(i);
                    for (int slot = 0; slot < 4; slot++) {
                        if (te.getSeatItem(seat, slot).isEmpty()) {
                            te.getTrayItems().set(seat * 4 + slot, getRandomTacticalItem());
                            break;
                        }
                    }
                }
                if (isSoloMode) {
                    for (int slot = 0; slot < 4; slot++) {
                        if (te.getSeatItem(7, slot).isEmpty()) {
                            te.getTrayItems().set(7 * 4 + slot, getRandomTacticalItem());
                            break;
                        }
                    }
                }
            }
            syncAll();
            syncTableToClients();
        }
    }

    public void passTurn() {
        if (!isActive) return;

        if (isSoloMode) {
            if (isDealerTurn) {
                ServerPlayer player = players.get(0);
                if (playerHandcuffed.getOrDefault(player.getUUID(), false)) {
                    playerHandcuffed.put(player.getUUID(), false);
                    broadcastMessage("§e" + player.getName().getString() + " is handcuffed! Skipping turn...");
                    isDealerTurn = true;
                    dealerActionDelay = 35;
                    broadcastMessage("§4►► Dealer takes another turn! ◄◄");
                    syncAll();
                    return;
                }
                isDealerTurn = false;
                broadcastMessage("§a►► It is now §e" + player.getName().getString() + "'s §aturn! ◄◄");
            } else {
                if (dealerHandcuffed) {
                    dealerHandcuffed = false;
                    broadcastMessage("§eDealer is handcuffed! Dealer's turn is skipped!");
                    syncAll();
                    return;
                }
                isDealerTurn = true;
                dealerActionDelay = 35; // 1.75s pause
                broadcastMessage("§4►► It is now the §cDEALER's §4turn! ◄◄");
            }
            syncAll();
            return;
        }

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

    private void executeDealerTurn() {
        if (!isActive || !isSoloMode || !isDealerTurn || chamber.isEmpty() || players.isEmpty()) return;

        ServerPlayer player = players.get(0);
        RouletteTableBlockEntity te = null;
        if (serverLevel != null && tablePos != null &&
                serverLevel.getBlockEntity(tablePos) instanceof RouletteTableBlockEntity tableEntity) {
            te = tableEntity;
        }
        if (te == null) return;

        // Count shells initially
        int liveCount = (int) chamber.stream().filter(b -> b).count();
        int blankCount = chamber.size() - liveCount;

        // Dealer uses tactical items if helpful:
        for (int slot = 0; slot < 4; slot++) {
            ItemStack item = te.getSeatItem(7, slot);
            if (item.isEmpty()) continue;
            var itemType = item.getItem();

            if (itemType == ModItems.CIGARETTE.get() && dealerHp < dealerMaxHp) {
                dealerHp = Math.min(dealerMaxHp, dealerHp + 1);
                te.removeSeatItem(7, slot);
                broadcastMessage("§4[Dealer] §7smoked a cigarette (+1 Charge, Dealer HP: " + dealerHp + "/" + dealerMaxHp + ").");
                serverLevel.playSound(null, tablePos.getX() + 0.5, tablePos.getY() + 0.9, tablePos.getZ() + 0.5,
                        ModSounds.CIGARETTE_SMOKE.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
            } else if (itemType == ModItems.HANDSAW.get() && !isSawedOff && (liveCount > blankCount)) {
                isSawedOff = true;
                te.removeSeatItem(7, slot);
                broadcastMessage("§4[Dealer] §7sawed off the shotgun barrel! (x2 DAMAGE)");
                serverLevel.playSound(null, tablePos.getX() + 0.5, tablePos.getY() + 0.9, tablePos.getZ() + 0.5,
                        ModSounds.HANDSAW_CUT.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
            } else if (itemType == ModItems.HANDCUFFS.get() && !playerHandcuffed.getOrDefault(player.getUUID(), false)) {
                playerHandcuffed.put(player.getUUID(), true);
                te.removeSeatItem(7, slot);
                broadcastMessage("§4[Dealer] §7handcuffed §e" + player.getName().getString() + "§7! (Player skips next turn)");
            } else if (itemType == ModItems.BEER.get() && blankCount > liveCount && !chamber.isEmpty()) {
                boolean ejected = chamber.pollFirst();
                te.removeSeatItem(7, slot);
                broadcastMessage("§4[Dealer] §7chugged a beer and racked a " + (ejected ? "§cLIVE" : "§9BLANK") + " §7shell!");
                serverLevel.playSound(null, tablePos.getX() + 0.5, tablePos.getY() + 0.9, tablePos.getZ() + 0.5,
                        ModSounds.BEER_DRINK.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
                serverLevel.playSound(null, tablePos.getX() + 0.5, tablePos.getY() + 0.9, tablePos.getZ() + 0.5,
                        ModSounds.SHOTGUN_PUMP.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
                if (chamber.isEmpty()) {
                    loadNewChamber();
                    break;
                }
                liveCount = (int) chamber.stream().filter(b -> b).count();
                blankCount = chamber.size() - liveCount;
            }
        }
        syncTableToClients();

        // 1. Dealer picks up the shotgun from cradle
        te.setCenterShotgun(ItemStack.EMPTY);
        syncTableToClients();
        serverLevel.playSound(null, tablePos.getX() + 0.5, tablePos.getY() + 0.9, tablePos.getZ() + 0.5,
                ModSounds.SHOTGUN_PUMP.get(), SoundSource.PLAYERS, 1.0f, 1.0f);

        // 2. Count shells to decide target
        liveCount = (int) chamber.stream().filter(b -> b).count();
        blankCount = chamber.size() - liveCount;
        boolean shootPlayer = (liveCount > blankCount) || (liveCount == blankCount && random.nextBoolean());

        boolean isLive = chamber.pollFirst();
        int damage = isSawedOff ? 2 : 1;
        isSawedOff = false;

        if (shootPlayer) {
            broadcastMessage("§4[Dealer] §7aims the shotgun at §e" + player.getName().getString() + "§7...");
            if (soloDealer != null && soloDealer.isAlive()) {
                soloDealer.triggerAnim("controller", "aim_player");
            }
            if (isLive) {
                int current = playerHp.getOrDefault(player.getUUID(), 1);
                int updated = Math.max(0, current - damage);
                playerHp.put(player.getUUID(), updated);

                if (soloDealer != null && soloDealer.isAlive()) {
                    soloDealer.triggerAnim("controller", "shoot");
                }
                serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                        ModSounds.SHOTGUN_FIRE.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
                BuckshotNetwork.sendToPlayer(new CameraEffectPacket(CameraEffectPacket.EffectType.SHOT_LIVE_OPPONENT), player);
                broadcastMessage("§c[Dealer] §4SHOT §e" + player.getName().getString() + " §4WITH A LIVE SHELL! (-" + damage + " Charges, HP: " + updated + "/" + playerMaxHp.getOrDefault(player.getUUID(), 3) + ")");

                if (updated <= 0) {
                    broadcastMessage("§4☠ FLATLINE! §cYou were defeated by the Dealer!");
                    te.setCenterShotgun(new ItemStack(ModItems.SHOTGUN.get()));
                    syncTableToClients();
                    cleanup();
                    GameManager.endSession(sessionId);
                    return;
                }
            } else {
                serverLevel.playSound(null, tablePos.getX() + 0.5, tablePos.getY() + 0.9, tablePos.getZ() + 0.5,
                        ModSounds.SHOTGUN_EMPTY.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
                broadcastMessage("§7*Click*... Dealer shot a §9BLANK§7 at " + player.getName().getString() + ".");
            }

            // Dealer's turn ends, return shotgun to cradle and pass back to player
            te.setCenterShotgun(new ItemStack(ModItems.SHOTGUN.get()));
            syncTableToClients();
            isDealerTurn = false;
            broadcastMessage("§a►► It is now §e" + player.getName().getString() + "'s §aturn! ◄◄");
        } else {
            // Dealer shoots itself!
            broadcastMessage("§4[Dealer] §7aims the shotgun at §4ITSELF§7...");
            if (soloDealer != null && soloDealer.isAlive()) {
                soloDealer.triggerAnim("controller", "aim_self");
            }
            if (isLive) {
                dealerHp = Math.max(0, dealerHp - damage);
                if (soloDealer != null && soloDealer.isAlive()) {
                    soloDealer.triggerAnim("controller", "shoot");
                    soloDealer.hurt(serverLevel.damageSources().generic(), (float) damage);
                }
                serverLevel.playSound(null, tablePos.getX() + 0.5, tablePos.getY() + 0.9, tablePos.getZ() + 0.5,
                        ModSounds.SHOTGUN_FIRE.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
                broadcastMessage("§c[Dealer] §4MISCALCULATED AND SHOT ITSELF WITH A LIVE SHELL! (-" + damage + " Charges, Dealer HP: " + dealerHp + "/" + dealerMaxHp + ")");

                te.setCenterShotgun(new ItemStack(ModItems.SHOTGUN.get()));
                syncTableToClients();

                if (dealerHp <= 0) {
                    if (soloDealer != null) {
                        soloDealer.discard();
                        soloDealer = null;
                    }
                    broadcastMessage("§a⚡ DEALER WAS DEFIBRILLATED! ⚡");
                    if (round < maxRounds) {
                        broadcastMessage("§6Advancing to Round " + (round + 1) + "...");
                        startRound(round + 1);
                        return;
                    } else {
                        broadcastMessage("§6★ ★ ★ VICTORY! §e" + player.getName().getString() + " §6DEFEATED THE DEALER IN ALL " + maxRounds + " ROUNDS! ★ ★ ★");
                        isActive = false;
                        cleanup();
                        GameManager.endSession(sessionId);
                        return;
                    }
                }

                // Turn passes to player
                isDealerTurn = false;
                broadcastMessage("§a►► It is now §e" + player.getName().getString() + "'s §aturn! ◄◄");
            } else {
                serverLevel.playSound(null, tablePos.getX() + 0.5, tablePos.getY() + 0.9, tablePos.getZ() + 0.5,
                        ModSounds.SHOTGUN_EMPTY.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
                broadcastMessage("§a*Click*... Dealer shot itself with a §9BLANK§a! §eEXTRA TURN FOR DEALER!");
                te.setCenterShotgun(new ItemStack(ModItems.SHOTGUN.get()));
                syncTableToClients();
                dealerActionDelay = 30; // Dealer acts again after 1.5s
                checkChamberEmptyOrAdvanceRound();
                syncAll();
                return;
            }
        }

        checkChamberEmptyOrAdvanceRound();
        syncAll();
    }

    public void handlePlayerDisconnect(ServerPlayer disconnected) {
        releasePlayer(disconnected);
        playerHp.put(disconnected.getUUID(), 0);

        if (serverLevel != null && tablePos != null &&
                serverLevel.getBlockEntity(tablePos) instanceof RouletteTableBlockEntity te) {
            if (disconnected.getMainHandItem().is(ModItems.SHOTGUN.get())) {
                te.setCenterShotgun(new ItemStack(ModItems.SHOTGUN.get()));
                syncTableToClients();
            }
        }

        broadcastMessage("§e" + disconnected.getName().getString() + " disconnected from the match.");

        if (isSoloMode) {
            isActive = false;
            cleanup();
            return;
        }

        List<ServerPlayer> alive = getAlivePlayers();
        if (alive.isEmpty()) {
            isActive = false;
            cleanup();
        } else if (alive.size() == 1) {
            ServerPlayer winner = alive.get(0);
            broadcastMessage("§6★ ★ ★ VICTORY! §e" + winner.getName().getString() + " §6SURVIVED BUCKSHOT ROULETTE! ★ ★ ★");
            isActive = false;
            cleanup();
        } else {
            ServerPlayer curr = getCurrentPlayer();
            if (curr != null && curr.equals(disconnected)) {
                passTurn();
            }
            syncAll();
        }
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

        if (isSoloMode) {
            if (players.isEmpty()) return;
            ServerPlayer p = players.get(0);
            int hp = playerHp.getOrDefault(p.getUUID(), 0);
            int maxHp = playerMaxHp.getOrDefault(p.getUUID(), 3);
            boolean isMyTurn = !isDealerTurn;
            String currentTurnName = isDealerTurn ? "DEALER" : p.getName().getString();

            BuckshotNetwork.sendToPlayer(new SyncGameSessionPacket(
                    hp, maxHp, liveCount, blankCount,
                    isMyTurn, isSawedOff, round, currentTurnName, 2
            ), p);
            return;
        }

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
        if (!isActive || shooter == null) return false;
        if (isSoloMode) {
            return !isDealerTurn && !players.isEmpty() && players.get(0).equals(shooter);
        }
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
    public boolean isSoloMode() { return isSoloMode; }
    public UUID getSessionId() { return sessionId; }
}
