package com.buckshot.mod.event;

import com.buckshot.mod.BuckshotMod;
import com.buckshot.mod.entity.DealerEntity;
import com.buckshot.mod.registry.ModEntities;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BuckshotMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class CommonModEvents {

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.DEALER.get(), DealerEntity.createAttributes().build());
    }
}
