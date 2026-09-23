package com.buckshot.mod.network.packet;

import com.buckshot.mod.game.BuckshotGameSession;
import com.buckshot.mod.game.GameManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

public class ShootActionPacket {
    private final boolean shootSelf;
    private final UUID targetUuid;

    public ShootActionPacket(boolean shootSelf) {
        this(shootSelf, null);
    }

    public ShootActionPacket(boolean shootSelf, UUID targetUuid) {
        this.shootSelf = shootSelf;
        this.targetUuid = targetUuid;
    }

    public ShootActionPacket(FriendlyByteBuf buf) {
        this.shootSelf = buf.readBoolean();
        boolean hasTarget = buf.readBoolean();
        this.targetUuid = hasTarget ? buf.readUUID() : null;
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeBoolean(shootSelf);
        buf.writeBoolean(targetUuid != null);
        if (targetUuid != null) {
            buf.writeUUID(targetUuid);
        }
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context ctx = supplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player != null) {
                BuckshotGameSession session = GameManager.getSession(player);
                if (session != null && session.isShooterTurn(player)) {
                    if (shootSelf) {
                        session.shootSelf(player);
                    } else {
                        ServerPlayer target = null;
                        if (targetUuid != null) {
                            for (ServerPlayer p : session.getAlivePlayers()) {
                                if (p.getUUID().equals(targetUuid)) {
                                    target = p;
                                    break;
                                }
                            }
                        }
                        // Default to next alive player if none specified
                        if (target == null) {
                            List<ServerPlayer> alive = session.getAlivePlayers();
                            for (ServerPlayer p : alive) {
                                if (!p.equals(player)) {
                                    target = p;
                                    break;
                                }
                            }
                        }
                        if (target != null) {
                            session.shootTarget(player, target);
                        } else if (session.isSoloMode()) {
                            session.shootTarget(player, null);
                        } else {
                            session.shootSelf(player);
                        }
                    }
                }
            }
        });
        return true;
    }
}
