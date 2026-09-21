package com.buckshot.mod.client;

import com.buckshot.mod.BuckshotMod;
import com.buckshot.mod.client.gui.CRTHudOverlay;
import com.buckshot.mod.client.renderer.DealerRenderer;
import com.buckshot.mod.entity.DealerEntity;
import com.buckshot.mod.registry.ModEntities;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BuckshotMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {

    public static void init() {
        EntityRenderers.register(ModEntities.DEALER.get(), DealerRenderer::new);
        net.minecraft.client.renderer.blockentity.BlockEntityRenderers.register(
                com.buckshot.mod.registry.ModBlockEntities.ROULETTE_TABLE.get(),
                com.buckshot.mod.client.renderer.TableBlockEntityRenderer::new
        );
    }

    @SubscribeEvent
    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("crt_hud", new CRTHudOverlay());
    }
}
