package com.buckshot.mod.client.renderer;

import com.buckshot.mod.client.model.BeerModel;
import com.buckshot.mod.item.BeerItem;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class BeerItemRenderer extends GeoItemRenderer<BeerItem> {
    public BeerItemRenderer() {
        super(new BeerModel());
    }
}
