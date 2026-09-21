package com.buckshot.mod.client.renderer;

import com.buckshot.mod.client.model.ShotgunModel;
import com.buckshot.mod.item.ShotgunItem;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class ShotgunItemRenderer extends GeoItemRenderer<ShotgunItem> {
    public ShotgunItemRenderer() {
        super(new ShotgunModel());
    }
}
