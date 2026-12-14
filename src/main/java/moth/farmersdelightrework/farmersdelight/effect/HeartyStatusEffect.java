package moth.farmersdelightrework.farmersdelight.effect;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.server.world.ServerWorld;

public final class HeartyStatusEffect extends StatusEffect {
    private static final float MIN_HEALING_HEALTH = 13.0F;

    public HeartyStatusEffect() {
        super(StatusEffectCategory.BENEFICIAL, 0xA83A32);
    }

    @Override
    public boolean applyUpdateEffect(ServerWorld world, LivingEntity entity, int amplifier) {
        if (entity.getHealth() > MIN_HEALING_HEALTH && entity.getHealth() < entity.getMaxHealth()) {
            entity.heal(1.0F);
        }
        return true;
    }

    @Override
    public boolean canApplyUpdateEffect(int duration, int amplifier) {
        int interval = 50 >> amplifier;
        return interval <= 0 || duration % interval == 0;
    }
}
