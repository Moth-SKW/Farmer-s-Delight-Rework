package moth.farmersdelightrework.mixin;

import net.minecraft.entity.effect.StatusEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import vectorwing.farmersdelight.common.registry.ModEffects;

@Pseudo
@Mixin(targets = "io.github.macuguita.item.ModConsumableComponents", remap = false)
abstract class SpanishDelightComfortCompatibilityMixin {
    @Redirect(
            method = "<clinit>",
            at = @At(
                    value = "INVOKE",
                    target = "Lvectorwing/farmersdelight/common/FoodValues;comfort(I)Lnet/minecraft/entity/effect/StatusEffectInstance;"
            )
    )
    private static StatusEffectInstance farmersdelightrework$createComfort(int duration) {
        return new StatusEffectInstance(ModEffects.COMFORT, duration);
    }
}
