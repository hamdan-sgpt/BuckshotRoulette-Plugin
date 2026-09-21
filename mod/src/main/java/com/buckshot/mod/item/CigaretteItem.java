package com.buckshot.mod.item;

import com.buckshot.mod.client.renderer.CigaretteItemRenderer;
import com.buckshot.mod.network.BuckshotNetwork;
import com.buckshot.mod.network.packet.UseItemActionPacket;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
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

public class CigaretteItem extends Item implements GeoItem {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.cigarette.idle");
    private static final RawAnimation SMOKE_ANIM = RawAnimation.begin().thenPlay("animation.cigarette.smoke");

    public CigaretteItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            BuckshotNetwork.sendToServer(new UseItemActionPacket(UseItemActionPacket.ItemAction.CIGARETTE));
            triggerAnim(player, GeoItem.getOrAssignId(stack, (net.minecraft.server.level.ServerLevel) null), "controller", "smoke");

            // Smoke and ember particles
            for (int i = 0; i < 10; i++) {
                level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                        player.getX() + player.getLookAngle().x * 0.5,
                        player.getEyeY() - 0.1,
                        player.getZ() + player.getLookAngle().z * 0.5,
                        player.getLookAngle().x * 0.04, 0.03, player.getLookAngle().z * 0.04);
            }
        }
        if (!player.getAbilities().instabuild) stack.shrink(1);
        player.getCooldowns().addCooldown(this, 32);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 2, state -> {
            return state.setAndContinue(IDLE_ANIM);
        }).triggerableAnim("smoke", SMOKE_ANIM));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private CigaretteItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (this.renderer == null) {
                    this.renderer = new CigaretteItemRenderer();
                }
                return this.renderer;
            }
        });
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.buckshot.cigarette"));
    }
}
