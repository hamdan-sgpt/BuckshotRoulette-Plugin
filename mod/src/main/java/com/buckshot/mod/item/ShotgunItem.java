package com.buckshot.mod.item;

import com.buckshot.mod.client.renderer.ShotgunItemRenderer;
import com.buckshot.mod.network.BuckshotNetwork;
import com.buckshot.mod.network.packet.ShootActionPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.fml.DistExecutor;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

public class ShotgunItem extends Item implements GeoItem {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.shotgun.idle");
    private static final RawAnimation SHOOT_ANIM = RawAnimation.begin().thenPlay("animation.shotgun.shoot");
    private static final RawAnimation SHOOT_SELF_ANIM = RawAnimation.begin().thenPlay("animation.shotgun.shoot_self");
    private static final RawAnimation PUMP_ANIM = RawAnimation.begin().thenPlay("animation.shotgun.pump");
    private static final RawAnimation SAW_ANIM = RawAnimation.begin().thenPlay("animation.shotgun.saw_off");

    public ShotgunItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (level.isClientSide) {
            boolean isSneaking = player.isCrouching();
            UUID targetUuid = null;

            if (!isSneaking) {
                Minecraft mc = Minecraft.getInstance();
                HitResult hit = mc.hitResult;
                if (hit instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof Player targetPlayer) {
                    targetUuid = targetPlayer.getUUID();
                }
            }

            // Send shoot packet to server with target
            BuckshotNetwork.sendToServer(new ShootActionPacket(isSneaking, targetUuid));

            // Trigger client-side animation via GeckoLib
            if (isSneaking) {
                triggerAnim(player, GeoItem.getOrAssignId(stack, (net.minecraft.server.level.ServerLevel) null), "controller", "shoot_self");
            } else {
                triggerAnim(player, GeoItem.getOrAssignId(stack, (net.minecraft.server.level.ServerLevel) null), "controller", "shoot");
            }
        }

        player.getCooldowns().addCooldown(this, 25);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public net.minecraft.world.InteractionResult interactLivingEntity(ItemStack stack, Player player, net.minecraft.world.entity.LivingEntity entity, InteractionHand hand) {
        if (entity instanceof Player targetPlayer) {
            if (player.level().isClientSide) {
                BuckshotNetwork.sendToServer(new ShootActionPacket(false, targetPlayer.getUUID()));
                triggerAnim(player, GeoItem.getOrAssignId(stack, (net.minecraft.server.level.ServerLevel) null), "controller", "shoot");
            }
            player.getCooldowns().addCooldown(this, 25);
            return net.minecraft.world.InteractionResult.sidedSuccess(player.level().isClientSide);
        } else if (entity instanceof com.buckshot.mod.entity.DealerEntity) {
            if (player.level().isClientSide) {
                BuckshotNetwork.sendToServer(new ShootActionPacket(false, null));
                triggerAnim(player, GeoItem.getOrAssignId(stack, (net.minecraft.server.level.ServerLevel) null), "controller", "shoot");
            }
            player.getCooldowns().addCooldown(this, 25);
            return net.minecraft.world.InteractionResult.sidedSuccess(player.level().isClientSide);
        }
        return net.minecraft.world.InteractionResult.PASS;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 2, state -> {
            return state.setAndContinue(IDLE_ANIM);
        }).triggerableAnim("shoot", SHOOT_ANIM)
          .triggerableAnim("shoot_self", SHOOT_SELF_ANIM)
          .triggerableAnim("pump", PUMP_ANIM)
          .triggerableAnim("saw_off", SAW_ANIM));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private ShotgunItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (this.renderer == null) {
                    this.renderer = new ShotgunItemRenderer();
                }
                return this.renderer;
            }
        });
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§7Right-Click on opponent: Shoot targeted player."));
        tooltip.add(Component.literal("§7Shift + Right-Click: Shoot yourself (Blank = Extra Turn!)."));
    }
}
