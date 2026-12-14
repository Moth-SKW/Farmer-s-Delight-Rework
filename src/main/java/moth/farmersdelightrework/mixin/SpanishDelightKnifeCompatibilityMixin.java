package moth.farmersdelightrework.mixin;

import net.minecraft.item.Item;
import net.minecraft.registry.tag.TagKey;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import vectorwing.farmersdelight.common.tag.CommonTags;

@Pseudo
@Mixin(targets = "io.github.macuguita.SpanishDelightRefabricated", remap = false)
abstract class SpanishDelightKnifeCompatibilityMixin {
    @Redirect(
            method = "lambda$onInitialize$0",
            at = @At(
                    value = "FIELD",
                    target = "Lvectorwing/farmersdelight/common/tag/CommonTags;TOOLS_KNIFE:Lnet/minecraft/registry/tag/TagKey;",
                    opcode = Opcodes.GETSTATIC
            )
    )
    private static TagKey<Item> farmersdelightrework$currentKnifeTag() {
        return CommonTags.Items.TOOLS_KNIFE;
    }
}
