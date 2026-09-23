package com.buckshot.mod.client.renderer;

import com.buckshot.mod.block.RouletteTableBlockEntity;
import com.buckshot.mod.client.model.TableBlockModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public class TableBlockEntityRenderer extends GeoBlockRenderer<RouletteTableBlockEntity> {

    // Scale factors to make table and items prominent, imposing and clearly visible
    public static final float TABLE_SCALE_XZ = 1.45f;
    public static final float TABLE_SCALE_Y = 1.05f;
    public static final float SHOTGUN_SCALE = 1.15f;
    public static final float ITEM_3D_SCALE = 0.58f;
    public static final float ITEM_2D_SCALE = 0.52f;

    // 10 seat tray coordinates referenced from RouletteTableBlockEntity
    public static final double[][] SEAT_OFFSETS = RouletteTableBlockEntity.SEAT_OFFSETS;

    public TableBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(new TableBlockModel());
    }

    @Override
    public void preRender(PoseStack poseStack, RouletteTableBlockEntity animatable, BakedGeoModel model,
                          MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender,
                          float partialTick, int packedLight, int packedOverlay,
                          float red, float green, float blue, float alpha) {
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
        poseStack.scale(TABLE_SCALE_XZ, TABLE_SCALE_Y, TABLE_SCALE_XZ);
    }

    @Override
    public void postRender(PoseStack poseStack, RouletteTableBlockEntity animatable, BakedGeoModel model,
                           MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender,
                           float partialTick, int packedLight, int packedOverlay,
                           float red, float green, float blue, float alpha) {
        super.postRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);

        if (isReRender) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        // Ensure lighting is bright enough to see items clearly
        int renderLight = Math.max(packedLight, net.minecraft.client.renderer.LightTexture.pack(12, 12));

        // 1. Render Center Shotgun if resting on table cradle pins
        ItemStack gun = animatable.getCenterShotgun();
        if (!gun.isEmpty()) {
            poseStack.pushPose();
            // Cradle is at center (0,0). Position shotgun cleanly above cradle pins
            poseStack.translate(0.0, 0.94, 0.0);
            poseStack.mulPose(Axis.YP.rotationDegrees(90));
            // Unscale table non-uniformity and apply big shotgun scale
            poseStack.scale(SHOTGUN_SCALE / TABLE_SCALE_XZ, SHOTGUN_SCALE / TABLE_SCALE_Y, SHOTGUN_SCALE / TABLE_SCALE_XZ);

            var customRenderer = net.minecraftforge.client.extensions.common.IClientItemExtensions.of(gun).getCustomRenderer();
            if (customRenderer != null) {
                customRenderer.renderByItem(gun, ItemDisplayContext.NONE, poseStack, bufferSource, renderLight, packedOverlay);
            } else {
                BakedModel gunModel = mc.getItemRenderer().getModel(gun, mc.level, null, 0);
                mc.getItemRenderer().render(gun, ItemDisplayContext.NONE, false, poseStack, bufferSource, renderLight, packedOverlay, gunModel);
            }
            poseStack.popPose();
        }

        // 2. Render 10 Player Seat Trays with up to 4 items each
        for (int seat = 0; seat < SEAT_OFFSETS.length; seat++) {
            double seatX = SEAT_OFFSETS[seat][0];
            double seatZ = SEAT_OFFSETS[seat][1];
            float rotY = (float) SEAT_OFFSETS[seat][2];

            for (int slot = 0; slot < 4; slot++) {
                ItemStack item = animatable.getSeatItem(seat, slot);
                if (item.isEmpty()) continue;

                poseStack.pushPose();
                // Translate directly to seat tray position
                poseStack.translate(seatX, 0.89, seatZ);
                poseStack.mulPose(Axis.YP.rotationDegrees(rotY));

                // Spread 4 items along the tray horizontally
                double slotOffset = (slot - 1.5) * 0.22;
                poseStack.translate(slotOffset, 0, 0);

                // Unscale table non-uniformity so items are scaled uniformly
                poseStack.scale(1.0f / TABLE_SCALE_XZ, 1.0f / TABLE_SCALE_Y, 1.0f / TABLE_SCALE_XZ);

                BakedModel itemModel = mc.getItemRenderer().getModel(item, mc.level, null, 0);
                if (itemModel != null && itemModel.isCustomRenderer()) {
                    // 3D GeckoLib model: render upright facing the seated player
                    poseStack.scale(ITEM_3D_SCALE, ITEM_3D_SCALE, ITEM_3D_SCALE);
                    var customRenderer = net.minecraftforge.client.extensions.common.IClientItemExtensions.of(item).getCustomRenderer();
                    if (customRenderer != null) {
                        customRenderer.renderByItem(item, ItemDisplayContext.NONE, poseStack, bufferSource, renderLight, packedOverlay);
                    } else {
                        mc.getItemRenderer().render(item, ItemDisplayContext.NONE, false, poseStack, bufferSource, renderLight, packedOverlay, itemModel);
                    }
                } else if (itemModel != null) {
                    // 2D vanilla item: lay flat on the tray mat
                    poseStack.mulPose(Axis.XP.rotationDegrees(90));
                    poseStack.scale(ITEM_2D_SCALE, ITEM_2D_SCALE, ITEM_2D_SCALE);
                    mc.getItemRenderer().render(item, ItemDisplayContext.NONE, false, poseStack, bufferSource, renderLight, packedOverlay, itemModel);
                }
                poseStack.popPose();
            }
        }
    }
}
