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
import java.util.Random;

public class ExpiredMedicineItem extends Item {
    private final Random random = new Random();

    public ExpiredMedicineItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            BuckshotGameSession session = GameManager.getSession(serverPlayer);
            if (session != null && session.isPlayerTurn(serverPlayer)) {
                boolean lucky = random.nextBoolean();
                if (lucky) {
                    player.sendSystemMessage(Component.literal("§a[Medicine] §fLuck was on your side! +2 Charges restored."));
                    session.useCigarette(serverPlayer);
                    session.useCigarette(serverPlayer);
                } else {
                    player.sendSystemMessage(Component.literal("§c[Medicine] §fBad reaction... You lost -1 Charge."));
                    // Take 1 damage
                    session.shootSelf(serverPlayer);
                }
                if (!player.getAbilities().instabuild) stack.shrink(1);
            }
        }
        player.getCooldowns().addCooldown(this, 30);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.buckshot.expired_medicine"));
    }
}
