package br.injogavel;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScreenManager;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.util.InputMappings;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.lwjgl.glfw.GLFW;

/** Client-only keybinds; ability validation and effects run on the server. */
@Mod.EventBusSubscriber(modid = InjogavelMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ClientKeyBindings {
    private static KeyBinding cycleAbility;
    private static KeyBinding activateAbility;
    private static KeyBinding specialAbility;
    private static KeyBinding openDnaScreen;

    private ClientKeyBindings() {}

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            cycleAbility = new KeyBinding("key.injogavel.cycle",
                    InputMappings.Type.KEYSYM, GLFW.GLFW_KEY_R, "key.categories.injogavel");
            activateAbility = new KeyBinding("key.injogavel.activate",
                    InputMappings.Type.KEYSYM, GLFW.GLFW_KEY_G, "key.categories.injogavel");
            specialAbility = new KeyBinding("key.injogavel.special",
                    InputMappings.Type.KEYSYM, GLFW.GLFW_KEY_V, "key.categories.injogavel");
            openDnaScreen = new KeyBinding("key.injogavel.dna_screen",
                    InputMappings.Type.KEYSYM, GLFW.GLFW_KEY_O, "key.categories.injogavel");
            ClientRegistry.registerKeyBinding(cycleAbility);
            ClientRegistry.registerKeyBinding(activateAbility);
            ClientRegistry.registerKeyBinding(specialAbility);
            ClientRegistry.registerKeyBinding(openDnaScreen);
            ScreenManager.registerFactory(FabricatorRegistry.FABRICATOR_MENU.get(), FabricatorScreen::new);
            MinecraftForge.EVENT_BUS.addListener(ClientKeyBindings::onClientTick);
        });
    }

    private static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.world == null) return;
        if (cycleAbility != null && cycleAbility.isPressed()) AbilityNetwork.sendToServer(0);
        if (activateAbility != null && activateAbility.isPressed()) AbilityNetwork.sendToServer(1);
        if (specialAbility != null && specialAbility.isPressed()) AbilityNetwork.sendToServer(2);
        if (openDnaScreen != null && openDnaScreen.isPressed() && minecraft.currentScreen == null) {
            int main = OmnitrixRegistry.getGeneration(minecraft.player.getHeldItemMainhand().getItem());
            int off = OmnitrixRegistry.getGeneration(minecraft.player.getHeldItemOffhand().getItem());
            if (main >= 0 || off >= 0) minecraft.displayGuiScreen(new OmnitrixDnaScreen());
        }
    }
}
