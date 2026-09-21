package com.buckshot.mod.client.renderer;

import com.buckshot.mod.client.model.CigaretteModel;
import com.buckshot.mod.item.CigaretteItem;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class CigaretteItemRenderer extends GeoItemRenderer<CigaretteItem> {
    public CigaretteItemRenderer() {
        super(new CigaretteModel());
    }
}
