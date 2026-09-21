package com.buckshot.mod.game;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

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
        return SESSIONS_BY_PLAYER.get(player.getUUID());
    }

    public static void endSession(UUID sessionId) {
        BuckshotGameSession session = SESSIONS_BY_ID.remove(sessionId);
        if (session != null) {
            session.cleanup();
            for (ServerPlayer p : session.getPlayers()) {
                SESSIONS_BY_PLAYER.remove(p.getUUID());
            }
        }
    }
}
