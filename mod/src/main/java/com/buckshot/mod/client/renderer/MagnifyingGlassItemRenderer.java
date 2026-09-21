package com.buckshot.mod.client.renderer;

import com.buckshot.mod.client.model.MagnifyingGlassModel;
import com.buckshot.mod.item.MagnifyingGlassItem;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class MagnifyingGlassItemRenderer extends GeoItemRenderer<MagnifyingGlassItem> {
    public MagnifyingGlassItemRenderer() {
        super(new MagnifyingGlassModel());
    }
}
