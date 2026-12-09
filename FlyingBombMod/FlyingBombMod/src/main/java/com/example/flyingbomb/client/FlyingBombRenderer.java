package com.example.flyingbomb.client;

import com.example.flyingbomb.entity.FlyingBombEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.TntMinecartRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;

/** Dibuja la bomba como un bloque de TNT flotante que gira y parpadea al estar activada. */
public class FlyingBombRenderer extends EntityRenderer<FlyingBombEntity> {

    private final BlockRenderDispatcher blockRenderer;

    public FlyingBombRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.4F;
        this.blockRenderer = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(FlyingBombEntity bomb, float yaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffer, int light) {
        pose.pushPose();

        float age = bomb.tickCount + partialTick;
        float bob = (float) Math.sin(age * 0.15F) * 0.08F;
        pose.translate(0.0D, 0.4D + bob, 0.0D);
        pose.mulPose(Axis.YP.rotationDegrees(age * 6.0F));

        float scale = 0.8F;
        if (bomb.isAttached()) {
            // late más rápido cuanto menos fusible queda
            float fuseLeft = bomb.getFuse() - partialTick;
            float pulse = 1.0F + (float) Math.sin(age * 1.2F) * 0.08F;
            scale *= pulse;
            if (fuseLeft < 0) fuseLeft = 0;
        }
        pose.scale(scale, scale, scale);

        pose.translate(-0.5D, -0.5D, 0.5D);
        pose.mulPose(Axis.YP.rotationDegrees(90.0F));

        boolean flash = bomb.isAttached() && (bomb.getFuse() / 5) % 2 == 0;
            TntMinecartRenderer.renderWhiteSolidBlock(this.blockRenderer,
                Blocks.TNT.defaultBlockState(), pose, buffer, light, flash);

        pose.popPose();
        super.render(bomb, yaw, partialTick, pose, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(FlyingBombEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
