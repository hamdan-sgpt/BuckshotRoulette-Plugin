package com.buckshot.mod.client.model;

import com.buckshot.mod.BuckshotMod;
import com.buckshot.mod.item.ShotgunItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class ShotgunModel extends GeoModel<ShotgunItem> {
    @Override
    public ResourceLocation getModelResource(ShotgunItem animatable) {
        return new ResourceLocation(BuckshotMod.MOD_ID, "geo/item/shotgun.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(ShotgunItem animatable) {
        return new ResourceLocation(BuckshotMod.MOD_ID, "textures/item/shotgun.png");
    }

    @Override
    public ResourceLocation getAnimationResource(ShotgunItem animatable) {
        return new ResourceLocation(BuckshotMod.MOD_ID, "animations/item/shotgun.animation.json");
    }
}
