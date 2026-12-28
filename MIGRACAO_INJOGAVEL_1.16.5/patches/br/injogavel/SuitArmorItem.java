package br.injogavel;

import java.util.Arrays;
import java.util.Collections;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.entity.model.ModelRenderer;
import net.minecraft.client.util.math.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public final class SuitArmorItem extends ArmorItem {
    private static final String OPEN_TAG = "injogavel_helmet_open";
    private final String texture;
    private final SuitRegistry.SuitDefinition suit;
    private final String part;
    private final SuitPartMetadata.Part metadata;

    public SuitArmorItem(IArmorMaterial material, EquipmentSlotType slot, Item.Properties properties,
            String texture, SuitRegistry.SuitDefinition suit, String part) {
        super(material, slot, properties);
        this.texture = texture;
        this.suit = suit;
        this.part = part;
        this.metadata = SuitPartMetadata.forPart(suit.legacyId, part);
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
        if (type != null && type.equals("overlay")) return null;
        if (metadata != null && metadata.openable && stack != null && stack.hasTag()
                && stack.getTag().getBoolean(OPEN_TAG) && metadata.openTexture != null) {
            return metadata.openTexture;
        }
        return texture;
    }

    public SuitRegistry.SuitDefinition getSuit() { return suit; }
    public String getPart() { return part; }
    public boolean isOpenable() { return metadata != null && metadata.openable; }
    public boolean hasGlowTexture() { return metadata != null && metadata.glow && metadata.glowTexture != null; }
    public String getGlowTexture(ItemStack stack) {
        if (metadata == null || !metadata.glow) return null;
        if (stack != null && stack.hasTag() && stack.getTag().getBoolean(OPEN_TAG)
                && metadata.glowOpenTexture != null) return metadata.glowOpenTexture;
        return metadata.glowTexture;
    }
    public float getOriginalModelScale() { return metadata == null || metadata.modelScale == null ? 1.0F : metadata.modelScale; }

    @Override
    @OnlyIn(Dist.CLIENT)
    @SuppressWarnings("unchecked")
    public <A extends BipedModel<?>> A getArmorModel(LivingEntity entityLiving, ItemStack itemStack,
            EquipmentSlotType armorSlot, A defaultModel) {
        float scale = getOriginalModelScale();
        if (Math.abs(scale - 1.0F) < 0.0001F) return null;
        return (A) new ScaledArmorModel((BipedModel<?>) defaultModel, scale);
    }

    @OnlyIn(Dist.CLIENT)
    private static final class ScaledArmorModel<T extends LivingEntity> extends BipedModel<T> {
        private final float scale;

        @SuppressWarnings("unchecked")
        ScaledArmorModel(BipedModel<?> original, float scale) {
            super(0.0F);
            this.scale = Math.max(0.0F, Math.min(4.0F, scale));
            this.bipedHead = original.bipedHead;
            this.bipedHeadwear = original.bipedHeadwear;
            this.bipedBody = original.bipedBody;
            this.bipedRightArm = original.bipedRightArm;
            this.bipedLeftArm = original.bipedLeftArm;
            this.bipedRightLeg = original.bipedRightLeg;
            this.bipedLeftLeg = original.bipedLeftLeg;
            this.isChild = original.isChild;
            this.isSneak = original.isSneak;
            this.isSitting = original.isSitting;
            this.swingProgress = original.swingProgress;
            this.rightArmPose = original.rightArmPose;
            this.leftArmPose = original.leftArmPose;
        }

        @Override
        protected Iterable<ModelRenderer> headParts() {
            return Collections.singletonList(bipedHead);
        }

        @Override
        protected Iterable<ModelRenderer> bodyParts() {
            return Arrays.asList(bipedBody, bipedRightArm, bipedLeftArm, bipedRightLeg, bipedLeftLeg);
        }

        @Override
        public void renderToBuffer(MatrixStack matrices, IVertexBuilder buffer, int packedLight,
                int packedOverlay, float red, float green, float blue, float alpha) {
            matrices.push();
            matrices.translate(0.0D, 1.5D * (1.0D - scale), 0.0D);
            matrices.scale(scale, scale, scale);
            super.renderToBuffer(matrices, buffer, packedLight, packedOverlay, red, green, blue, alpha);
            matrices.pop();
        }
    }

    public static boolean isHelmetOpen(ItemStack stack) {
        return stack != null && stack.hasTag() && stack.getTag().getBoolean(OPEN_TAG);
    }
    public static void setHelmetOpen(ItemStack stack, boolean open) {
        if (stack != null) stack.getOrCreateTag().putBoolean(OPEN_TAG, open);
    }
}
