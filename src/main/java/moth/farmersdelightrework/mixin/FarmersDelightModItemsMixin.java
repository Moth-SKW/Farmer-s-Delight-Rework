package moth.farmersdelightrework.mixin;

import moth.farmersdelightrework.FarmersDelightRework;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import vectorwing.farmersdelight.common.registry.ModItems;

@Mixin(ModItems.class)
abstract class FarmersDelightModItemsMixin {
    @ModifyArg(
            method = "knifeItem",
            at = @At(value = "INVOKE", target = "Lvectorwing/farmersdelight/common/item/KnifeItem;createAttributes(Lnet/minecraft/item/ToolMaterial;FF)Lnet/minecraft/component/type/AttributeModifiersComponent;"),
            index = 1
    )
    private static float farmersdelightrework$increaseKnifeAttackDamage(float attackDamage) {
        return 1.5F;
    }

    @ModifyArg(
            method = "knifeItem",
            at = @At(value = "INVOKE", target = "Lvectorwing/farmersdelight/common/item/KnifeItem;createAttributes(Lnet/minecraft/item/ToolMaterial;FF)Lnet/minecraft/component/type/AttributeModifiersComponent;"),
            index = 2
    )
    private static float farmersdelightrework$lowerKnifeAttackSpeed(float attackSpeed) {
        return -2.2F;
    }

    @ModifyArg(
            method = "knifeItem",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/item/Item$Settings;attributeModifiers(Lnet/minecraft/component/type/AttributeModifiersComponent;)Lnet/minecraft/item/Item$Settings;")
    )
    private static AttributeModifiersComponent farmersdelightrework$addKnifeEntityInteractionRange(
            AttributeModifiersComponent modifiers) {
        return modifiers.with(EntityAttributes.ENTITY_INTERACTION_RANGE,
                new EntityAttributeModifier(FarmersDelightRework.id("knife_entity_interaction_range"), -0.45D,
                        EntityAttributeModifier.Operation.ADD_VALUE),
                AttributeModifierSlot.MAINHAND);
    }
}
