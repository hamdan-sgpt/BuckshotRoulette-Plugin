package com.buckshot.mod.network;

import com.buckshot.mod.BuckshotMod;
import com.buckshot.mod.network.packet.CameraEffectPacket;
import com.buckshot.mod.network.packet.ShootActionPacket;
import com.buckshot.mod.network.packet.SyncGameSessionPacket;
import com.buckshot.mod.network.packet.UseItemActionPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public class BuckshotNetwork {
    private static final String PROTOCOL_VERSION = "1.0";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(BuckshotMod.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static int packetId = 0;

    public static void register() {
        CHANNEL.messageBuilder(ShootActionPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .decoder(ShootActionPacket::new)
                .encoder(ShootActionPacket::toBytes)
                .consumerMainThread(ShootActionPacket::handle)
                .add();

        CHANNEL.messageBuilder(UseItemActionPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .decoder(UseItemActionPacket::new)
                .encoder(UseItemActionPacket::toBytes)
                .consumerMainThread(UseItemActionPacket::handle)
                .add();

        CHANNEL.messageBuilder(SyncGameSessionPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .decoder(SyncGameSessionPacket::new)
                .encoder(SyncGameSessionPacket::toBytes)
                .consumerMainThread(SyncGameSessionPacket::handle)
                .add();

        CHANNEL.messageBuilder(CameraEffectPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .decoder(CameraEffectPacket::new)
                .encoder(CameraEffectPacket::toBytes)
                .consumerMainThread(CameraEffectPacket::handle)
                .add();

        CHANNEL.messageBuilder(com.buckshot.mod.network.packet.OpenAdminPanelPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .decoder(com.buckshot.mod.network.packet.OpenAdminPanelPacket::new)
                .encoder(com.buckshot.mod.network.packet.OpenAdminPanelPacket::toBytes)
                .consumerMainThread(com.buckshot.mod.network.packet.OpenAdminPanelPacket::handle)
                .add();

        CHANNEL.messageBuilder(com.buckshot.mod.network.packet.AdminTableActionPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .decoder(com.buckshot.mod.network.packet.AdminTableActionPacket::new)
                .encoder(com.buckshot.mod.network.packet.AdminTableActionPacket::toBytes)
                .consumerMainThread(com.buckshot.mod.network.packet.AdminTableActionPacket::handle)
                .add();

        CHANNEL.messageBuilder(com.buckshot.mod.network.packet.RequestAdminPanelPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .decoder(com.buckshot.mod.network.packet.RequestAdminPanelPacket::new)
                .encoder(com.buckshot.mod.network.packet.RequestAdminPanelPacket::toBytes)
                .consumerMainThread(com.buckshot.mod.network.packet.RequestAdminPanelPacket::handle)
                .add();

        CHANNEL.messageBuilder(com.buckshot.mod.network.packet.SyncTableItemsPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .decoder(com.buckshot.mod.network.packet.SyncTableItemsPacket::new)
                .encoder(com.buckshot.mod.network.packet.SyncTableItemsPacket::toBytes)
                .consumerMainThread(com.buckshot.mod.network.packet.SyncTableItemsPacket::handle)
                .add();
    }

    public static <MSG> void sendToServer(MSG message) {
        CHANNEL.sendToServer(message);
    }

    public static <MSG> void sendToPlayer(MSG message, ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
    }

    public static <MSG> void sendToAllAround(MSG message, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, double radius) {
        CHANNEL.send(PacketDistributor.NEAR.with(() -> new PacketDistributor.TargetPoint(
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, radius, level.dimension())), message);
    }
}
