package com.buckshot.mod.client.model;

import com.buckshot.mod.BuckshotMod;
import com.buckshot.mod.entity.DealerEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class DealerModel extends GeoModel<DealerEntity> {
    @Override
    public ResourceLocation getModelResource(DealerEntity animatable) {
        return new ResourceLocation(BuckshotMod.MOD_ID, "geo/entity/dealer.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(DealerEntity animatable) {
        return new ResourceLocation(BuckshotMod.MOD_ID, "textures/entity/dealer.png");
    }

    @Override
    public ResourceLocation getAnimationResource(DealerEntity animatable) {
        return new ResourceLocation(BuckshotMod.MOD_ID, "animations/entity/dealer.animation.json");
    }
}
