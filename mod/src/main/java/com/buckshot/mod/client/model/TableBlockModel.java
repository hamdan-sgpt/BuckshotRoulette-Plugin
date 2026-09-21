package com.buckshot.mod.client.model;

import com.buckshot.mod.BuckshotMod;
import com.buckshot.mod.block.RouletteTableBlockEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class TableBlockModel extends GeoModel<RouletteTableBlockEntity> {
    @Override
    public ResourceLocation getModelResource(RouletteTableBlockEntity animatable) {
        return new ResourceLocation(BuckshotMod.MOD_ID, "geo/block/roulette_table.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(RouletteTableBlockEntity animatable) {
        return new ResourceLocation(BuckshotMod.MOD_ID, "textures/block/roulette_table.png");
    }

    @Override
    public ResourceLocation getAnimationResource(RouletteTableBlockEntity animatable) {
        return new ResourceLocation(BuckshotMod.MOD_ID, "animations/item/beer.animation.json"); // Fallback non-null
    }
}
