package sebastrn.refineddelight;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.network.IContainerFactory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import sebastrn.refineddelight.menu.WirelessCookingPotMenu;

public final class RDMenus {

    private static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, RefinedDelight.ID);

    public static final DeferredHolder<MenuType<?>, MenuType<WirelessCookingPotMenu>> WIRELESS_COOKING_POT =
            MENUS.register("wireless_cooking_pot",
                    () -> IMenuTypeExtension.create((IContainerFactory<WirelessCookingPotMenu>) WirelessCookingPotMenu::new));

    private RDMenus() {
    }

    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
    }
}
