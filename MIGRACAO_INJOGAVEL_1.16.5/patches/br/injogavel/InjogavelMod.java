package br.injogavel;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(InjogavelMod.MODID)
public final class InjogavelMod {
    public static final String MODID = "injogavel";

    public InjogavelMod() {
        SuitRegistry.register(FMLJavaModLoadingContext.get().getModEventBus());
        OmnitrixRegistry.register(FMLJavaModLoadingContext.get().getModEventBus());
        FabricatorRegistry.register(FMLJavaModLoadingContext.get().getModEventBus());
        AbilityNetwork.register();
        MinecraftForge.EVENT_BUS.register(SuitPowerHandler.class);
    }
}
