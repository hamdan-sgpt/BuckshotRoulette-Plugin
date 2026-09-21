package com.buckshot.mod.registry;

import com.buckshot.mod.BuckshotMod;
import com.buckshot.mod.block.RouletteTableBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, BuckshotMod.MOD_ID);

    public static final RegistryObject<BlockEntityType<RouletteTableBlockEntity>> ROULETTE_TABLE =
            BLOCK_ENTITIES.register("roulette_table",
                    () -> BlockEntityType.Builder.of(RouletteTableBlockEntity::new, ModBlocks.ROULETTE_TABLE.get()).build(null));
}
