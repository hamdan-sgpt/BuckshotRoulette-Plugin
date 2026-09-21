package com.buckshot.mod.client.model;

import com.buckshot.mod.BuckshotMod;
import com.buckshot.mod.item.BeerItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class BeerModel extends GeoModel<BeerItem> {
    @Override
    public ResourceLocation getModelResource(BeerItem animatable) {
        return new ResourceLocation(BuckshotMod.MOD_ID, "geo/item/beer.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(BeerItem animatable) {
        return new ResourceLocation(BuckshotMod.MOD_ID, "textures/item/beer.png");
    }

    @Override
    public ResourceLocation getAnimationResource(BeerItem animatable) {
        return new ResourceLocation(BuckshotMod.MOD_ID, "animations/item/beer.animation.json");
    }
}
