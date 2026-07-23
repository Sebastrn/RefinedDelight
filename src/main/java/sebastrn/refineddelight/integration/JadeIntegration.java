package sebastrn.refineddelight.integration;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;
import sebastrn.refineddelight.RefinedDelight;
import sebastrn.refineddelight.block.WirelessCookingPotBlock;
import sebastrn.refineddelight.blockentity.WirelessCookingPotBlockEntity;
import sebastrn.refineddelight.item.WirelessCookingPotItem;

/**
 * Shows the placed pot's battery and link state in Jade's HUD, reusing the very lines the item tooltip builds so the
 * HUD and the inventory tooltip can never drift apart.
 *
 * <p>Jade discovers this class by scanning for {@link WailaPlugin}; nothing in the mod references it. Jade is therefore
 * a soft dependency (compileOnly), and none of this loads when Jade is absent.
 *
 * <p>The values travel through {@link IServerDataProvider} because the pot's energy and link are server-side state —
 * the block entity does not sync them to the client on its own, so reading the client copy here would show nothing.
 */
@WailaPlugin
public class JadeIntegration implements IWailaPlugin {

    private static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(RefinedDelight.ID, "wireless_cooking_pot");

    private static final String TAG_LINK_STATE = "LinkState";
    private static final String TAG_ENERGY = "Energy";
    private static final String TAG_MAX_ENERGY = "MaxEnergy";

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(PotProvider.INSTANCE, WirelessCookingPotBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(PotProvider.INSTANCE, WirelessCookingPotBlock.class);
    }

    private enum PotProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
        INSTANCE;

        @Override
        public void appendServerData(CompoundTag tag, BlockAccessor accessor) {
            if (accessor.getBlockEntity() instanceof WirelessCookingPotBlockEntity pot) {
                tag.putInt(TAG_LINK_STATE, pot.getLinkState());
                tag.putLong(TAG_ENERGY, pot.getEnergy());
                tag.putLong(TAG_MAX_ENERGY, pot.getMaxEnergy());
            }
        }

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            CompoundTag tag = accessor.getServerData();
            // Absent until the server's first reply, so the HUD stays empty rather than briefly showing 0/0.
            if (!tag.contains(TAG_MAX_ENERGY)) {
                return;
            }
            tooltip.add(WirelessCookingPotItem.energyLine(tag.getLong(TAG_ENERGY), tag.getLong(TAG_MAX_ENERGY)));
            tooltip.add(WirelessCookingPotItem.linkLine(tag.getInt(TAG_LINK_STATE)));
        }

        @Override
        public ResourceLocation getUid() {
            return UID;
        }
    }
}
