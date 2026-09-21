package com.buckshot.mod.client.model;

import com.buckshot.mod.BuckshotMod;
import com.buckshot.mod.item.HandsawItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class HandsawModel extends GeoModel<HandsawItem> {
    @Override
    public ResourceLocation getModelResource(HandsawItem animatable) {
        return new ResourceLocation(BuckshotMod.MOD_ID, "geo/item/handsaw.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(HandsawItem animatable) {
        return new ResourceLocation(BuckshotMod.MOD_ID, "textures/item/handsaw.png");
    }

    @Override
    public ResourceLocation getAnimationResource(HandsawItem animatable) {
        return new ResourceLocation(BuckshotMod.MOD_ID, "animations/item/handsaw.animation.json");
    }
}
