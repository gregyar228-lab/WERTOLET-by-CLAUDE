package com.helimod.client;

import com.helimod.HeliMod;
import com.helimod.entity.HeliEntity;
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

/**
 * Simple blocky helicopter: body, windshield nose, tail boom, fin, tall mast
 * with a main rotor, a tail rotor, landing skids and a gun under the nose.
 * Texture size is 256x256. The vehicle's front is -Z, ground is y = 24.
 * The pilot sits in the open on top of the body, in front of the mast.
 */
public class HeliModel<T extends HeliEntity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(HeliMod.MODID, "heli"), "main");

    private final ModelPart root;
    private final ModelPart rotor;
    private final ModelPart tailRotor;
    private final ModelPart gun;

    public HeliModel(ModelPart root) {
        this.root = root;
        this.rotor = root.getChild("rotor");
        this.tailRotor = root.getChild("tail_rotor");
        this.gun = root.getChild("gun");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Body: 20 wide, 16 tall, 40 long (abs y 4..20)
        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-10.0F, -20.0F, -22.0F, 20.0F, 16.0F, 40.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        // Windshield nose in front of the body
        root.addOrReplaceChild("nose",
                CubeListBuilder.create().texOffs(0, 40).addBox(-8.0F, -18.0F, -30.0F, 16.0F, 12.0F, 8.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        // Tail boom
        root.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(0, 62).addBox(-3.0F, -18.0F, 18.0F, 6.0F, 6.0F, 28.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        // Tail fin
        root.addOrReplaceChild("fin",
                CubeListBuilder.create().texOffs(70, 62).addBox(-1.0F, -28.0F, 40.0F, 2.0F, 12.0F, 8.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        // Mast: from the top of the body up to the rotor
        root.addOrReplaceChild("mast",
                CubeListBuilder.create().texOffs(130, 0).addBox(-2.0F, -44.0F, -3.0F, 4.0F, 24.0F, 4.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        // Main rotor (two crossed blades), spins around the vertical axis
        root.addOrReplaceChild("rotor",
                CubeListBuilder.create()
                        .texOffs(0, 100).addBox(-28.0F, -1.0F, -2.0F, 56.0F, 1.0F, 4.0F)
                        .texOffs(0, 108).addBox(-2.0F, -1.0F, -28.0F, 4.0F, 1.0F, 56.0F),
                PartPose.offset(0.0F, -20.0F, -1.0F));

        // Tail rotor (two crossed blades), spins around the X axis
        root.addOrReplaceChild("tail_rotor",
                CubeListBuilder.create()
                        .texOffs(130, 100).addBox(0.0F, -7.0F, -1.0F, 1.0F, 14.0F, 2.0F)
                        .texOffs(140, 100).addBox(0.0F, -1.0F, -7.0F, 1.0F, 2.0F, 14.0F),
                PartPose.offset(2.0F, 0.0F, 44.0F));

        // Landing skids
        root.addOrReplaceChild("skid_r",
                CubeListBuilder.create().texOffs(0, 170).addBox(-1.0F, 0.0F, -20.0F, 2.0F, 2.0F, 40.0F),
                PartPose.offset(-11.0F, 22.0F, -2.0F));
        root.addOrReplaceChild("skid_l",
                CubeListBuilder.create().texOffs(0, 170).addBox(-1.0F, 0.0F, -20.0F, 2.0F, 2.0F, 40.0F),
                PartPose.offset(11.0F, 22.0F, -2.0F));

        // Struts connecting the skids to the body
        float[] strutX = {-11.0F, 11.0F, -11.0F, 11.0F};
        float[] strutZ = {-12.0F, -12.0F, 8.0F, 8.0F};
        for (int i = 0; i < 4; i++) {
            root.addOrReplaceChild("strut_" + i,
                    CubeListBuilder.create().texOffs(90, 170).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                    PartPose.offset(strutX[i], 18.0F, strutZ[i]));
        }

        // Gun under the nose, follows the pilot's pitch
        root.addOrReplaceChild("gun",
                CubeListBuilder.create().texOffs(0, 215).addBox(-1.5F, -1.5F, -14.0F, 3.0F, 3.0F, 16.0F),
                PartPose.offset(0.0F, 21.0F, -22.0F));

        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        // Rotors spin while somebody sits in the helicopter or it is in the air.
        if (entity.isVehicle() || !entity.onGround()) {
            this.rotor.yRot = ageInTicks * 1.4F;
            this.tailRotor.xRot = ageInTicks * 2.0F;
        }
        // Negative pitch = looking up.
        this.gun.xRot = Mth.clamp(headPitch, -30.0F, 30.0F) * ((float) Math.PI / 180F);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
