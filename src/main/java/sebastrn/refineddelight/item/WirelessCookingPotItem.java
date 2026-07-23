package sebastrn.refineddelight.item;

import com.mojang.datafixers.util.Pair;
import com.refinedmods.refinedstorage.common.api.support.network.item.NetworkItemTargetBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;
import sebastrn.refineddelight.RefinedDelight;

import java.util.List;
import java.util.Locale;

/**
 * The Wireless Cooking Pot as an item: binds to a Refined Storage network by sneak + right-clicking any of that
 * network's blocks, carries that binding + its battery charge across placement, and charges from any Forge-Energy
 * source. All persistent item data lives under the vanilla {@code CUSTOM_DATA} component.
 */
public class WirelessCookingPotItem extends BlockItem {

    /**
     * Key (within CUSTOM_DATA) for the GlobalPos of the bound network node — any Refined Storage network block. It
     * identifies which <em>network</em> the pot uses; reach is judged separately, by that network's Wireless
     * Transmitters (see {@code WirelessCookingPotBlockEntity#isReachable}).
     */
    public static final String TAG_NETWORK_POS = "networkPos";
    /** Key (within CUSTOM_DATA) for the stored battery energy, in FE. */
    public static final String TAG_ENERGY = "Energy";
    /**
     * Keys (within CUSTOM_DATA) for a meal still sitting in the pot when it was broken, and the container that meal
     * needs to be served into. Farmer's Delight does the same with its own {@code meal}/{@code container} components:
     * the meal never drops as a loose item, it travels inside the pot. The container has to travel too, or a replaced
     * pot would hold a meal it no longer knows how to serve.
     */
    public static final String TAG_MEAL = "Meal";
    public static final String TAG_MEAL_CONTAINER = "MealContainer";

    private static final int BAR_COLOR = Mth.color(0.3F, 0.8F, 0.4F);

    public WirelessCookingPotItem(Block block, Properties properties) {
        super(block, properties);
    }

    private static long capacity() {
        return RefinedDelight.SERVER_CONFIG.getWirelessCookingPot().getBatteryCapacity();
    }

    private static CompoundTag readTag(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    private static void writeTag(ItemStack stack, CompoundTag tag) {
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    public static long getStoredEnergy(ItemStack stack) {
        return readTag(stack).getLong(TAG_ENERGY);
    }

    public static void setStoredEnergy(ItemStack stack, long energy) {
        CompoundTag tag = readTag(stack);
        tag.putLong(TAG_ENERGY, Mth.clamp(energy, 0L, capacity()));
        writeTag(stack, tag);
    }

    // --- Stored meal (carried through break/replace, like Farmer's Delight) ---------------------------------------

    public static ItemStack getStoredMeal(ItemStack stack, HolderLookup.Provider registries) {
        return readStack(stack, registries, TAG_MEAL);
    }

    public static ItemStack getStoredMealContainer(ItemStack stack, HolderLookup.Provider registries) {
        return readStack(stack, registries, TAG_MEAL_CONTAINER);
    }

    public static void setStoredMeal(ItemStack stack, HolderLookup.Provider registries, ItemStack meal, ItemStack container) {
        CompoundTag tag = readTag(stack);
        writeStack(tag, registries, TAG_MEAL, meal);
        writeStack(tag, registries, TAG_MEAL_CONTAINER, container);
        writeTag(stack, tag);
    }

    private static ItemStack readStack(ItemStack stack, HolderLookup.Provider registries, String key) {
        CompoundTag tag = readTag(stack);
        return tag.contains(key) ? ItemStack.parseOptional(registries, tag.getCompound(key)) : ItemStack.EMPTY;
    }

    private static void writeStack(CompoundTag tag, HolderLookup.Provider registries, String key, ItemStack value) {
        if (value.isEmpty()) {
            tag.remove(key);
        } else {
            tag.put(key, value.saveOptional(registries));
        }
    }

    @Nullable
    public static GlobalPos getBoundTransmitter(ItemStack stack) {
        Tag posTag = readTag(stack).get(TAG_NETWORK_POS);
        if (posTag == null) {
            return null;
        }
        return GlobalPos.CODEC.decode(NbtOps.INSTANCE, posTag).result().map(Pair::getFirst).orElse(null);
    }

    public static void setBoundTransmitter(ItemStack stack, @Nullable GlobalPos pos) {
        CompoundTag tag = readTag(stack);
        if (pos == null) {
            tag.remove(TAG_NETWORK_POS);
        } else {
            GlobalPos.CODEC.encodeStart(NbtOps.INSTANCE, pos).result().ifPresent(t -> tag.put(TAG_NETWORK_POS, t));
        }
        writeTag(stack, tag);
    }

    /**
     * Sneak + right-clicking any Refined Storage network block binds the pot to that network; other blocks place it.
     *
     * <p>Every RS network node's block entity implements {@link NetworkItemTargetBlockEntity} (they all share
     * {@code AbstractBaseNetworkNodeContainerBlockEntity}), so the controller, a cable or any device works — the stored
     * position only identifies the <em>network</em>. <strong>Sneaking is required</strong> by vanilla's interaction
     * order: on a plain right-click the RS block's own screen opens and the item's {@code useOn} never runs.
     */
    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        if (level.getBlockEntity(ctx.getClickedPos()) instanceof NetworkItemTargetBlockEntity) {
            if (!level.isClientSide) {
                setBoundTransmitter(ctx.getItemInHand(), GlobalPos.of(level.dimension(), ctx.getClickedPos()));
                if (ctx.getPlayer() != null) {
                    ctx.getPlayer().displayClientMessage(Component.translatable("tooltip.refineddelight.bound"), true);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useOn(ctx);
    }

    // --- Tooltip ------------------------------------------------------------------------------------------------

    /**
     * Mirrors what Applied Delight shows (which in turn mirrors AE2's Wireless Terminal): an energy line, then the link
     * state in green/red. The lines are built here as public statics so the Jade HUD renders exactly the same text.
     *
     * <p>Refined Storage has its own convention for this — {@code EnergyItemHelper.addTooltip}, a STABLE common-api
     * interface — but it reads energy out of RS's own energy component, whereas this pot keeps a long under
     * {@code CUSTOM_DATA}. Adopting RS's helper therefore means migrating the storage format first; until then this
     * keeps parity with Applied Delight.
     */
    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        lines.add(energyLine(getStoredEnergy(stack), capacity()));
        // The item can only know whether a transmitter is bound, not whether a placed pot could reach the network — so
        // it shows Linked (bound) or Unlinked, never the Offline middle state.
        lines.add(linkLine(getBoundTransmitter(stack) != null ? 2 : 0));
    }

    /** "Stored Energy: 0.67M/1.6M FE (41.89%)" — the shape AE2 uses, so both mods read alike. */
    public static Component energyLine(long stored, long capacity) {
        double percent = capacity <= 0L ? 0.0 : stored * 100.0 / capacity;
        return Component.translatable("tooltip.refineddelight.stored_energy",
                        abbreviate(stored), abbreviate(capacity), String.format(Locale.ROOT, "%.2f", percent))
                .withStyle(ChatFormatting.GRAY);
    }

    /**
     * The link-state line, shared by the item tooltip, Jade and The One Probe so wording and colour never drift.
     * {@code 0} = Unlinked (no transmitter bound), {@code 1} = Offline (bound but not currently connected),
     * {@code 2} = Linked (connected).
     */
    public static Component linkLine(int state) {
        return switch (state) {
            case 2 -> Component.translatable("tooltip.refineddelight.linked").withStyle(ChatFormatting.GREEN);
            case 1 -> Component.literal("Offline").withStyle(ChatFormatting.YELLOW);
            default -> Component.translatable("tooltip.refineddelight.unlinked").withStyle(ChatFormatting.RED);
        };
    }

    /** Compact magnitude formatting (1234 -> "1.23k"), matching how AE2 renders its own energy figures. */
    private static String abbreviate(long value) {
        if (value < 1_000L) {
            return Long.toString(value);
        }
        double scaled;
        String suffix;
        if (value < 1_000_000L) {
            scaled = value / 1_000.0;
            suffix = "k";
        } else if (value < 1_000_000_000L) {
            scaled = value / 1_000_000.0;
            suffix = "M";
        } else {
            scaled = value / 1_000_000_000.0;
            suffix = "G";
        }
        // Trim trailing zeros so 1.60M reads as 1.6M, as AE2's does.
        String text = String.format(Locale.ROOT, "%.2f", scaled);
        if (text.contains(".")) {
            text = text.replaceAll("0+$", "").replaceAll("\\.$", "");
        }
        return text + suffix;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        long cur = getStoredEnergy(stack);
        return cur > 0 && cur < capacity();
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        long cap = capacity();
        return cap <= 0 ? 0 : Math.round(13.0F * (float) ((double) getStoredEnergy(stack) / cap));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }

    /** Forge-Energy view of the pot's battery (receive-only), registered in {@link RefinedDelight}. */
    public static final class PotEnergyStorage implements IEnergyStorage {
        private final ItemStack stack;

        public PotEnergyStorage(ItemStack stack) {
            this.stack = stack;
        }

        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            long current = getStoredEnergy(stack);
            long room = Math.max(0L, capacity() - current);
            int accepted = (int) Math.min(maxReceive, room);
            if (!simulate) {
                setStoredEnergy(stack, current + accepted);
            }
            return accepted;
        }

        @Override
        public int extractEnergy(int maxExtract, boolean simulate) {
            return 0;
        }

        @Override
        public int getEnergyStored() {
            return (int) Math.min(Integer.MAX_VALUE, getStoredEnergy(stack));
        }

        @Override
        public int getMaxEnergyStored() {
            return (int) Math.min(Integer.MAX_VALUE, capacity());
        }

        @Override
        public boolean canExtract() {
            return false;
        }

        @Override
        public boolean canReceive() {
            return true;
        }
    }
}
