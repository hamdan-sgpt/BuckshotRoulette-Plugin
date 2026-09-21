package com.buckshot.mod.registry;

import com.buckshot.mod.BuckshotMod;
import com.buckshot.mod.block.BriefcaseBlock;
import com.buckshot.mod.block.RouletteTableBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, BuckshotMod.MOD_ID);

    public static final RegistryObject<Block> ROULETTE_TABLE = BLOCKS.register("roulette_table",
            () -> new RouletteTableBlock(BlockBehaviour.Properties.of().strength(2.5f).noOcclusion()));

    public static final RegistryObject<Block> BRIEFCASE = BLOCKS.register("briefcase",
            () -> new BriefcaseBlock(BlockBehaviour.Properties.of().strength(1.5f).noOcclusion()));
}
