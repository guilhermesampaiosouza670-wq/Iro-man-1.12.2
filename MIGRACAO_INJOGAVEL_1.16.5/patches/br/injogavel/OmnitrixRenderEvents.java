package br.injogavel;

import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.client.renderer.entity.model.PlayerModel;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Hides the vanilla player mesh only during an active alien transformation. */
@Mod.EventBusSubscriber(modid = InjogavelMod.MODID, value = Dist.CLIENT)
public final class OmnitrixRenderEvents {
    private OmnitrixRenderEvents() {}
    @SubscribeEvent
    public static void onPlayerRenderPre(RenderPlayerEvent.Pre event) {
        if (!OmnitrixHud.isTransformed(event.getPlayer().getUniqueID())) return;
        PlayerModel<?> model = event.getRenderer().getEntityModel();
        model.setAllVisible(false);
    }
    @SubscribeEvent
    public static void onPlayerRenderPost(RenderPlayerEvent.Post event) {
        if (!OmnitrixHud.isTransformed(event.getPlayer().getUniqueID())) return;
        event.getRenderer().getEntityModel().setAllVisible(true);
    }
}
