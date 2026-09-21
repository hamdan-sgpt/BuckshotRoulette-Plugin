package com.buckshot.mod.item;

import com.buckshot.mod.game.BuckshotGameSession;
import com.buckshot.mod.game.GameManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class AdrenalineItem extends Item {
    public AdrenalineItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            BuckshotGameSession session = GameManager.getSession(serverPlayer);
            if (session != null && session.isPlayerTurn(serverPlayer)) {
                player.sendSystemMessage(Component.literal("§d[Adrenaline] §fAdrenaline rush! Next item action boosted."));
                if (!player.getAbilities().instabuild) stack.shrink(1);
            }
        }
        player.getCooldowns().addCooldown(this, 25);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.buckshot.adrenaline"));
    }
}
