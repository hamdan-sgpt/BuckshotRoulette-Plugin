package com.buckshot.mod.network.packet;

import com.buckshot.mod.block.RouletteTableBlockEntity;
import com.buckshot.mod.game.BuckshotGameSession;
import com.buckshot.mod.game.GameManager;
import com.buckshot.mod.network.BuckshotNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Client -> Server: Requests to open the Admin Control Panel via keybind (Key 'C').
 */
public class RequestAdminPanelPacket {

    public RequestAdminPanelPacket() {}

    public RequestAdminPanelPacket(FriendlyByteBuf buf) {}

    public void toBytes(FriendlyByteBuf buf) {}

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context ctx = supplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null) return;

            // Admin permission check: OP level 2, creative mode, or singleplayer host
            if (!player.hasPermissions(2) && !player.isCreative()) {
                player.sendSystemMessage(Component.literal("§c[Buckshot Roulette] Kamu membutuhkan izin Operator/Admin untuk membuka Control Panel!"));
                return;
            }

            // 1. Check if player is already in an active session
            BuckshotGameSession session = GameManager.getSession(player);
            BlockPos targetTablePos = null;
            RouletteTableBlockEntity tableEntity = null;

            if (session != null && session.getTablePos() != null) {
                targetTablePos = session.getTablePos();
                net.minecraft.world.level.block.entity.BlockEntity be = player.serverLevel().getBlockEntity(targetTablePos);
                if (be instanceof RouletteTableBlockEntity table) {
                    tableEntity = table;
                }
            } else {
                // 2. Find the nearest active Roulette Table in the player's world
                double nearestDistSq = Double.MAX_VALUE;
                for (RouletteTableBlockEntity table : RouletteTableBlockEntity.getActiveTables()) {
                    if (table.getLevel() == player.serverLevel() && !table.isRemoved()) {
                        double distSq = player.distanceToSqr(
                                table.getBlockPos().getX() + 0.5,
                                table.getBlockPos().getY() + 0.5,
                                table.getBlockPos().getZ() + 0.5
                        );
                        if (distSq < nearestDistSq) {
                            nearestDistSq = distSq;
                            tableEntity = table;
                            targetTablePos = table.getBlockPos();
                        }
                    }
                }
            }

            if (tableEntity == null || targetTablePos == null) {
                player.sendSystemMessage(Component.literal("§e[Buckshot Roulette] §cTidak ada Roulette Table di dunia ini! Pasang Roulette Table terlebih dahulu untuk membuka menu."));
                return;
            }

            boolean isActive = session != null && session.isActive();
            int items = tableEntity.getItemsPerRound();
            int hp = tableEntity.getStartingHp();
            int rounds = tableEntity.getMaxRounds();
            boolean allowSolo = tableEntity.isAllowSolo();

            // Find nearby players within 24 blocks of the table
            List<ServerPlayer> nearby = player.serverLevel().getEntitiesOfClass(ServerPlayer.class, new AABB(targetTablePos).inflate(24));
            List<OpenAdminPanelPacket.PlayerEntry> playerEntries = new ArrayList<>();
            for (ServerPlayer p : nearby) {
                double dist = Math.sqrt(p.distanceToSqr(targetTablePos.getX() + 0.5, targetTablePos.getY() + 0.5, targetTablePos.getZ() + 0.5));
                boolean enrolled = (session != null && session.getPlayers().contains(p)) || (nearby.indexOf(p) < 10);
                playerEntries.add(new OpenAdminPanelPacket.PlayerEntry(
                        p.getUUID(), p.getName().getString(), enrolled, Math.round(dist * 10.0) / 10.0
                ));
            }

            BuckshotNetwork.sendToPlayer(new OpenAdminPanelPacket(
                    targetTablePos, isActive, items, hp, rounds, allowSolo, playerEntries
            ), player);
        });
        return true;
    }
}
