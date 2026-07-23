package sebastrn.refineddelight.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import sebastrn.refineddelight.RDMenus;
import sebastrn.refineddelight.RefinedDelight;

@EventBusSubscriber(modid = RefinedDelight.ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {

    private ClientSetup() {
    }

    @SubscribeEvent
    public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(RDMenus.WIRELESS_COOKING_POT.get(), WirelessCookingPotScreen::new);
    }

    // No colour handlers: the pot now ships its own textures rather than tinting Farmer's Delight's, so there is no
    // tintindex left in the model to multiply against.
}
