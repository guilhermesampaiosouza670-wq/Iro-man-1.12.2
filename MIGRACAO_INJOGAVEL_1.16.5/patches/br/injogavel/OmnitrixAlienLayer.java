package br.injogavel;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.IEntityRenderer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.entity.model.PlayerModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.entity.player.AbstractClientPlayerEntity;

/** Renders a real 3D alien silhouette over the player while an Omnitrix form is active. */
public final class OmnitrixAlienLayer extends LayerRenderer<AbstractClientPlayerEntity, PlayerModel<AbstractClientPlayerEntity>> {
    private static final Map<String, Appearance> APPEARANCES = new HashMap<>();

    public OmnitrixAlienLayer(IEntityRenderer<AbstractClientPlayerEntity, PlayerModel<AbstractClientPlayerEntity>> renderer) {
        super(renderer);
    }

    @Override
    public void render(MatrixStack matrices, IRenderTypeBuffer buffers, int packedLight,
            AbstractClientPlayerEntity player, float limbSwing, float limbSwingAmount,
            float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        String form = OmnitrixHud.getActiveForm(player.getUniqueID());
        if (form.isEmpty()) return;

        Appearance appearance = APPEARANCES.computeIfAbsent(form, OmnitrixAlienLayer::createAppearance);
        PlayerModel<AbstractClientPlayerEntity> model = appearance.model;
        setPartsVisible(model, true);
        model.setLivingAnimations(player, limbSwing, limbSwingAmount, partialTicks);
        model.setRotationAngles(player, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        // Procedural idle motion keeps the alien silhouette alive without external animation libraries.
        float pulse = MathHelper.sin(ageInTicks * 0.075F);
        model.bipedBody.rotateAngleY += pulse * 0.035F;
        model.bipedHead.rotateAngleY += pulse * 0.018F;
        if (appearance.wings != null) {
            float flap = MathHelper.sin(ageInTicks * 0.42F) * 0.48F;
            appearance.wings[0].rotateAngleZ = -0.32F - flap;
            appearance.wings[1].rotateAngleZ = 0.32F + flap;
        }
        if (appearance.movingTail != null) {
            float sway = MathHelper.sin(ageInTicks * 0.16F) * 0.24F;
            for (int i = 0; i < appearance.movingTail.length; i++) {
                ModelRenderer segment = appearance.movingTail[i];
                segment.rotateAngleY = sway * (i % 2 == 0 ? 1.0F : -1.25F);
                segment.rotateAngleX = MathHelper.sin(ageInTicks * 0.11F + i * 0.6F) * 0.045F;
            }
        }

        matrices.push();
        matrices.scale(appearance.scaleX, appearance.scaleY, appearance.scaleZ);
        IVertexBuilder vertex = buffers.getBuffer(RenderType.getEntityCutoutNoCull(appearance.texture));
        model.render(matrices, vertex, packedLight, OverlayTexture.NO_OVERLAY,
                1.0F, 1.0F, 1.0F, 1.0F);
        matrices.pop();
    }


    private static void setPartsVisible(PlayerModel<?> model, boolean visible) {
        model.bipedHead.showModel = visible;
        model.bipedHeadwear.showModel = visible;
        model.bipedBody.showModel = visible;
        model.bipedRightArm.showModel = visible;
        model.bipedLeftArm.showModel = visible;
        model.bipedRightLeg.showModel = visible;
        model.bipedLeftLeg.showModel = visible;
    }

    private static Appearance createAppearance(String form) {
        PlayerModel<AbstractClientPlayerEntity> model = new PlayerModel<>(0.0F, false);
        setPartsVisible(model, true);
        String base = baseForm(form);

        // Broad body proportions are adjusted per family before adding distinctive anatomy.
        float sx = 1.0F, sy = 1.0F, sz = 1.0F;
        if (base.equals("tetramand")) { sx = 1.13F; sy = 1.08F; }
        if (base.equals("vaxasaurian")) { sx = 1.34F; sy = 1.22F; sz = 1.18F; }
        if (base.equals("galvan")) { sx = 0.68F; sy = 0.70F; sz = 0.72F; }
        if (base.equals("nanomech")) { sx = 0.72F; sy = 0.78F; sz = 0.72F; }
        if (base.equals("polymorph")) { sx = 1.10F; sy = 0.94F; sz = 1.08F; }
        if (base.equals("vulpimancer")) { sx = 1.04F; sy = 0.94F; sz = 1.12F; }
        if (form.startsWith("ultimate_")) { sx *= 1.06F; sy *= 1.05F; }

        // Every extra is an actual cuboid in the 3D model, not a flat portrait overlay.
        if (base.equals("tetramand")) addFourArms(model);
        if (base.equals("pyronite")) addCrownAndShoulderSpines(model, 0.9F);
        if (base.equals("kineceleran") || base.equals("citrakayah")) addSpeedCrest(model);
        if (base.equals("petrosapien") || base.equals("crystalsapien")) addCrystalArmor(model);
        if (base.equals("ectonurite") || base.equals("necrofriggian")) addSpectralHood(model);
        if (base.equals("vulpimancer")) {
            addBeastEarsAndMuzzle(model);
            addBeastClaws(model);
        }
        if (base.equals("galvanic_mechamorph")) addTechCrest(model);
        if (base.equals("galvan")) addGalvanHead(model);
        ModelRenderer[] wings = null;
        if (base.equals("lepidopterran") || base.equals("aerophibian") || base.equals("necrofriggian")) {
            wings = addWings(model);
        }
        ModelRenderer[] movingTail = null;
        if (base.equals("vaxasaurian")) movingTail = addDinosaurArmorAndTail(model);
        if (base.equals("kineceleran") || base.equals("citrakayah")) movingTail = addSpeedTail(model);
        if (base.equals("piscciss_volan")) addAquaticFins(model);
        if (base.equals("sonorosian")) addSoundDiscs(model);
        if (base.equals("polymorph")) addGelRidges(model);
        if (base.equals("florauna")) addLeafCrown(model);
        if (base.equals("amperi")) addEnergyAntennae(model);
        if (base.equals("arburian_pelarota")) addBallArmor(model);
        if (form.startsWith("ultimate_")) addUltimatePlates(model);

        String textureName = form;
        ResourceLocation texture = new ResourceLocation(InjogavelMod.MODID,
                "textures/entity/omnitrix/" + textureName + ".png");
        return new Appearance(model, texture, sx, sy, sz, wings, movingTail);
    }

    private static String baseForm(String form) {
        if (form.equals("ultimate_galvanic")) return "galvanic_mechamorph";
        if (form.equals("ultimate_arburian")) return "arburian_pelarota";
        if (form.equals("ultimate_petorosapien")) return "petrosapien";
        if (form.startsWith("ultimate_")) return form.substring("ultimate_".length());
        return form;
    }

    private static ModelRenderer extra(PlayerModel<?> model, ModelRenderer parent,
            int u, int v, float px, float py, float pz,
            float x, float y, float z, int w, int h, int d) {
        ModelRenderer part = new ModelRenderer(model, u, v);
        part.setRotationPoint(px, py, pz);
        part.addBox(x, y, z, w, h, d);
        parent.addChild(part);
        return part;
    }

    private static void addFourArms(PlayerModel<?> m) {
        extra(m, m.bipedBody, 40, 16, -5.0F, 5.0F, 0.0F, -2.0F, -1.0F, -2.0F, 4, 9, 4);
        extra(m, m.bipedBody, 40, 16, 5.0F, 5.0F, 0.0F, -2.0F, -1.0F, -2.0F, 4, 9, 4);
        extra(m, m.bipedBody, 16, 16, 0.0F, 1.5F, 0.0F, -5.0F, -1.0F, -2.5F, 10, 5, 5);
    }

    private static void addCrownAndShoulderSpines(PlayerModel<?> m, float s) {
        extra(m, m.bipedHead, 0, 0, 0, -6, -3, -1, -4, -1, 2, 5, 2);
        extra(m, m.bipedHead, 0, 0, -3, -5, -1, -1, -3, -1, 2, 4, 2);
        extra(m, m.bipedHead, 0, 0, 3, -5, -1, -1, -3, -1, 2, 4, 2);
        extra(m, m.bipedBody, 16, 16, -4, 1, 0, -3, -3, -2, 3, 5, 4);
        extra(m, m.bipedBody, 16, 16, 4, 1, 0, 0, -3, -2, 3, 5, 4);
    }

    private static void addSpeedCrest(PlayerModel<?> m) {
        extra(m, m.bipedHead, 0, 0, 0, -3, 2, -1, -2, 2, 2, 3, 5);
        extra(m, m.bipedHead, 0, 0, -3, -1, -1, -2, -2, -1, 3, 2, 2);
        extra(m, m.bipedHead, 0, 0, 3, -1, -1, -1, -2, -1, 3, 2, 2);
        extra(m, m.bipedBody, 16, 16, 0, 2, 2, -2, 0, 1, 4, 8, 3);
    }

    private static void addCrystalArmor(PlayerModel<?> m) {
        extra(m, m.bipedBody, 16, 16, -4, 1, 0, -4, -3, -3, 4, 6, 6);
        extra(m, m.bipedBody, 16, 16, 4, 1, 0, 0, -3, -3, 4, 6, 6);
        extra(m, m.bipedHead, 0, 0, -3, -5, 0, -2, -4, -2, 3, 5, 3);
        extra(m, m.bipedHead, 0, 0, 3, -5, 0, -1, -4, -2, 3, 5, 3);
        extra(m, m.bipedBody, 32, 0, 0, 8, 0, -1, -2, -3, 2, 7, 2);
    }

    private static void addSpectralHood(PlayerModel<?> m) {
        extra(m, m.bipedHead, 0, 0, 0, -5, 0, -5, -3, -5, 10, 2, 10);
        extra(m, m.bipedBody, 16, 16, 0, 0, 2, -4, 0, 0, 8, 12, 2);
        extra(m, m.bipedBody, 16, 16, -3, 9, 0, -2, 0, 0, 4, 5, 2);
    }

    private static void addBeastEarsAndMuzzle(PlayerModel<?> m) {
        extra(m, m.bipedHead, 0, 0, -3, -5, 0, -2, -4, -1, 3, 5, 3);
        extra(m, m.bipedHead, 0, 0, 3, -5, 0, -1, -4, -1, 3, 5, 3);
        extra(m, m.bipedHead, 0, 0, 0, -1, -4, -2, -2, -4, 4, 3, 4);
        extra(m, m.bipedBody, 16, 16, 0, 2, 1, -3, 0, 0, 6, 7, 3);
    }

    private static void addTechCrest(PlayerModel<?> m) {
        extra(m, m.bipedHead, 0, 0, 0, -7, 0, -1, -3, -1, 2, 4, 2);
        extra(m, m.bipedBody, 16, 16, -4, 3, 0, -2, -2, -3, 4, 5, 6);
        extra(m, m.bipedBody, 16, 16, 4, 3, 0, -2, -2, -3, 4, 5, 6);
        extra(m, m.bipedBody, 32, 0, 0, 8, -2, -1, -1, 2, 5, 2, 2);
    }

    private static void addGalvanHead(PlayerModel<?> m) {
        extra(m, m.bipedHead, 0, 0, 0, -2, -3, -3, -3, -2, 6, 5, 5);
        extra(m, m.bipedHead, 0, 0, -3, -6, 0, -1, -2, -1, 2, 3, 2);
        extra(m, m.bipedHead, 0, 0, 3, -6, 0, -1, -2, -1, 2, 3, 2);
    }

    private static ModelRenderer[] addWings(PlayerModel<?> m) {
        ModelRenderer left = extra(m, m.bipedBody, 16, 16, 3, 1, 1, 0, -1, 0, 9, 1, 12);
        left.rotateAngleZ = -0.32F;
        ModelRenderer right = extra(m, m.bipedBody, 16, 16, -3, 1, 1, -9, -1, 0, 9, 1, 12);
        right.rotateAngleZ = 0.32F;
        extra(m, m.bipedHead, 0, 0, -3, -5, 0, -1, -3, -1, 2, 4, 2);
        extra(m, m.bipedHead, 0, 0, 3, -5, 0, -1, -3, -1, 2, 4, 2);
        return new ModelRenderer[] { left, right };
    }

    private static void addAquaticFins(PlayerModel<?> m) {
        extra(m, m.bipedHead, 0, 0, -4, -3, 0, -2, -4, -1, 3, 7, 2);
        extra(m, m.bipedHead, 0, 0, 4, -3, 0, -1, -4, -1, 3, 7, 2);
        extra(m, m.bipedBody, 16, 16, 0, 8, 2, -1, 0, 0, 2, 10, 8);
        extra(m, m.bipedBody, 32, 0, 0, 11, 7, -3, -1, 0, 6, 2, 7);
    }

    private static ModelRenderer[] addDinosaurArmorAndTail(PlayerModel<?> m) {
        extra(m, m.bipedBody, 16, 16, 0, 1, 2, -4, -1, 0, 8, 6, 5);
        extra(m, m.bipedBody, 32, 0, -4, 4, 1, -3, -1, 0, 6, 5, 5);
        ModelRenderer base = extra(m, m.bipedBody, 32, 0, 0, 10, 4, -3, -1, 0, 6, 5, 5);
        ModelRenderer middle = extra(m, base, 32, 0, 0, 4, 4, -2.5F, -1, 0, 5, 5, 5);
        ModelRenderer tip = extra(m, middle, 32, 0, 0, 4, 4, -1.5F, -1, 0, 3, 5, 4);
        return new ModelRenderer[] { base, middle, tip };
    }

    private static ModelRenderer[] addSpeedTail(PlayerModel<?> m) {
        ModelRenderer base = extra(m, m.bipedBody, 32, 0, 0, 8, 2, -1.5F, 0, 0, 3, 4, 4);
        ModelRenderer middle = extra(m, base, 32, 0, 0, 3, 3, -1.0F, 0, 0, 2, 4, 4);
        ModelRenderer tip = extra(m, middle, 32, 0, 0, 3, 3, -0.5F, 0, 0, 1, 4, 3);
        return new ModelRenderer[] { base, middle, tip };
    }

    private static void addBeastClaws(PlayerModel<?> m) {
        extra(m, m.bipedRightArm, 40, 16, 0, 9, -1, -1, 0, -2, 2, 2, 3);
        extra(m, m.bipedLeftArm, 40, 16, 0, 9, -1, -1, 0, -2, 2, 2, 3);
        extra(m, m.bipedRightLeg, 40, 16, 0, 11, -1, -1, 0, -2, 2, 2, 3);
        extra(m, m.bipedLeftLeg, 40, 16, 0, 11, -1, -1, 0, -2, 2, 2, 3);
    }

    private static void addSoundDiscs(PlayerModel<?> m) {
        extra(m, m.bipedHead, 0, 0, -4, 0, 0, -2, -2, -2, 4, 4, 4);
        extra(m, m.bipedHead, 0, 0, 4, 0, 0, -2, -2, -2, 4, 4, 4);
        extra(m, m.bipedBody, 16, 16, 0, 4, -2, -3, -2, -1, 6, 4, 2);
    }

    private static void addGelRidges(PlayerModel<?> m) {
        extra(m, m.bipedBody, 16, 16, 0, 3, 0, -4, -4, -3, 8, 8, 6);
        extra(m, m.bipedBody, 32, 0, -2, 12, 0, -2, 0, -2, 4, 4, 4);
        extra(m, m.bipedBody, 32, 0, 2, 12, 0, -2, 0, -2, 4, 4, 4);
    }

    private static void addLeafCrown(PlayerModel<?> m) {
        extra(m, m.bipedHead, 0, 0, -3, -6, 0, -1, -4, 0, 2, 5, 2);
        extra(m, m.bipedHead, 0, 0, 3, -6, 0, -1, -4, 0, 2, 5, 2);
        extra(m, m.bipedBody, 16, 16, -4, 3, 0, -2, -3, -2, 4, 7, 4);
        extra(m, m.bipedBody, 16, 16, 4, 3, 0, -2, -3, -2, 4, 7, 4);
    }

    private static void addEnergyAntennae(PlayerModel<?> m) {
        extra(m, m.bipedHead, 0, 0, -3, -6, 0, -1, -5, -1, 2, 6, 2);
        extra(m, m.bipedHead, 0, 0, 3, -6, 0, -1, -5, -1, 2, 6, 2);
        extra(m, m.bipedBody, 16, 16, 0, 7, -3, -3, -2, -1, 6, 4, 2);
    }

    private static void addBallArmor(PlayerModel<?> m) {
        extra(m, m.bipedBody, 16, 16, 0, 2, 2, -5, -2, 0, 10, 8, 5);
        extra(m, m.bipedBody, 32, 0, 0, 9, 3, -4, 0, 0, 8, 7, 5);
        extra(m, m.bipedBody, 32, 0, 0, 15, 4, -3, 0, 0, 6, 6, 4);
    }

    private static void addUltimatePlates(PlayerModel<?> m) {
        extra(m, m.bipedBody, 16, 16, -4, 2, 0, -2, -3, -2, 3, 6, 4);
        extra(m, m.bipedBody, 16, 16, 4, 2, 0, -1, -3, -2, 3, 6, 4);
        extra(m, m.bipedHead, 0, 0, 0, -6, 1, -2, -2, 1, 4, 3, 3);
    }

    private static final class Appearance {
        private final PlayerModel<AbstractClientPlayerEntity> model;
        private final ResourceLocation texture;
        private final float scaleX, scaleY, scaleZ;
        private final ModelRenderer[] wings;
        private final ModelRenderer[] movingTail;
        private Appearance(PlayerModel<AbstractClientPlayerEntity> model, ResourceLocation texture,
                float scaleX, float scaleY, float scaleZ, ModelRenderer[] wings, ModelRenderer[] movingTail) {
            this.model = model;
            this.texture = texture;
            this.scaleX = scaleX;
            this.scaleY = scaleY;
            this.scaleZ = scaleZ;
            this.wings = wings;
            this.movingTail = movingTail;
        }
    }
}