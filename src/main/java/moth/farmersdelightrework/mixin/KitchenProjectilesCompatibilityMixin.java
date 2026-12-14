package moth.farmersdelightrework.mixin;

import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "archives.tater.kitchenprojectiles.KitchenProjectiles", remap = false)
abstract class KitchenProjectilesCompatibilityMixin {
    private static final TagKey<Item> FARMERSDELIGHTREWORK_KNIFE_ENCHANTABLE = TagKey.of(
            RegistryKeys.ITEM, Identifier.of("farmersdelight", "enchantable/knife"));

    @Redirect(
            method = "lambda$onInitialize$1",
            at = @At(
                    value = "FIELD",
                    target = "Lvectorwing/farmersdelight/common/tag/ModTags;KNIFE_ENCHANTABLE:Lnet/minecraft/registry/tag/TagKey;",
                    opcode = Opcodes.GETSTATIC
            )
    )
    private static TagKey<Item> farmersdelightrework$currentKnifeEnchantableTag() {
        return FARMERSDELIGHTREWORK_KNIFE_ENCHANTABLE;
    }
}
