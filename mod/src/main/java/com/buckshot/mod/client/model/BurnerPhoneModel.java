package com.buckshot.mod.client.model;

import com.buckshot.mod.BuckshotMod;
import com.buckshot.mod.item.BurnerPhoneItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class BurnerPhoneModel extends GeoModel<BurnerPhoneItem> {
    @Override
    public ResourceLocation getModelResource(BurnerPhoneItem animatable) {
        return new ResourceLocation(BuckshotMod.MOD_ID, "geo/item/burner_phone.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(BurnerPhoneItem animatable) {
        return new ResourceLocation(BuckshotMod.MOD_ID, "textures/item/burner_phone.png");
    }

    @Override
    public ResourceLocation getAnimationResource(BurnerPhoneItem animatable) {
        return new ResourceLocation(BuckshotMod.MOD_ID, "animations/item/burner_phone.animation.json");
    }
}
