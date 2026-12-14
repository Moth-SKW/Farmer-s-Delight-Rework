package moth.farmersdelightrework.mixin;

import moth.farmersdelightrework.farmersdelight.FarmersDelightFoodEffects;
import net.minecraft.component.type.ConsumableComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ConsumableComponent.class)
public class ConsumableMixin {
    private static final ThreadLocal<ItemStack> CONSUMED_STACK = new ThreadLocal<>();

    @Inject(method = "finishConsumption", at = @At("HEAD"))
    private void farmersdelightrework$captureConsumedStack(World world, LivingEntity entity, ItemStack stack,
                                                            CallbackInfoReturnable<ItemStack> cir) {
        CONSUMED_STACK.set(stack.copy());
    }

    @Inject(method = "finishConsumption", at = @At("RETURN"))
    private void farmersdelightrework$applyFoodCategory(World world, LivingEntity entity, ItemStack stack,
                                                         CallbackInfoReturnable<ItemStack> cir) {
        try {
            if (!world.isClient()) {
                FarmersDelightFoodEffects.applyCategoryEffect(entity, CONSUMED_STACK.get());
            }
        } finally {
            CONSUMED_STACK.remove();
        }
    }
}
