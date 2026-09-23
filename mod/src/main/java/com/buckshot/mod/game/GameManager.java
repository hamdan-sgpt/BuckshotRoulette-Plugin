package com.buckshot.mod.game;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class GameManager {
    private static final Map<UUID, BuckshotGameSession> SESSIONS_BY_PLAYER = new ConcurrentHashMap<>();
    private static final Map<UUID, BuckshotGameSession> SESSIONS_BY_ID = new ConcurrentHashMap<>();

    public static BuckshotGameSession startMultiplayerSession(List<ServerPlayer> players, BlockPos tablePos, ServerLevel level) {
        return startMultiplayerSession(players, tablePos, level, 2, 3, 3, true);
    }

    public static BuckshotGameSession startMultiplayerSession(List<ServerPlayer> players, BlockPos tablePos, ServerLevel level,
                                                              int itemsPerRound, int startingHp, int maxRounds, boolean allowSolo) {
        UUID sessionId = UUID.randomUUID();
        BuckshotGameSession session = new BuckshotGameSession(sessionId, players, tablePos, level, itemsPerRound, startingHp, maxRounds, allowSolo);
        for (ServerPlayer p : players) {
            SESSIONS_BY_PLAYER.put(p.getUUID(), session);
        }
        SESSIONS_BY_ID.put(sessionId, session);
        return session;
    }

    public static BuckshotGameSession getSessionAtTable(BlockPos tablePos) {
        if (tablePos == null) return null;
        for (BuckshotGameSession session : SESSIONS_BY_ID.values()) {
            if (session.isActive() && tablePos.equals(session.getTablePos())) {
                return session;
            }
        }
        return null;
    }

    public static BuckshotGameSession getSession(ServerPlayer player) {
        if (player == null) return null;
        return SESSIONS_BY_PLAYER.get(player.getUUID());
    }

    public static void endSession(UUID sessionId) {
        BuckshotGameSession session = SESSIONS_BY_ID.remove(sessionId);
        if (session != null) {
            session.cleanup();
            for (ServerPlayer p : session.getPlayers()) {
                if (p != null) {
                    SESSIONS_BY_PLAYER.remove(p.getUUID());
                }
            }
        }
    }

    public static void removePlayer(ServerPlayer player) {
        if (player == null) return;
        SESSIONS_BY_PLAYER.remove(player.getUUID());
    }

    public static void handlePlayerDisconnect(ServerPlayer player) {
        if (player == null) return;
        BuckshotGameSession session = SESSIONS_BY_PLAYER.remove(player.getUUID());
        if (session != null) {
            session.handlePlayerDisconnect(player);
            if (!session.isActive()) {
                SESSIONS_BY_ID.remove(session.getSessionId());
            }
        }
    }

    public static void tickAll() {
        for (BuckshotGameSession session : new ArrayList<>(SESSIONS_BY_ID.values())) {
            session.tick();
            if (!session.isActive()) {
                endSession(session.getSessionId());
            }
        }
    }

    public static void clearAll() {
        for (BuckshotGameSession session : new ArrayList<>(SESSIONS_BY_ID.values())) {
            session.cleanup();
        }
        SESSIONS_BY_ID.clear();
        SESSIONS_BY_PLAYER.clear();
    }
}
