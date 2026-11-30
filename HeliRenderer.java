package com.helimod.client;

import com.helimod.HeliMod;
import com.helimod.entity.HeliEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class HeliRenderer extends MobRenderer<HeliEntity, HeliModel<HeliEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(HeliMod.MODID, "textures/entity/heli.png");

    public HeliRenderer(EntityRendererProvider.Context context) {
        super(context, new HeliModel<>(context.bakeLayer(HeliModel.LAYER_LOCATION)), 1.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(HeliEntity entity) {
        return TEXTURE;
    }
}
