package com.buckshot.mod.item;

import com.buckshot.mod.client.renderer.MagnifyingGlassItemRenderer;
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

import java.util.List;
import java.util.function.Consumer;

public class MagnifyingGlassItem extends Item implements GeoItem {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.magnifying_glass.idle");
    private static final RawAnimation INSPECT_ANIM = RawAnimation.begin().thenPlay("animation.magnifying_glass.inspect");

    public MagnifyingGlassItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (level.isClientSide) {
            triggerAnim(player, GeoItem.getOrAssignId(stack, (net.minecraft.server.level.ServerLevel) null), "controller", "inspect");
        } else if (player instanceof ServerPlayer serverPlayer) {
            BuckshotGameSession session = GameManager.getSession(serverPlayer);
            if (session != null && session.isShooterTurn(serverPlayer)) {
                Boolean next = session.peekCurrentShell(serverPlayer);
                if (next != null) {
                    if (next) {
                        player.sendSystemMessage(Component.literal("§c[Magnifying Glass] §4LIVE SHELL DETECTED (RED)!"));
                    } else {
                        player.sendSystemMessage(Component.literal("§9[Magnifying Glass] §1BLANK SHELL DETECTED (BLUE)!"));
                    }
                }
                if (!player.getAbilities().instabuild) stack.shrink(1);
            }
        }

        player.getCooldowns().addCooldown(this, 28);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 2, state -> {
            return state.setAndContinue(IDLE_ANIM);
        }).triggerableAnim("inspect", INSPECT_ANIM));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private MagnifyingGlassItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (this.renderer == null) {
                    this.renderer = new MagnifyingGlassItemRenderer();
                }
                return this.renderer;
            }
        });
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.buckshot.magnifying_glass"));
    }
}
