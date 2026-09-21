package com.buckshot.mod.network.packet;

import com.buckshot.mod.block.RouletteTableBlockEntity;
import com.buckshot.mod.game.BuckshotGameSession;
import com.buckshot.mod.game.GameManager;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

public class AdminTableActionPacket {
    public static final int ACTION_START_MATCH = 0;
    public static final int ACTION_STOP_MATCH = 1;
    public static final int ACTION_SAVE_CONFIG = 2;

    private final BlockPos tablePos;
    private final int action;
    private final List<UUID> selectedPlayers;
    private final int itemsPerRound;
    private final int startingHp;
    private final int maxRounds;
    private final boolean allowSolo;

    public AdminTableActionPacket(BlockPos tablePos, int action, List<UUID> selectedPlayers,
                                  int itemsPerRound, int startingHp, int maxRounds, boolean allowSolo) {
        this.tablePos = tablePos;
        this.action = action;
        this.selectedPlayers = selectedPlayers != null ? selectedPlayers : new ArrayList<>();
        this.itemsPerRound = itemsPerRound;
        this.startingHp = startingHp;
        this.maxRounds = maxRounds;
        this.allowSolo = allowSolo;
    }

    public AdminTableActionPacket(FriendlyByteBuf buf) {
        this.tablePos = buf.readBlockPos();
        this.action = buf.readInt();

        int size = buf.readInt();
        this.selectedPlayers = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            this.selectedPlayers.add(buf.readUUID());
        }

        this.itemsPerRound = buf.readInt();
        this.startingHp = buf.readInt();
        this.maxRounds = buf.readInt();
        this.allowSolo = buf.readBoolean();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeBlockPos(tablePos);
        buf.writeInt(action);

        buf.writeInt(selectedPlayers.size());
        for (UUID u : selectedPlayers) {
            buf.writeUUID(u);
        }

        buf.writeInt(itemsPerRound);
        buf.writeInt(startingHp);
        buf.writeInt(maxRounds);
        buf.writeBoolean(allowSolo);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context ctx = supplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer admin = ctx.getSender();
            if (admin == null) return;

            // Security check: Operator / Admin only
            if (!admin.hasPermissions(2)) {
                admin.sendSystemMessage(Component.literal("§c[Buckshot Roulette] You must be a Server Operator to configure matches."));
                return;
            }

            var level = admin.serverLevel();
            RouletteTableBlockEntity te = null;
            if (level.getBlockEntity(tablePos) instanceof RouletteTableBlockEntity tableEntity) {
                te = tableEntity;
                te.setConfig(itemsPerRound, startingHp, maxRounds, allowSolo);
            }

            if (action == ACTION_START_MATCH) {
                // If a match is already running on this table, end it cleanly to start fresh
                BuckshotGameSession existingSession = GameManager.getSessionAtTable(tablePos);
                if (existingSession != null) {
                    GameManager.endSession(existingSession.getSessionId());
                }

                // Resolve selected players
                List<ServerPlayer> gamePlayers = new ArrayList<>();
                for (UUID u : selectedPlayers) {
                    ServerPlayer p = level.getServer().getPlayerList().getPlayer(u);
                    if (p != null && p.isAlive()) {
                        gamePlayers.add(p);
                    }
                }

                int minRequired = allowSolo ? 1 : 2;
                if (gamePlayers.size() < minRequired) {
                    admin.sendSystemMessage(Component.literal("§cNeed at least " + minRequired + " player(s) to start match! (Selected: " + gamePlayers.size() + ")"));
                    return;
                }

                // Cap to 10 players
                if (gamePlayers.size() > 10) {
                    gamePlayers = gamePlayers.subList(0, 10);
                }

                // Start game session
                BuckshotGameSession session = GameManager.startMultiplayerSession(
                        gamePlayers, tablePos, level, itemsPerRound, startingHp, maxRounds, allowSolo
                );

                for (ServerPlayer p : gamePlayers) {
                    p.sendSystemMessage(Component.literal("§e========================================"));
                    p.sendSystemMessage(Component.literal("§6§l⚔ BUCKSHOT ROULETTE (" + (gamePlayers.size() == 1 ? "SOLO PRACTICE" : gamePlayers.size() + "-PLAYER FFA") + ") ⚔"));
                    p.sendSystemMessage(Component.literal("§fMatch started by Admin §b" + admin.getName().getString() + "§f!"));
                    p.sendSystemMessage(Component.literal("§7Items/Round: §e" + itemsPerRound + " §7| Starting HP: §e" + startingHp + " §7| Rounds: §e" + maxRounds));
                    p.sendSystemMessage(Component.literal("§e========================================"));
                }
            } else if (action == ACTION_STOP_MATCH) {
                BuckshotGameSession session = GameManager.getSessionAtTable(tablePos);
                if (session != null) {
                    session.broadcastMessage("§c[Buckshot Roulette] Match was forcefully cancelled by Admin " + admin.getName().getString() + ".");
                    GameManager.endSession(session.getSessionId());
                } else {
                    admin.sendSystemMessage(Component.literal("§eNo active match found on this table to stop."));
                }
            } else if (action == ACTION_SAVE_CONFIG) {
                admin.sendSystemMessage(Component.literal("§a[Buckshot Roulette] Table settings updated successfully."));
            }
        });
        return true;
    }
}
