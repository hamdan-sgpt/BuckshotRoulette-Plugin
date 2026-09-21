package com.buckshot.mod.network.packet;

import com.buckshot.mod.client.camera.CinematicCameraController;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class CameraEffectPacket {
    public enum EffectType {
        SHOT_LIVE_SELF,
        SHOT_BLANK_SELF,
        SHOT_LIVE_OPPONENT,
        RECOIL,
        GAME_OVER
    }

    private final EffectType type;

    public CameraEffectPacket(EffectType type) {
        this.type = type;
    }

    public CameraEffectPacket(FriendlyByteBuf buf) {
        this.type = buf.readEnum(EffectType.class);
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeEnum(type);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context ctx = supplier.get();
        ctx.enqueueWork(() -> {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
                CinematicCameraController.triggerEffect(type);
            });
        });
        return true;
    }
}
