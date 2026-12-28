package br.injogavel;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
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
        ItemStack helmet = player.getItemStackFromSlot(EquipmentSlotType.HEAD);
        if (!(helmet.getItem() instanceof SuitArmorItem)) return;
        SuitArmorItem armor = (SuitArmorItem) helmet.getItem();
        if (!armor.isOpenable() || !"head".equals(armor.getPart())) return;

        boolean open = !SuitArmorItem.isHelmetOpen(helmet);
        SuitArmorItem.setHelmetOpen(helmet, open);
        player.sendStatusMessage(new StringTextComponent(open
                ? "§aCapacete aberto." : "§eCapacete fechado."), true);
        event.setCanceled(true);
        event.setCancellationResult(ActionResultType.SUCCESS);
    }
}
