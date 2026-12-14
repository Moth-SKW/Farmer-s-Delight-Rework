package moth.farmersdelightrework.mixin;

import moth.farmersdelightrework.farmersdelight.FarmersDelightFoodEffects;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vectorwing.farmersdelight.common.Configuration;
import vectorwing.farmersdelight.common.utility.TextUtils;

import java.util.function.Consumer;
import java.util.function.Supplier;

@Mixin(Item.class)
public class FoodEffectTooltipMixin {
    @Inject(method = "appendTooltip", at = @At("TAIL"))
    private void farmersdelightrework$appendFoodEffectTooltip(ItemStack stack, Item.TooltipContext context,
                                                              TooltipDisplayComponent displayComponent,
                                                              Consumer<Text> tooltip, TooltipType type,
                                                              CallbackInfo ci) {
        if (!isFoodEffectTooltipEnabled()) {
            return;
        }
        if (FarmersDelightFoodEffects.hasCategoryEffectTooltip(stack)) {
            FarmersDelightFoodEffects.addFoodEffectTooltips(stack, tooltip, context.getUpdateTickRate());
            return;
        }
        if (FarmersDelightFoodEffects.shouldShowFoodEffectTooltip(stack)
                || FarmersDelightFoodEffects.hasMealEffectTooltip(stack)) {
            TextUtils.addFoodEffectTooltip(stack, tooltip, 1.0F, context.getUpdateTickRate());
        }
    }

    private static boolean isFoodEffectTooltipEnabled() {
        for (String fieldName : new String[] {"ENABLE_FOOD_EFFECT_TOOLTIP", "FOOD_EFFECT_TOOLTIP"}) {
            Boolean enabled = readBooleanSupplier(fieldName);
            if (enabled != null) {
                return enabled;
            }
        }
        return true;
    }

    private static Boolean readBooleanSupplier(String fieldName) {
        try {
            Object value = Configuration.class.getField(fieldName).get(null);
            if (value instanceof Supplier<?> supplier && supplier.get() instanceof Boolean enabled) {
                return enabled;
            }
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
        return null;
    }
}
