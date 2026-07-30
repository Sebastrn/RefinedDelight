package sebastrn.refineddelight;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;
import sebastrn.refineddelight.integration.theoneprobe.TheOneProbeAddon;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import sebastrn.refineddelight.config.ServerConfig;
import sebastrn.refineddelight.item.WirelessCookingPotItem;

/**
 * Refined Delight — cook Farmer's Delight meals straight from a Refined Storage network.
 *
 * <p>Adds the <em>Wireless Cooking Pot</em>: a Farmer's-Delight-style cooking pot that still needs a heat source below
 * it to cook, but draws its ingredients from a Refined Storage network it binds to wirelessly (sneak + right-click any
 * block of that network), paying for that network access out of its own battery. Reach then comes from the network's
 * Wireless Transmitters, whose range and dimension rules — including any RSInfinityBooster upgrades — are honoured
 * automatically. It does not extend or modify Farmer's Delight; it only reads FD's cooking recipes and reacts to FD's
 * heat-source tags.
 */
@Mod(RefinedDelight.ID)
public final class RefinedDelight {
    public static final String ID = "refineddelight";
    public static final ServerConfig SERVER_CONFIG = new ServerConfig();

    public RefinedDelight(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.SERVER, SERVER_CONFIG.getSpec());

        RDBlocks.register(modEventBus);
        RDItems.register(modEventBus);
        RDBlockEntities.register(modEventBus);
        RDMenus.register(modEventBus);
        RDAttachments.register(modEventBus);
        RDCreativeTab.register(modEventBus);

        modEventBus.addListener(this::registerCapabilities);
        modEventBus.addListener(this::enqueueIMC);
    }

    /**
     * Expose the Wireless Cooking Pot's battery as a Forge energy store so it charges from any FE source: the ITEM cap
     * lets it charge in a player's inventory (wireless chargers, an FE charging slot), and the BLOCK cap lets a placed
     * pot be charged by energy cables (Mekanism, Flux, any FE transport) — which is also what makes those cables
     * visually connect to it.
     */
    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerItem(
                Capabilities.EnergyStorage.ITEM,
                (stack, ctx) -> new WirelessCookingPotItem.PotEnergyStorage(stack),
                RDItems.WIRELESS_COOKING_POT.get());
        // Only the four horizontal faces accept a cable: a connection into the pot's top would clash with the meal
        // spout, and its bottom sits on the heat source, so both are refused (null). A sideless query still resolves.
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                RDBlockEntities.WIRELESS_COOKING_POT.get(),
                (be, side) -> side == Direction.UP || side == Direction.DOWN ? null : be.getEnergyStorage());
    }

    /**
     * Hand our probe provider to The One Probe, if it is installed. The {@link ModList} check comes first so the addon
     * class — and with it every TOP type it references — is never loaded when TOP is absent, keeping TOP optional.
     */
    private void enqueueIMC(InterModEnqueueEvent event) {
        if (ModList.get().isLoaded(TheOneProbeAddon.MOD_ID)) {
            TheOneProbeAddon.register();
        }
    }
}
