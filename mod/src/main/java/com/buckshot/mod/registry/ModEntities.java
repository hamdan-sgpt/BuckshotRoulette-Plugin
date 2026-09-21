package com.buckshot.mod.registry;

import com.buckshot.mod.BuckshotMod;
import com.buckshot.mod.entity.DealerEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, BuckshotMod.MOD_ID);

    public static final RegistryObject<EntityType<DealerEntity>> DEALER =
            ENTITIES.register("dealer",
                    () -> EntityType.Builder.of(DealerEntity::new, MobCategory.MISC)
                            .sized(0.8f, 1.9f)
                            .clientTrackingRange(10)
                            .build(BuckshotMod.MOD_ID + ":dealer"));
}
