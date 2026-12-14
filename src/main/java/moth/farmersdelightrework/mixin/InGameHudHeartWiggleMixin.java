package moth.farmersdelightrework.mixin;

import moth.farmersdelightrework.farmersdelight.client.VigorHeartWiggleTracker;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.CheckedRandom;
import net.minecraft.util.math.random.Random;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudHeartWiggleMixin {
    @Inject(method = "renderHealthBar", at = @At("HEAD"))
    private void farmersdelightrework$trackHeartWiggle(DrawContext context, PlayerEntity player, int x, int y,
                                                        int rowSpacing, int regenerationHeartIndex, float maxHealth,
                                                        int health, int lastHealth, int absorption, boolean blinking,
                                                        CallbackInfo ci) {
        int normalHeartSlots = MathHelper.ceil(maxHealth / 2.0F);
        int totalHeartSlots = normalHeartSlots + MathHelper.ceil(absorption / 2.0F);
        boolean shouldWiggle = health + absorption <= 4;
        Random random = ((InGameHudRandomAccessor) (Object) this).farmersdelightrework$getRandom();
        if (random instanceof CheckedRandom checkedRandom) {
            long seed = ((CheckedRandomAccessor) (Object) checkedRandom).farmersdelightrework$getSeed().get();
            CheckedRandom randomCopy = new CheckedRandom(0L);
            ((CheckedRandomAccessor) (Object) randomCopy).farmersdelightrework$getSeed().set(seed);
            VigorHeartWiggleTracker.update(normalHeartSlots, totalHeartSlots, shouldWiggle, randomCopy);
        } else {
            VigorHeartWiggleTracker.update(normalHeartSlots, totalHeartSlots, false, Random.create(0L));
        }
    }
}
