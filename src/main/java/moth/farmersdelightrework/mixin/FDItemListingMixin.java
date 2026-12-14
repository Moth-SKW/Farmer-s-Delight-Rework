package moth.farmersdelightrework.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.random.Random;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOffers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Supplier;

@Mixin(targets = "vectorwing.farmersdelight.common.event.VillagerEvents$FDItemListing", remap = false)
public class FDItemListingMixin {
    @Shadow private TradeOffers.Factory listing;
    @Shadow private Supplier<Boolean> predicate;

    @Inject(method = "create", at = @At("HEAD"), cancellable = true, remap = false)
    private void farmersdelightrework$allowMissingPredicate(ServerWorld world, Entity entity, Random random,
                                                            CallbackInfoReturnable<TradeOffer> cir) {
        if (predicate == null && listing != null) {
            cir.setReturnValue(listing.create(world, entity, random));
        }
    }
}
