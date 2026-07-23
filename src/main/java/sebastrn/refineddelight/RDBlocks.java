package sebastrn.refineddelight;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import sebastrn.refineddelight.block.WirelessCookingPotBlock;

public final class RDBlocks {

    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, RefinedDelight.ID);

    public static final DeferredHolder<Block, WirelessCookingPotBlock> WIRELESS_COOKING_POT =
            BLOCKS.register("wireless_cooking_pot", () -> new WirelessCookingPotBlock(
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).sound(SoundType.LANTERN).strength(0.5f).noOcclusion()));

    private RDBlocks() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}
