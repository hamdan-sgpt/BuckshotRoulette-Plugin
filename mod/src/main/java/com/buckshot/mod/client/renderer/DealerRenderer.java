package com.buckshot.mod.client.renderer;

import com.buckshot.mod.client.model.DealerModel;
import com.buckshot.mod.entity.DealerEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class DealerRenderer extends GeoEntityRenderer<DealerEntity> {
    public DealerRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new DealerModel());
        this.shadowRadius = 0.5f;
    }
}
