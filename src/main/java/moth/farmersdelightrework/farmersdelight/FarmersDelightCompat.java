package moth.farmersdelightrework.farmersdelight;

import moth.farmersdelightrework.FarmersDelightRework;
import moth.farmersdelightrework.farmersdelight.effect.HeartyStatusEffect;
import moth.farmersdelightrework.farmersdelight.effect.SugarRushStatusEffect;
import moth.farmersdelightrework.farmersdelight.effect.VigorStatusEffect;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

public final class FarmersDelightCompat {
    public static final RegistryEntry<StatusEffect> HEARTY = registerEffect("hearty", new HeartyStatusEffect());
    public static final RegistryEntry<StatusEffect> VIGOR = registerEffect("vigor", new VigorStatusEffect());
    public static final RegistryEntry<StatusEffect> SUGAR_RUSH = registerEffect("sugar_rush", new SugarRushStatusEffect());

    private FarmersDelightCompat() {}

    public static void init() {
        FarmersDelightNetworking.init();
        FarmersDelightFoodEffects.init();
        FarmersDelightCompatCommands.init();
    }

    public static RegistryEntry<StatusEffect> farmersEffect(String path) {
        return Registries.STATUS_EFFECT.getEntry(Identifier.of("farmersdelight", path)).orElse(null);
    }

    private static RegistryEntry<StatusEffect> registerEffect(String path, StatusEffect effect) {
        StatusEffect registered = FarmersDelightRework.MOD.statusEffect(path, effect);
        return Registries.STATUS_EFFECT.getEntry(registered);
    }
}
