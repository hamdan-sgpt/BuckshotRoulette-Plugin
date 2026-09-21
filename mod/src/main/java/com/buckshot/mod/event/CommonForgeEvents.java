package com.buckshot.mod.event;

import com.buckshot.mod.BuckshotMod;
import com.buckshot.mod.game.BuckshotGameSession;
import com.buckshot.mod.game.GameManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BuckshotMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class CommonForgeEvents {

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        if (event.player instanceof ServerPlayer serverPlayer) {
            BuckshotGameSession session = GameManager.getSession(serverPlayer);
            if (session != null && session.isActive() && session.isAlive(serverPlayer)) {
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
