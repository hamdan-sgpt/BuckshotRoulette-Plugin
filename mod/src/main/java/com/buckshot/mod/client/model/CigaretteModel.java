package com.buckshot.mod.client.model;

import com.buckshot.mod.BuckshotMod;
import com.buckshot.mod.item.CigaretteItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class CigaretteModel extends GeoModel<CigaretteItem> {
    @Override
    public ResourceLocation getModelResource(CigaretteItem animatable) {
        return new ResourceLocation(BuckshotMod.MOD_ID, "geo/item/cigarette.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(CigaretteItem animatable) {
        return new ResourceLocation(BuckshotMod.MOD_ID, "textures/item/cigarette.png");
    }

    @Override
    public ResourceLocation getAnimationResource(CigaretteItem animatable) {
        return new ResourceLocation(BuckshotMod.MOD_ID, "animations/item/cigarette.animation.json");
    }
}
