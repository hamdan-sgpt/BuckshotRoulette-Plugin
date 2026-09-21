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

    // 10 seat tray coordinates relative to table center (0.5, 0.5)
    // Derived from roulette_table.geo.json bone 'player_trays_10_seats'
    private static final double[][] SEAT_OFFSETS = {
        // Seat 0..3: North side (X = -26, -9, +9, +26; Z = -13 in Blockbench units -> / 16.0)
        { -1.625, -0.8125, 180.0 },
        { -0.5625, -0.8125, 180.0 },
        {  0.5625, -0.8125, 180.0 },
        {  1.625, -0.8125, 180.0 },
        // Seat 4: East side (X = +30, Z = 0)
        {  1.875,  0.0,    -90.0 },
        // Seat 5..8: South side (X = +26, +9, -9, -26; Z = +13)
        {  1.625,  0.8125,   0.0 },
        {  0.5625,  0.8125,   0.0 },
        { -0.5625,  0.8125,   0.0 },
        { -1.625,  0.8125,   0.0 },
        // Seat 9: West side (X = -30, Z = 0)
        { -1.875,  0.0,     90.0 }
    };

    public TableBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(new TableBlockModel());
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
            // Cradle is at center (0,0). Surface is at Y=0.875, cradle pins top at Y=0.96. Position shotgun at Y=0.93
            poseStack.translate(0.0, 0.93, 0.0);
            // Cradle is along X axis; shotgun model is along Z axis -> rotate 90 deg around Y
            poseStack.mulPose(Axis.YP.rotationDegrees(90));
            poseStack.scale(0.70f, 0.70f, 0.70f);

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
                // Translate directly to seat tray position (no duplicate 0.5 offset)
                poseStack.translate(seatX, 0.89, seatZ);
                poseStack.mulPose(Axis.YP.rotationDegrees(rotY));

                // Spread 4 items along the tray horizontally
                double slotOffset = (slot - 1.5) * 0.18;
                poseStack.translate(slotOffset, 0, 0);

                BakedModel itemModel = mc.getItemRenderer().getModel(item, mc.level, null, 0);
                if (itemModel != null && itemModel.isCustomRenderer()) {
                    // 3D GeckoLib model: render upright facing the seated player
                    poseStack.scale(0.26f, 0.26f, 0.26f);
                    var customRenderer = net.minecraftforge.client.extensions.common.IClientItemExtensions.of(item).getCustomRenderer();
                    if (customRenderer != null) {
                        customRenderer.renderByItem(item, ItemDisplayContext.NONE, poseStack, bufferSource, renderLight, packedOverlay);
                    } else {
                        mc.getItemRenderer().render(item, ItemDisplayContext.NONE, false, poseStack, bufferSource, renderLight, packedOverlay, itemModel);
                    }
                } else if (itemModel != null) {
                    // 2D vanilla item: lay flat on the tray mat
                    poseStack.mulPose(Axis.XP.rotationDegrees(90));
                    poseStack.scale(0.22f, 0.22f, 0.22f);
                    mc.getItemRenderer().render(item, ItemDisplayContext.NONE, false, poseStack, bufferSource, renderLight, packedOverlay, itemModel);
                }
                poseStack.popPose();
            }
        }
    }
}
