package moth.farmersdelightrework.mixin;

import moth.farmersdelightrework.farmersdelight.FarmersDelightFoodEffects;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
public class LivingEntityDamageMixin {
    @ModifyVariable(method = "damage", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float farmersdelightrework$applyVigorDamageBlock(float amount, ServerWorld world, DamageSource source) {
        return FarmersDelightFoodEffects.adjustVigorDamage((LivingEntity) (Object) this, source, amount);
    }
}
