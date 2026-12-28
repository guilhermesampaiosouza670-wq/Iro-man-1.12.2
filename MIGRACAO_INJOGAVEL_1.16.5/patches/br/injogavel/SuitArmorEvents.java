package br.injogavel;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import java.util.Arrays;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Sneak + right-click a block to open/close an equipped original openable helmet. */
@Mod.EventBusSubscriber(modid = InjogavelMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SuitArmorEvents {
    private SuitArmorEvents() {}

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        PlayerEntity player = event.getPlayer();
        if (player.world.isRemote || !player.isSneaking()) return;
        java.util.List<ItemStack> openableParts = new java.util.ArrayList<>();
        boolean anyOpen = false;
        for (EquipmentSlotType slot : Arrays.asList(
                EquipmentSlotType.HEAD, EquipmentSlotType.CHEST,
                EquipmentSlotType.LEGS, EquipmentSlotType.FEET)) {
            ItemStack stack = player.getItemStackFromSlot(slot);
            if (stack.isEmpty() || !(stack.getItem() instanceof SuitArmorItem)) continue;
            SuitArmorItem armor = (SuitArmorItem) stack.getItem();
            if (!armor.isOpenable()) continue;
            openableParts.add(stack);
            anyOpen |= SuitArmorItem.isHelmetOpen(stack);
        }
        if (openableParts.isEmpty()) return;

        boolean open = !anyOpen;
        for (ItemStack stack : openableParts) SuitArmorItem.setHelmetOpen(stack, open);
        player.sendStatusMessage(new StringTextComponent(open
                ? "§aPartes móveis da armadura abertas." : "§ePartes móveis da armadura fechadas."), true);
        event.setCanceled(true);
        event.setCancellationResult(ActionResultType.SUCCESS);
    }
}
