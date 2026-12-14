package moth.farmersdelightrework;

import moth.butterflyapi.ButterflyApi;
import moth.butterflyapi.mod.ModContext;
import moth.farmersdelightrework.farmersdelight.FarmersDelightCompat;
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;

public final class FarmersDelightRework implements ModInitializer {
    public static final String MOD_ID = "farmers_delight_rework";
    public static final ModContext MOD = ButterflyApi.mod(MOD_ID, "Farmer's Delight Rework");

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        FarmersDelightCompat.init();
    }
}
