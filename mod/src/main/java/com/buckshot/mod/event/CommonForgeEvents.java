package com.buckshot.mod.event;

import com.buckshot.mod.BuckshotMod;
import com.buckshot.mod.block.RouletteTableBlock;
import com.buckshot.mod.game.BuckshotGameSession;
import com.buckshot.mod.game.GameManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BuckshotMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class CommonForgeEvents {

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        GameManager.tickAll();
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        if (event.player instanceof ServerPlayer serverPlayer) {
            BuckshotGameSession session = GameManager.getSession(serverPlayer);
            if (session != null && session.isActive() && session.isAlive(serverPlayer)) {
                // Ensure player is in the same level/dimension as the session
                if (serverPlayer.serverLevel() != session.getServerLevel()) {
                    return;
                }
                // Ensure the table block actually exists in the level
                if (session.getTablePos() == null ||
                        !(serverPlayer.serverLevel().getBlockState(session.getTablePos()).getBlock() instanceof RouletteTableBlock)) {
                    GameManager.endSession(session.getSessionId());
                    return;
                }

                BuckshotGameSession.SeatLocation loc = session.getPlayerSeatLocation(serverPlayer.getUUID());
                if (loc != null) {
                    double distSqr = serverPlayer.distanceToSqr(loc.x(), loc.y(), loc.z());
                    if (distSqr > 0.04) {
                        serverPlayer.teleportTo(loc.x(), loc.y(), loc.z());
                    }
                    serverPlayer.setDeltaMovement(0, 0, 0);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            GameManager.removePlayer(sp);
            sp.removeEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN);
            sp.removeEffect(net.minecraft.world.effect.MobEffects.JUMP);
            sp.setDeltaMovement(0, 0, 0);
            com.buckshot.mod.network.BuckshotNetwork.sendToPlayer(new com.buckshot.mod.network.packet.SyncGameSessionPacket(
                    0, 3, 0, 0, false, false, 0, "", 0
            ), sp);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            GameManager.handlePlayerDisconnect(sp);
        }
    }

    @SubscribeEvent
    public static void onServerStarting(net.minecraftforge.event.server.ServerStartingEvent event) {
        GameManager.clearAll();
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        GameManager.clearAll();
    }

    @SubscribeEvent
    public static void onLivingKnockBack(LivingKnockBackEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            BuckshotGameSession session = GameManager.getSession(sp);
            if (session != null && session.isActive()) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            BuckshotGameSession session = GameManager.getSession(sp);
            if (session != null && session.isActive()) {
                // Protect players from external mob damage/slime attacks during match
                event.setCanceled(true);
            }
        }
    }
}
