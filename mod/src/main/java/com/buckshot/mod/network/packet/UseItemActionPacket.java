package com.buckshot.mod.network.packet;

import com.buckshot.mod.game.BuckshotGameSession;
import com.buckshot.mod.game.GameManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public class UseItemActionPacket {
    public enum ItemAction {
        CIGARETTE,
        BEER,
        HANDSAW,
        INVERTER,
        HANDCUFFS
    }

    private final ItemAction action;
    private final UUID targetUuid;

    public UseItemActionPacket(ItemAction action) {
        this(action, null);
    }

    public UseItemActionPacket(ItemAction action, UUID targetUuid) {
        this.action = action;
        this.targetUuid = targetUuid;
    }

    public UseItemActionPacket(FriendlyByteBuf buf) {
        this.action = buf.readEnum(ItemAction.class);
        boolean hasTarget = buf.readBoolean();
        this.targetUuid = hasTarget ? buf.readUUID() : null;
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeEnum(action);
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
                    switch (action) {
                        case CIGARETTE -> session.useCigarette(player);
                        case BEER -> session.useBeer(player);
                        case HANDSAW -> session.useHandsaw(player);
                        case INVERTER -> session.useInverter(player);
                        case HANDCUFFS -> {
                            ServerPlayer target = null;
                            if (targetUuid != null) {
                                for (ServerPlayer p : session.getAlivePlayers()) {
                                    if (p.getUUID().equals(targetUuid)) {
                                        target = p;
                                        break;
                                    }
                                }
                            }
                            if (target == null) {
                                for (ServerPlayer p : session.getAlivePlayers()) {
                                    if (!p.equals(player)) {
                                        target = p;
                                        break;
                                    }
                                }
                            }
                            if (target != null) {
                                session.useHandcuffs(player, target);
                            }
                        }
                    }
                }
            }
        });
        return true;
    }
}
