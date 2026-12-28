package br.injogavel;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.container.SimpleNamedContainerProvider;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.fml.network.NetworkHooks;

/** Tiered fabrication bench. Every tier opens the same count-aware 13-input interface. */
public final class FabricatorBlock extends Block {
    private final int tier;

    public FabricatorBlock(int tier, Properties properties) {
        super(properties);
        this.tier = tier;
    }

    public int getTier() {
        return tier;
    }

    @Override
    public ActionResultType onBlockActivated(BlockState state, World world, BlockPos pos,
            PlayerEntity player, Hand hand, BlockRayTraceResult hit) {
        if (world.isRemote) return ActionResultType.SUCCESS;
        if (player instanceof ServerPlayerEntity) {
            String title = "Fabricator Tier " + tier;
            NetworkHooks.openGui((ServerPlayerEntity) player,
                    new SimpleNamedContainerProvider(
                            (windowId, inventory, opener) ->
                                    new FabricatorMenu(windowId, inventory, pos, tier),
                            new StringTextComponent(title)),
                    buffer -> {
                        buffer.writeBlockPos(pos);
                        buffer.writeVarInt(tier);
                    });
        }
        return ActionResultType.CONSUME;
    }
}
