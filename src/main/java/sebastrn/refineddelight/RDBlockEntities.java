package sebastrn.refineddelight;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import sebastrn.refineddelight.blockentity.WirelessCookingPotBlockEntity;

public final class RDBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> REGISTRY =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, RefinedDelight.ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WirelessCookingPotBlockEntity>> WIRELESS_COOKING_POT =
            REGISTRY.register("wireless_cooking_pot", () -> BlockEntityType.Builder
                    .of(WirelessCookingPotBlockEntity::new, RDBlocks.WIRELESS_COOKING_POT.get()).build(null));

    private RDBlockEntities() {
    }

    public static void register(IEventBus modEventBus) {
        REGISTRY.register(modEventBus);
    }
}
