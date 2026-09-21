package com.buckshot.mod.block;

import com.buckshot.mod.game.BuckshotGameSession;
import com.buckshot.mod.game.GameManager;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class RouletteTableBlock extends BaseEntityBlock {
    protected static final VoxelShape SHAPE = box(-28.0D, 0.0D, -10.0D, 44.0D, 14.0D, 26.0D);

    // Track players currently queued at the table (up to 10 players)
    private static final List<ServerPlayer> QUEUED_PLAYERS = new ArrayList<>();

    public RouletteTableBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            BuckshotGameSession session = GameManager.getSessionAtTable(pos);

            // In an active match: table click interacts with shotgun / tray items
            if (session != null && session.isActive()) {
                // If operator/admin is crouching (Shift+RightClick), allow opening Admin Control Panel
                if (serverPlayer.hasPermissions(2) && serverPlayer.isShiftKeyDown()) {
                    openAdminPanel(serverPlayer, pos, session, level);
                    return InteractionResult.SUCCESS;
                }

                // Table click interaction (shotgun cradle pickup/return or seat tray item consumption)
                return session.handleTableClick(serverPlayer, hit);
            }

            // Match not active: Admin opens Control Panel
            if (serverPlayer.hasPermissions(2)) {
                openAdminPanel(serverPlayer, pos, session, level);
                return InteractionResult.SUCCESS;
            }

            // Non-admin player interaction when match is not active
            List<ServerPlayer> nearby = level.getEntitiesOfClass(ServerPlayer.class, new AABB(pos).inflate(10));
            player.sendSystemMessage(Component.literal("§e[Roulette Table Lobby] §fFound §a" + Math.min(10, nearby.size()) + "/10 players §fnearby."));
            player.sendSystemMessage(Component.literal("§7Waiting for an §eOperator/Admin §7to open the Control Panel and start the match."));
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private void openAdminPanel(ServerPlayer serverPlayer, BlockPos pos, BuckshotGameSession session, Level level) {
        RouletteTableBlockEntity te = null;
        if (level.getBlockEntity(pos) instanceof RouletteTableBlockEntity tableEntity) {
            te = tableEntity;
        }
        int items = te != null ? te.getItemsPerRound() : 2;
        int hp = te != null ? te.getStartingHp() : 3;
        int rounds = te != null ? te.getMaxRounds() : 3;
        boolean allowSolo = te == null || te.isAllowSolo();
        boolean isActive = session != null && session.isActive();

        // Find nearby players within 16 blocks
        List<ServerPlayer> nearby = level.getEntitiesOfClass(ServerPlayer.class, new AABB(pos).inflate(16));
        List<com.buckshot.mod.network.packet.OpenAdminPanelPacket.PlayerEntry> playerEntries = new ArrayList<>();
        for (ServerPlayer p : nearby) {
            double dist = Math.sqrt(p.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5));
            boolean enrolled = (session != null && session.getPlayers().contains(p)) || (nearby.indexOf(p) < 10);
            playerEntries.add(new com.buckshot.mod.network.packet.OpenAdminPanelPacket.PlayerEntry(
                    p.getUUID(), p.getName().getString(), enrolled, Math.round(dist * 10.0) / 10.0
            ));
        }

        com.buckshot.mod.network.BuckshotNetwork.sendToPlayer(new com.buckshot.mod.network.packet.OpenAdminPanelPacket(
                pos, isActive, items, hp, rounds, allowSolo, playerEntries
        ), serverPlayer);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RouletteTableBlockEntity(pos, state);
    }
}
