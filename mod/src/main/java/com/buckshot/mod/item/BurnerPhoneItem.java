package com.buckshot.mod.item;

import com.buckshot.mod.client.renderer.BurnerPhoneItemRenderer;
import com.buckshot.mod.game.BuckshotGameSession;
import com.buckshot.mod.game.GameManager;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

public class BurnerPhoneItem extends Item implements GeoItem {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final Random random = new Random();

    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.burner_phone.idle");
    private static final RawAnimation CALL_ANIM = RawAnimation.begin().thenPlay("animation.burner_phone.call");

    public BurnerPhoneItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (level.isClientSide) {
            triggerAnim(player, GeoItem.getOrAssignId(stack, (net.minecraft.server.level.ServerLevel) null), "controller", "call");
        } else if (player instanceof ServerPlayer serverPlayer) {
            BuckshotGameSession session = GameManager.getSession(serverPlayer);
            if (session != null && session.isShooterTurn(serverPlayer)) {
                LinkedList<Boolean> chamber = session.getChamber();
                if (chamber.size() > 1) {
                    int index = 1 + random.nextInt(chamber.size() - 1);
                    boolean isLive = chamber.get(index);
                    player.sendSystemMessage(Component.literal("§7[Burner Phone] A distorted whisper speaks: 'Shell #" +
                            (index + 1) + " is " + (isLive ? "§cLIVE§7" : "§9BLANK§7") + "...'"));
                } else if (!chamber.isEmpty()) {
                    boolean isLive = chamber.get(0);
                    player.sendSystemMessage(Component.literal("§7[Burner Phone] A distorted whisper speaks: 'Shell #1 is " +
                            (isLive ? "§cLIVE§7" : "§9BLANK§7") + "...'"));
                }
                if (!player.getAbilities().instabuild) stack.shrink(1);
            }
        }

        player.getCooldowns().addCooldown(this, 35);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 2, state -> {
            return state.setAndContinue(IDLE_ANIM);
        }).triggerableAnim("call", CALL_ANIM));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private BurnerPhoneItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (this.renderer == null) {
                    this.renderer = new BurnerPhoneItemRenderer();
                }
                return this.renderer;
            }
        });
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.buckshot.burner_phone"));
    }
}
