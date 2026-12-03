package com.mapacheteam.globosextra.client;

import com.mapacheteam.globosextra.GlobosExtra;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.model.GeoModel;

public class SimpleModel<T extends GeoAnimatable> extends GeoModel<T> {
    private final ResourceLocation model, texture, anim;

    public SimpleModel(String name) {
        model = new ResourceLocation(GlobosExtra.MODID, "geo/" + name + ".geo.json");
        texture = new ResourceLocation(GlobosExtra.MODID, "textures/entity/" + name + ".png");
        anim = new ResourceLocation(GlobosExtra.MODID, "animations/none.animation.json");
    }

    @Override public ResourceLocation getModelResource(T a) { return model; }
    @Override public ResourceLocation getTextureResource(T a) { return texture; }
    @Override public ResourceLocation getAnimationResource(T a) { return anim; }
}
