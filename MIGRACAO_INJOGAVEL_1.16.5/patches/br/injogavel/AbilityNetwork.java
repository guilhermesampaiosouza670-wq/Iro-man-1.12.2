package br.injogavel;

import java.util.function.Supplier;
import java.util.UUID;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.simple.SimpleChannel;

/** Server-authoritative keybind channel plus compact Omnitrix HUD state sync. */
public final class AbilityNetwork {
    private static final String PROTOCOL = "3";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(InjogavelMod.MODID, "abilities"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private AbilityNetwork() {}

    public static void register() {
        CHANNEL.registerMessage(0, AbilityMessage.class, AbilityMessage::encode,
                AbilityMessage::decode, AbilityMessage::handle);
        CHANNEL.registerMessage(1, HudMessage.class, HudMessage::encode,
                HudMessage::decode, HudMessage::handle);
    }

    public static void sendToServer(int action) {
        CHANNEL.sendToServer(new AbilityMessage(action));
    }

    public static void sendHudState(ServerPlayerEntity player, boolean visible, int generation,
            int index, String formId, int ticksRemaining, int cooldownRemaining) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                new HudMessage(player.getUniqueID(), visible, generation, index, formId, ticksRemaining, cooldownRemaining));
    }

    public static final class AbilityMessage {
        private final int action;
        private AbilityMessage(int action) { this.action = action; }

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
                if (message.action >= 100 && message.action < 130) {
                    OmnitrixHudSyncHandler.selectForm(player, message.action - 100);
                } else if (message.action == 0) {
                    SuitPowerHandler.cycleAbility(player);
                } else if (message.action == 1) {
                    SuitPowerHandler.activateAbility(player);
                } else if (message.action == 2) {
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

    public static final class HudMessage {
        private final UUID playerId;
        private final boolean visible;
        private final int generation;
        private final int index;
        private final String formId;
        private final int ticksRemaining;
        private final int cooldownRemaining;

        private HudMessage(UUID playerId, boolean visible, int generation, int index, String formId,
                int ticksRemaining, int cooldownRemaining) {
            this.playerId = playerId;
            this.visible = visible;
            this.generation = generation;
            this.index = index;
            this.formId = formId == null ? "" : formId;
            this.ticksRemaining = Math.max(0, ticksRemaining);
            this.cooldownRemaining = Math.max(0, cooldownRemaining);
        }

        private static void encode(HudMessage message, PacketBuffer buffer) {
            buffer.writeUniqueId(message.playerId);
            buffer.writeBoolean(message.visible);
            buffer.writeVarInt(message.generation);
            buffer.writeVarInt(message.index);
            buffer.writeString(message.formId, 64);
            buffer.writeVarInt(message.ticksRemaining);
            buffer.writeVarInt(message.cooldownRemaining);
        }

        private static HudMessage decode(PacketBuffer buffer) {
            return new HudMessage(buffer.readUniqueId(), buffer.readBoolean(), buffer.readVarInt(), buffer.readVarInt(),
                    buffer.readString(64), buffer.readVarInt(), buffer.readVarInt());
        }

        private static void handle(HudMessage message, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> DistExecutor.safeRunWhenOn(Dist.CLIENT,
                    () -> () -> OmnitrixHud.update(message.playerId, message.visible, message.generation, message.index,
                            message.formId, message.ticksRemaining, message.cooldownRemaining)));
            context.setPacketHandled(true);
        }
    }
}
