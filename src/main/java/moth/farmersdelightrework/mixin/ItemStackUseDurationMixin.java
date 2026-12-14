package moth.farmersdelightrework.mixin;

import moth.farmersdelightrework.farmersdelight.FarmersDelightFoodEffects;
import net.minecraft.component.type.ConsumableComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public class ItemStackUseDurationMixin {
    @Inject(method = "getMaxUseTime", at = @At("RETURN"), cancellable = true)
    private void farmersdelightrework$doubleFullHungerNourishmentEatTime(LivingEntity entity,
                                                                          CallbackInfoReturnable<Integer> cir) {
        if (cir.getReturnValue() > 0 && FarmersDelightFoodEffects.hasExtendedNourishmentConsumeTime(
                entity, (ItemStack) (Object) this)) {
            cir.setReturnValue(cir.getReturnValue() * 2);
        }
    }

    @Redirect(
            method = "usageTick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/component/type/ConsumableComponent;shouldSpawnParticlesAndPlaySounds(I)Z"
            )
    )
    private boolean farmersdelightrework$extendNourishmentEatingFeedback(ConsumableComponent consumable,
                                                                           int useTimeLeft, World world,
                                                                           LivingEntity entity,
                                                                           int originalUseTimeLeft) {
        ItemStack stack = (ItemStack) (Object) this;
        if (!FarmersDelightFoodEffects.hasExtendedNourishmentConsumeTime(entity, stack)) {
            return consumable.shouldSpawnParticlesAndPlaySounds(useTimeLeft);
        }

        int totalUseTicks = stack.getMaxUseTime(entity);
        int feedbackStartTicks = (int) (totalUseTicks * 0.21875F);
        int elapsedUseTicks = totalUseTicks - useTimeLeft;
        return elapsedUseTicks > feedbackStartTicks && useTimeLeft % 4 == 0;
    }
}
