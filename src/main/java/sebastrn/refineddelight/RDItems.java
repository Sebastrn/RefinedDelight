package sebastrn.refineddelight;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import sebastrn.refineddelight.item.WirelessCookingPotItem;

public final class RDItems {

    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, RefinedDelight.ID);

    public static final DeferredHolder<Item, WirelessCookingPotItem> WIRELESS_COOKING_POT =
            ITEMS.register("wireless_cooking_pot", () -> new WirelessCookingPotItem(
                    RDBlocks.WIRELESS_COOKING_POT.get(), new Item.Properties().stacksTo(1)));

    private RDItems() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
