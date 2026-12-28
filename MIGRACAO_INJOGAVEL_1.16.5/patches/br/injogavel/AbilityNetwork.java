package br.injogavel;

import java.util.function.Supplier;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.simple.SimpleChannel;

/** Server-authoritative channel for suit and Omnitrix ability keybinds. */
public final class AbilityNetwork {
    private static final String PROTOCOL = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(InjogavelMod.MODID, "abilities"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private AbilityNetwork() {}

    public static void register() {
        CHANNEL.registerMessage(0, AbilityMessage.class, AbilityMessage::encode,
                AbilityMessage::decode, AbilityMessage::handle);
    }

    public static void sendToServer(int action) {
        CHANNEL.sendToServer(new AbilityMessage(action));
    }

    public static final class AbilityMessage {
        private final int action;

        private AbilityMessage(int action) {
            this.action = action;
        }

        private static void encode(AbilityMessage message, PacketBuffer buffer) {
            buffer.writeVarInt(message.action);
        }

        private static AbilityMessage decode(PacketBuffer buffer) {
            return new AbilityMessage(buffer.readVarInt());
        }

        private static void handle(AbilityMessage message, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> {
                ServerPlayerEntity player = context.getSender();
                if (player == null) return;
                if (message.action == 0) SuitPowerHandler.cycleAbility(player);
                if (message.action == 1) SuitPowerHandler.activateAbility(player);
                if (message.action == 2) {
                    if (OmnitrixHandler.isHoldingController(player)) {
                        OmnitrixSpecialAbilityHandler.activate(player);
                    } else {
                        player.sendStatusMessage(new net.minecraft.util.text.StringTextComponent(
                                "§2[OMNITRIX] §fSegure um controlador para usar a habilidade especial."), true);
                    }
                }
            });
            context.setPacketHandled(true);
        }
    }
}
