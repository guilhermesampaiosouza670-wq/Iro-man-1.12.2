package br.injogavel;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Renders the original separate emissive armor atlases as a full-bright overlay. */
@Mod.EventBusSubscriber(modid = InjogavelMod.MODID, value = Dist.CLIENT)
public final class SuitArmorGlowRenderer {
    private SuitArmorGlowRenderer() {}

    @SubscribeEvent
    public static void afterPlayerRender(RenderPlayerEvent.Post event) {
        PlayerEntity player = event.getPlayer();
        renderPart(event, player, EquipmentSlotType.HEAD, 0.5F);
        renderPart(event, player, EquipmentSlotType.CHEST, 0.5F);
        renderPart(event, player, EquipmentSlotType.LEGS, 0.25F);
        renderPart(event, player, EquipmentSlotType.FEET, 0.5F);
    }

    private static void renderPart(RenderPlayerEvent.Post event, PlayerEntity player,
            EquipmentSlotType slot, float modelSize) {
        ItemStack stack = player.getItemStackFromSlot(slot);
        if (stack.isEmpty() || !(stack.getItem() instanceof SuitArmorItem)) return;
        SuitArmorItem item = (SuitArmorItem) stack.getItem();
        String glowTexture = item.getGlowTexture(stack);
        float modelScale = Math.max(0.0F, Math.min(4.0F, item.getOriginalModelScale()));
        if (glowTexture == null || glowTexture.isEmpty() || modelScale <= 0.0001F) return;

        BipedModel<PlayerEntity> model = new BipedModel<>(modelSize);
        model.bipedHead.showModel = slot == EquipmentSlotType.HEAD;
        model.bipedBody.showModel = slot == EquipmentSlotType.CHEST || slot == EquipmentSlotType.LEGS;
        model.bipedRightArm.showModel = slot == EquipmentSlotType.CHEST;
        model.bipedLeftArm.showModel = slot == EquipmentSlotType.CHEST;
        model.bipedRightLeg.showModel = slot == EquipmentSlotType.LEGS || slot == EquipmentSlotType.FEET;
        model.bipedLeftLeg.showModel = slot == EquipmentSlotType.LEGS || slot == EquipmentSlotType.FEET;
        model.isSneak = player.isCrouching();
        float partial = event.getPartialRenderTick();
        float age = player.ticksExisted + partial;
        model.setLivingAnimations(player, player.limbSwing, player.limbSwingAmount, partial);
        model.setRotationAngles(player, player.limbSwing, player.limbSwingAmount, age,
                player.rotationYawHead - player.renderYawOffset, player.rotationPitch);

        ResourceLocation texture = new ResourceLocation(glowTexture);
        event.getMatrixStack().push();
        event.getMatrixStack().translate(0.0D, 1.5D * (1.0D - modelScale), 0.0D);
        event.getMatrixStack().scale(modelScale, modelScale, modelScale);
        model.render(event.getMatrixStack(),
                event.getBuffers().getBuffer(RenderType.getEyes(texture)),
                0xF000F0, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        event.getMatrixStack().pop();
    }
}
