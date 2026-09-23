package com.buckshot.mod.network.packet;

import com.buckshot.mod.client.gui.CRTHudOverlay;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncGameSessionPacket {
    private final int myHp;
    private final int myMaxHp;
    private final int liveShells;
    private final int blankShells;
    private final boolean isMyTurn;
    private final boolean isSawedOff;
    private final int round;
    private final String currentTurnPlayerName;
    private final int alivePlayerCount;

    public SyncGameSessionPacket(int myHp, int myMaxHp, int liveShells, int blankShells,
                                 boolean isMyTurn, boolean isSawedOff, int round,
                                 String currentTurnPlayerName, int alivePlayerCount) {
        this.myHp = myHp;
        this.myMaxHp = myMaxHp;
        this.liveShells = liveShells;
        this.blankShells = blankShells;
        this.isMyTurn = isMyTurn;
        this.isSawedOff = isSawedOff;
        this.round = round;
        this.currentTurnPlayerName = currentTurnPlayerName;
        this.alivePlayerCount = alivePlayerCount;
    }

    public SyncGameSessionPacket(FriendlyByteBuf buf) {
        this.myHp = buf.readInt();
        this.myMaxHp = buf.readInt();
        this.liveShells = buf.readInt();
        this.blankShells = buf.readInt();
        this.isMyTurn = buf.readBoolean();
        this.isSawedOff = buf.readBoolean();
        this.round = buf.readInt();
        this.currentTurnPlayerName = buf.readUtf();
        this.alivePlayerCount = buf.readInt();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeInt(myHp);
        buf.writeInt(myMaxHp);
        buf.writeInt(liveShells);
        buf.writeInt(blankShells);
        buf.writeBoolean(isMyTurn);
        buf.writeBoolean(isSawedOff);
        buf.writeInt(round);
        buf.writeUtf(currentTurnPlayerName);
        buf.writeInt(alivePlayerCount);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context ctx = supplier.get();
        ctx.enqueueWork(() -> {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
                CRTHudOverlay.updateMultiplayerState(myHp, myMaxHp, liveShells, blankShells,
                        isMyTurn, isSawedOff, round, currentTurnPlayerName, alivePlayerCount);
                if (round <= 0 || alivePlayerCount <= 0 || myHp <= 0) {
                    com.buckshot.mod.client.camera.CinematicCameraController.reset();
                }
            });
        });
        return true;
    }
}
