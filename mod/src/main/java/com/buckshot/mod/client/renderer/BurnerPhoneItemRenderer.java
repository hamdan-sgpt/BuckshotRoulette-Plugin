package com.buckshot.mod.client.renderer;

import com.buckshot.mod.client.model.BurnerPhoneModel;
import com.buckshot.mod.item.BurnerPhoneItem;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class BurnerPhoneItemRenderer extends GeoItemRenderer<BurnerPhoneItem> {
    public BurnerPhoneItemRenderer() {
        super(new BurnerPhoneModel());
    }
}
