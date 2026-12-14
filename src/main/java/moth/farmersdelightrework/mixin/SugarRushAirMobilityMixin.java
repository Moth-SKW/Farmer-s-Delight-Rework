package moth.farmersdelightrework.mixin;

import moth.farmersdelightrework.farmersdelight.FarmersDelightFoodEffects;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class SugarRushAirMobilityMixin {
    @Inject(method = "getOffGroundSpeed", at = @At("RETURN"), cancellable = true)
    private void farmersdelightrework$adjustSugarRushAirMobility(CallbackInfoReturnable<Float> cir) {
        if ((Object) this instanceof PlayerEntity player) {
            cir.setReturnValue(FarmersDelightFoodEffects.sugarRushAirMobility(player, cir.getReturnValue()));
        }
    }
}
