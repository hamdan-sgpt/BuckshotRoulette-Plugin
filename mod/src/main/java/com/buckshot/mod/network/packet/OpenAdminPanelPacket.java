package com.buckshot.mod.network.packet;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

public class OpenAdminPanelPacket {
    public static class PlayerEntry {
        public final UUID uuid;
        public final String name;
        public final boolean isEnlisted;
        public final double distance;

        public PlayerEntry(UUID uuid, String name, boolean isEnlisted, double distance) {
            this.uuid = uuid;
            this.name = name;
            this.isEnlisted = isEnlisted;
            this.distance = distance;
        }

        public PlayerEntry(FriendlyByteBuf buf) {
            this.uuid = buf.readUUID();
            this.name = buf.readUtf();
            this.isEnlisted = buf.readBoolean();
            this.distance = buf.readDouble();
        }

        public void write(FriendlyByteBuf buf) {
            buf.writeUUID(uuid);
            buf.writeUtf(name);
            buf.writeBoolean(isEnlisted);
            buf.writeDouble(distance);
        }
    }

    private final BlockPos tablePos;
    private final boolean isMatchActive;
    private final int itemsPerRound;
    private final int startingHp;
    private final int maxRounds;
    private final boolean allowSolo;
    private final List<PlayerEntry> nearbyPlayers;

    public OpenAdminPanelPacket(BlockPos tablePos, boolean isMatchActive, int itemsPerRound,
                                int startingHp, int maxRounds, boolean allowSolo,
                                List<PlayerEntry> nearbyPlayers) {
        this.tablePos = tablePos;
        this.isMatchActive = isMatchActive;
        this.itemsPerRound = itemsPerRound;
        this.startingHp = startingHp;
        this.maxRounds = maxRounds;
        this.allowSolo = allowSolo;
        this.nearbyPlayers = nearbyPlayers;
    }

    public OpenAdminPanelPacket(FriendlyByteBuf buf) {
        this.tablePos = buf.readBlockPos();
        this.isMatchActive = buf.readBoolean();
        this.itemsPerRound = buf.readInt();
        this.startingHp = buf.readInt();
        this.maxRounds = buf.readInt();
        this.allowSolo = buf.readBoolean();

        int size = buf.readInt();
        this.nearbyPlayers = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            this.nearbyPlayers.add(new PlayerEntry(buf));
        }
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeBlockPos(tablePos);
        buf.writeBoolean(isMatchActive);
        buf.writeInt(itemsPerRound);
        buf.writeInt(startingHp);
        buf.writeInt(maxRounds);
        buf.writeBoolean(allowSolo);

        buf.writeInt(nearbyPlayers.size());
        for (PlayerEntry p : nearbyPlayers) {
            p.write(buf);
        }
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context ctx = supplier.get();
        ctx.enqueueWork(() -> {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
                com.buckshot.mod.client.gui.AdminControlPanelScreen.open(
                        tablePos, isMatchActive, itemsPerRound, startingHp, maxRounds, allowSolo, nearbyPlayers
                );
            });
        });
        return true;
    }
}
