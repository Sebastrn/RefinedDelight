package sebastrn.refineddelight.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Server config for the Wireless Cooking Pot. POC defaults, expected to be tuned once battery / heat balance settles. */
public class ServerConfig {
    private final ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
    private final ModConfigSpec spec;

    private final WirelessCookingPot wirelessCookingPot;

    public ServerConfig() {
        wirelessCookingPot = new WirelessCookingPot();
        spec = builder.build();
    }

    public ModConfigSpec getSpec() {
        return spec;
    }

    public WirelessCookingPot getWirelessCookingPot() {
        return wirelessCookingPot;
    }

    public class WirelessCookingPot {
        private final ModConfigSpec.LongValue batteryCapacity;
        private final ModConfigSpec.LongValue drainPerIngredient;
        private final ModConfigSpec.LongValue idleDrainPerTick;
        private final ModConfigSpec.BooleanValue showAllRecipes;
        private final ModConfigSpec.BooleanValue returnRemaindersToNetwork;

        public WirelessCookingPot() {
            builder.push("wirelessCookingPot");

            // The three energy defaults are deliberately the SAME NUMBERS as Applied Delight's, so the two pots behave
            // identically out of the box: one full battery buys 10 000 network pulls, and an idle link lasts ~2.8 h.
            // (AE and FE are different units — AE2 converts at ~2 FE per AE — so this is numeric parity, not a
            // thermodynamic conversion. It is the predictable choice; scale RD's values if a pack wants FE to bite.)
            batteryCapacity = builder
                    .comment("Battery capacity of the Wireless Cooking Pot, in Forge Energy (FE). Charge it from any FE",
                            "source. The battery pays for network access, not for the heat that cooks the food.")
                    .defineInRange("batteryCapacity", 200_000L, 0L, Long.MAX_VALUE);

            drainPerIngredient = builder
                    .comment("FE drained from the pot's battery for each ingredient pulled from the RS network.",
                            "Set to 0 to make pulling free (heat is then the only cost of cooking).")
                    .defineInRange("drainPerIngredient", 20L, 0L, Long.MAX_VALUE);

            idleDrainPerTick = builder
                    .comment("FE drained from the pot's battery every tick while it holds a live link to the network,",
                            "even when idle — keeping the connection open is not free. When the battery can't pay, the",
                            "pot drops offline until it is recharged. Set to 0 to make an open link free.")
                    .defineInRange("idleDrainPerTick", 1L, 0L, Long.MAX_VALUE);

            showAllRecipes = builder
                    .comment("If true, the recipe list shows every Farmer's Delight cooking recipe. If false, only",
                            "recipes the player has unlocked are shown.")
                    .define("showAllRecipes", true);

            returnRemaindersToNetwork = builder
                    .comment("What to do with the empty container a cooked ingredient leaves behind (a milk bucket's",
                            "empty bucket, for example). If true they go back into the network; if false they drop on",
                            "the floor, which is what the vanilla Farmer's Delight pot does.")
                    .define("returnRemaindersToNetwork", true);

            builder.pop();
        }

        public long getBatteryCapacity() {
            return batteryCapacity.get();
        }

        public long getDrainPerIngredient() {
            return drainPerIngredient.get();
        }

        public long getIdleDrainPerTick() {
            return idleDrainPerTick.get();
        }

        public boolean getShowAllRecipes() {
            return showAllRecipes.get();
        }

        public boolean returnRemaindersToNetwork() {
            return returnRemaindersToNetwork.get();
        }
    }
}
