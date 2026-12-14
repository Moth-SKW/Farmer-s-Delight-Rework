package moth.farmersdelightrework.mixin;

import moth.farmersdelightrework.farmersdelight.FarmersDelightFoodEffects;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public class PlayerCanEatMixin {
    @Inject(method = "canConsume", at = @At("RETURN"), cancellable = true)
    private void farmersdelightrework$canEatWithNourishment(boolean canAlwaysEat,
                                                            CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue() && FarmersDelightFoodEffects.hasNourishment((PlayerEntity) (Object) this)) {
            cir.setReturnValue(true);
        }
    }
}
