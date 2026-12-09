package com.example.flyingbomb.client;

import com.example.flyingbomb.FlyingBombMod;
import com.example.flyingbomb.entity.FlyingBombEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Bomba negra (cubo) con mecha arriba y dos alas a los lados que aletean. */
public class FlyingBombModel extends EntityModel<FlyingBombEntity> {

    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(FlyingBombMod.MODID, "flying_bomb"), "main");

    private final ModelPart root;
    private final ModelPart leftWing;
    private final ModelPart rightWing;

    public FlyingBombModel(ModelPart root) {
        this.root = root;
        this.leftWing = root.getChild("left_wing");
        this.rightWing = root.getChild("right_wing");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition part = mesh.getRoot();

        // Cuerpo de la bomba (8x8x8)
        part.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F),
                PartPose.offset(0.0F, 18.0F, 0.0F));

        // Mecha encima del cuerpo
        part.addOrReplaceChild("fuse",
                CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, -8.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offset(0.0F, 18.0F, 0.0F));

        // Alas (planas, giran sobre el eje Z para aletear)
        part.addOrReplaceChild("left_wing",
                CubeListBuilder.create().texOffs(32, 0).addBox(0.0F, -4.0F, -0.5F, 8.0F, 8.0F, 1.0F),
                PartPose.offset(3.0F, 18.0F, 0.0F));
        part.addOrReplaceChild("right_wing",
                CubeListBuilder.create().texOffs(32, 0).mirror().addBox(-8.0F, -4.0F, -0.5F, 8.0F, 8.0F, 1.0F),
                PartPose.offset(-3.0F, 18.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(FlyingBombEntity bomb, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        // Aletea más rápido cuando ya está pegada a un jugador
        float speed = bomb.isAttached() ? 1.7F : 1.0F;
        float flap = Mth.sin(ageInTicks * 0.9F * speed) * 0.65F;
        this.leftWing.zRot = flap;
        this.rightWing.zRot = -flap;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight,
                               int packedOverlay, float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
