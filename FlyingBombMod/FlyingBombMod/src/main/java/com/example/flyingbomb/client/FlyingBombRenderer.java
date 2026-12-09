package com.example.flyingbomb.client;

import com.example.flyingbomb.entity.FlyingBombEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Dibuja la bomba voladora con su modelo (cuerpo, mecha y alas que aletean). */
public class FlyingBombRenderer extends MobRenderer<FlyingBombEntity, FlyingBombModel> {

    public FlyingBombRenderer(EntityRendererProvider.Context context) {
        super(context, new FlyingBombModel(context.bakeLayer(FlyingBombModel.LAYER)), 0.35F);
    }

    @Override
    public ResourceLocation getTextureLocation(FlyingBombEntity entity) {
        return FlyingBombTexture.get();
    }

    @Override
    protected void scale(FlyingBombEntity bomb, PoseStack pose, float partialTick) {
        float s = 1.4F;   // tamaño de la bomba
        if (bomb.isAttached()) {
            float age = bomb.tickCount + partialTick;
            s *= 1.0F + Mth.sin(age * 1.3F) * 0.06F;   // late cuando está pegada
        }
        pose.scale(s, s, s);
    }

    @Override
    protected float getFlipDegrees(FlyingBombEntity entity) {
        return 0.0F;   // al morir no se voltea
    }
}
