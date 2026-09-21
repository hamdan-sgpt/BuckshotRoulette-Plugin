package com.buckshot.mod.client.model;

import com.buckshot.mod.BuckshotMod;
import com.buckshot.mod.item.MagnifyingGlassItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class MagnifyingGlassModel extends GeoModel<MagnifyingGlassItem> {
    @Override
    public ResourceLocation getModelResource(MagnifyingGlassItem animatable) {
        return new ResourceLocation(BuckshotMod.MOD_ID, "geo/item/magnifying_glass.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(MagnifyingGlassItem animatable) {
        return new ResourceLocation(BuckshotMod.MOD_ID, "textures/item/magnifying_glass.png");
    }

    @Override
    public ResourceLocation getAnimationResource(MagnifyingGlassItem animatable) {
        return new ResourceLocation(BuckshotMod.MOD_ID, "animations/item/magnifying_glass.animation.json");
    }
}
