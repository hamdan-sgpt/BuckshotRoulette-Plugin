package com.buckshot.mod.client.renderer;

import com.buckshot.mod.client.model.HandsawModel;
import com.buckshot.mod.item.HandsawItem;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class HandsawItemRenderer extends GeoItemRenderer<HandsawItem> {
    public HandsawItemRenderer() {
        super(new HandsawModel());
    }
}
