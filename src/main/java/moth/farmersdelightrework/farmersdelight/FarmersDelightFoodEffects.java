package moth.farmersdelightrework.farmersdelight;

import moth.farmersdelightrework.FarmersDelightRework;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ConsumableComponent;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffectUtil;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.consume.UseAction;
import net.minecraft.item.consume.ApplyEffectsConsumeEffect;
import net.minecraft.item.consume.ConsumeEffect;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public final class FarmersDelightFoodEffects {
    private static final TagKey<Item> CARBS = foodTag("carbs");
    private static final TagKey<Item> SOUPS = foodTag("soups");
    private static final TagKey<Item> PROTEIN = foodTag("protein");
    private static final TagKey<Item> VEGGIES = foodTag("veggies");
    private static final TagKey<Item> DESSERT = foodTag("dessert");
    private static final TagKey<Item> SNACK = foodTag("snack");
    private static final TagKey<Item> CROPS = conventionTag("crops");
    private static final TagKey<Item> VEGETABLES = conventionTag("foods/vegetable");
    private static final TagKey<Item> LEAFY_GREENS = conventionTag("foods/leafy_green");
    private static final TagKey<Item> FRUITS = conventionTag("foods/fruit");
    private static final TagKey<Item> MUSHROOMS = conventionTag("foods/mushroom");
    private static final TagKey<Item> RAW_MEAT = conventionTag("foods/raw_meat");
    private static final TagKey<Item> COOKED_MEAT = conventionTag("foods/cooked_meat");
    private static final TagKey<Item> RAW_FISH = conventionTag("foods/raw_fish");
    private static final TagKey<Item> COOKED_FISH = conventionTag("foods/cooked_fish");
    private static final Set<String> COMPAT_ADDON_NAMESPACES = Set.of(
            "accdelight", "amcdelight", "brewinandchewin", "eastersdelight", "enderscapes-delight",
            "flora", "frightsdelight", "moredelight", "mynethersdelight", "oceansdelight-port",
            "oceansdelight", "rider-delight", "rusticdelight", "spanishdelight", "ubesdelight",
            "farmers_delight_christmas_editon", "heartydelight", "kaleidoscopedelight", "kaleidoscope_delight",
            "kaleidoscope_cookery", "choppersdelight", "kitchenprojectiles", "tweaksdelight"
    );
    private static final Set<String> COMPAT_ADDON_NAMES = Set.of(
            "alex's caves continued delight", "alex's mobs continued delight", "brewin' and chewin' fly",
            "easter's delight", "enderscape's delight", "flora's delight", "fright's delight", "more delight",
            "my nether's delight refabricated", "ocean's delight (polymer port)", "ocean's delight: expanded",
            "rider delight", "rustic delight", "spanish delight refabricated", "ube's delight",
            "christmas delight", "hearty delight", "kaleidoscope delight"
    );
    private static final Map<String, Boolean> COMPAT_ADDON_NAMESPACE_CACHE = new ConcurrentHashMap<>();
    private static final float SNACK_CONSUME_SECONDS = 0.8F;
    private static final Identifier SUGAR_SPEED_ID = FarmersDelightRework.id("sugar_rush_speed");
    private static final Identifier SUGAR_STEP_ID = FarmersDelightRework.id("sugar_rush_step_height");
    private static final int DURATION_STEP_SECONDS = 15;
    private static final double SUGAR_MAX_CHARGE = 10.0D;
    private static final double SUGAR_GAIN_PER_TICK = 1.0D / 20.0D;
    private static final double SUGAR_LOSS_PER_TICK = 1.0D / 40.0D;
    private static final double SUGAR_MAX_AIR_MOBILITY_BONUS = 0.20D;
    private static final double TOP_TIER_NUTRITION = 16.0D;
    private static final double TOP_TIER_SATURATION = 20.0D;
    private static final DurationRange EFFECT_DURATION = new DurationRange(15, 180);
    private static final Map<UUID, Float> VIGOR_BLOCKING = new HashMap<>();
    private static final Map<UUID, SugarState> SUGAR_STATES = new HashMap<>();
    private static final Set<String> SLICE_ITEMS_WITHOUT_SPEED = Set.of(
            "farmersdelight:cake_slice",
            "farmersdelight:apple_pie_slice",
            "farmersdelight:sweet_berry_cheesecake_slice",
            "farmersdelight:chocolate_pie_slice",
            "farmersdelight:pumpkin_pie_slice"
    );
    private static final Set<String> UNPREPARED_FARMERS_DELIGHT_FOODS = Set.of(
            "farmersdelight:rice", "farmersdelight:rice_panicle", "farmersdelight:cooked_rice",
            "farmersdelight:wheat_dough", "farmersdelight:raw_pasta", "farmersdelight:pie_crust",
            "farmersdelight:cabbage", "farmersdelight:cabbage_leaf", "farmersdelight:tomato",
            "farmersdelight:tomato_sauce", "farmersdelight:onion", "farmersdelight:pumpkin_slice",
            "farmersdelight:chicken_cuts", "farmersdelight:cooked_chicken_cuts",
            "farmersdelight:cod_slice", "farmersdelight:cooked_cod_slice",
            "farmersdelight:salmon_slice", "farmersdelight:cooked_salmon_slice",
            "farmersdelight:mutton_chops", "farmersdelight:cooked_mutton_chops",
            "farmersdelight:minced_beef", "farmersdelight:beef_patty",
            "farmersdelight:cooked_bacon", "farmersdelight:bacon", "farmersdelight:ham",
            "farmersdelight:smoked_ham", "farmersdelight:fried_egg",
            "farmersdelight:roasted_mutton_chops", "farmersdelight:grilled_salmon"
    );

    private FarmersDelightFoodEffects() {}

    public static void init() {
        registerDefaultComponentOverrides();
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                tickVigor(player);
                tickSugarRush(player);
            }
        });
    }

    private static void registerDefaultComponentOverrides() {
        DefaultItemComponentEvents.MODIFY.register(context -> context.modify(
                FarmersDelightFoodEffects::isReworkCandidate,
                (builder, item) -> {
                    if (!builder.contains(DataComponentTypes.FOOD) || !builder.contains(DataComponentTypes.CONSUMABLE)) {
                        return;
                    }
                    FoodComponent food = builder.getOrDefault(DataComponentTypes.FOOD, new FoodComponent(0, 0.0F, false));
                    ConsumableComponent consumable = builder.getOrDefault(
                            DataComponentTypes.CONSUMABLE, ConsumableComponent.builder().build());
                    FoodCategory category = FoodCategory.forDefaultComponents(item, consumable);
                    if (category == null) {
                        return;
                    }
                    if (category == FoodCategory.SNACK) {
                        builder.add(DataComponentTypes.CONSUMABLE, withConsumeSeconds(consumable, SNACK_CONSUME_SECONDS));
                        return;
                    }
                    StatusEffectInstance effect = categoryEffect(category, food, item);
                    if (effect != null) {
                        builder.add(DataComponentTypes.CONSUMABLE, replaceMealEffects(item, consumable, effect));
                    }
                }
        ));
    }

    public static void applyCategoryEffect(LivingEntity entity, ItemStack consumedStack) {
        if (consumedStack.isEmpty()) {
            return;
        }
        FoodComponent food = consumedStack.get(DataComponentTypes.FOOD);
        FoodCategory category = FoodCategory.of(consumedStack);
        if (food == null || category == null || category == FoodCategory.SNACK) {
            return;
        }

        Item item = consumedStack.getItem();
        if (category == FoodCategory.VEGGIES) {
            resetVigor(entity, durationFor(category, food, item), vigorAmplifier(item));
            return;
        }

        if (hasMealEffectTooltip(consumedStack)) {
            return;
        }

        removeMealEffects(entity);
        switch (category) {
            case CARBS -> addEffect(entity, FarmersDelightCompat.farmersEffect("nourishment"), durationFor(category, food, item), 0);
            case SOUPS -> addEffect(entity, FarmersDelightCompat.farmersEffect("comfort"), durationFor(category, food, item), 0);
            case PROTEIN -> addEffect(entity, FarmersDelightCompat.HEARTY, durationFor(category, food, item), 0);
            case DESSERT -> addEffect(entity, FarmersDelightCompat.SUGAR_RUSH, durationFor(category, food, item), 0);
            case VEGGIES, SNACK -> { }
        }
    }

    public static boolean hasNourishment(LivingEntity entity) {
        RegistryEntry<StatusEffect> nourishment = FarmersDelightCompat.farmersEffect("nourishment");
        return nourishment != null && entity.hasStatusEffect(nourishment);
    }

    public static boolean isFoodAtFullHunger(LivingEntity entity, ItemStack stack) {
        return entity instanceof PlayerEntity player
                && !player.getHungerManager().isNotFull()
                && stack.get(DataComponentTypes.FOOD) != null;
    }

    public static boolean hasExtendedNourishmentConsumeTime(LivingEntity entity, ItemStack stack) {
        return hasNourishment(entity) && isFoodAtFullHunger(entity, stack);
    }

    public static boolean hasMealEffectTooltip(ItemStack stack) {
        ConsumableComponent consumable = stack.get(DataComponentTypes.CONSUMABLE);
        if (consumable == null) {
            return false;
        }
        for (ConsumeEffect effect : consumable.onConsumeEffects()) {
            if (effect instanceof ApplyEffectsConsumeEffect applyEffects) {
                for (StatusEffectInstance instance : applyEffects.effects()) {
                    if (isMealEffect(instance.getEffectType())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static boolean hasCategoryEffectTooltip(ItemStack stack) {
        return categoryEffect(stack) != null;
    }

    public static String categoryName(ItemStack stack) {
        FoodCategory category = FoodCategory.of(stack);
        return category == null ? "unclassified" : category.name().toLowerCase(Locale.ROOT);
    }

    public static boolean isCompatibilityAddonFood(ItemStack stack) {
        return stack.get(DataComponentTypes.FOOD) != null && isCompatibilityAddon(stack.getItem());
    }

    public static boolean isExcludedFood(ItemStack stack) {
        if (stack.get(DataComponentTypes.FOOD) == null) {
            return false;
        }
        Item item = stack.getItem();
        return isExcludedFromRework(item, stack.get(DataComponentTypes.CONSUMABLE))
                || (FoodCategory.fromItem(item) == null && !isCompatibilityAddon(item));
    }

    public static int vigorLevel(ItemStack stack) {
        StatusEffectInstance effect = categoryEffect(stack);
        return effect != null && effect.getEffectType().equals(FarmersDelightCompat.VIGOR)
                ? effect.getAmplifier() + 1
                : 0;
    }

    public static void addCategoryEffectTooltip(ItemStack stack, Consumer<Text> tooltip, float tickRate) {
        StatusEffectInstance effect = categoryEffect(stack);
        if (effect != null) {
            addStatusEffectTooltip(effect, tooltip, tickRate);
        }
    }

    public static void addFoodEffectTooltips(ItemStack stack, Consumer<Text> tooltip, float tickRate) {
        ConsumableComponent consumable = stack.get(DataComponentTypes.CONSUMABLE);
        boolean foundEffect = false;
        if (consumable != null) {
            for (ConsumeEffect consumeEffect : consumable.onConsumeEffects()) {
                if (consumeEffect instanceof ApplyEffectsConsumeEffect applyEffects) {
                    for (StatusEffectInstance effect : applyEffects.effects()) {
                        addStatusEffectTooltip(effect, tooltip, tickRate);
                        foundEffect = true;
                    }
                }
            }
        }
        if (!foundEffect) {
            addCategoryEffectTooltip(stack, tooltip, tickRate);
        }
    }

    public static boolean shouldShowFoodEffectTooltip(ItemStack stack) {
        String id = itemId(stack.getItem());
        return SLICE_ITEMS_WITHOUT_SPEED.contains(id) && FoodCategory.of(stack) != null;
    }

    public static float adjustVigorDamage(LivingEntity entity, DamageSource source, float amount) {
        if (amount <= 0.0F || !isVigorBlocked(source)) {
            return amount;
        }
        StatusEffectInstance effect = entity.getStatusEffect(FarmersDelightCompat.VIGOR);
        if (effect == null) {
            return amount;
        }

        UUID id = entity.getUuid();
        float remaining = VIGOR_BLOCKING.getOrDefault(id, maxVigorBlock(effect.getAmplifier()));
        float blocked = Math.min(amount, remaining);
        remaining -= blocked;
        if (remaining <= 0.0F) {
            VIGOR_BLOCKING.remove(id);
            entity.removeStatusEffect(FarmersDelightCompat.VIGOR);
            syncVigor(entity, 0.0F, true);
        } else {
            VIGOR_BLOCKING.put(id, remaining);
            syncVigor(entity, remaining, true);
        }
        return amount - blocked;
    }

    private static void addEffect(LivingEntity entity, RegistryEntry<StatusEffect> effect, int duration, int amplifier) {
        if (effect != null && duration > 0) {
            entity.addStatusEffect(new StatusEffectInstance(effect, duration, amplifier, false, true, true));
        }
    }

    private static void removeMealEffects(LivingEntity entity) {
        RegistryEntry<StatusEffect> nourishment = FarmersDelightCompat.farmersEffect("nourishment");
        RegistryEntry<StatusEffect> comfort = FarmersDelightCompat.farmersEffect("comfort");
        if (nourishment != null) entity.removeStatusEffect(nourishment);
        if (comfort != null) entity.removeStatusEffect(comfort);
        entity.removeStatusEffect(FarmersDelightCompat.HEARTY);
        entity.removeStatusEffect(FarmersDelightCompat.VIGOR);
        entity.removeStatusEffect(FarmersDelightCompat.SUGAR_RUSH);
        VIGOR_BLOCKING.remove(entity.getUuid());
        syncVigor(entity, 0.0F);
        SUGAR_STATES.remove(entity.getUuid());
    }

    private static int durationFor(FoodCategory category, FoodComponent food, Item item) {
        if (category == FoodCategory.DESSERT) {
            Integer seconds = DESSERT_DURATIONS.get(itemId(item));
            if (seconds != null) {
                return seconds * 20;
            }
        }
        return EFFECT_DURATION.secondsFor(food, FoodComplexity.of(item)) * 20;
    }

    private static StatusEffectInstance categoryEffect(FoodCategory category, FoodComponent food, Item item) {
        if (category == null || category == FoodCategory.SNACK || food == null) {
            return null;
        }
        RegistryEntry<StatusEffect> effect = switch (category) {
            case CARBS -> FarmersDelightCompat.farmersEffect("nourishment");
            case SOUPS -> FarmersDelightCompat.farmersEffect("comfort");
            case PROTEIN -> FarmersDelightCompat.HEARTY;
            case VEGGIES -> FarmersDelightCompat.VIGOR;
            case DESSERT -> FarmersDelightCompat.SUGAR_RUSH;
            case SNACK -> null;
        };
        return effect == null ? null : new StatusEffectInstance(
                effect, durationFor(category, food, item), category == FoodCategory.VEGGIES ? vigorAmplifier(item) : 0,
                false, true, true);
    }

    private static StatusEffectInstance categoryEffect(ItemStack stack) {
        FoodComponent food = stack.get(DataComponentTypes.FOOD);
        return food == null ? null : categoryEffect(FoodCategory.of(stack), food, stack.getItem());
    }

    private static void addStatusEffectTooltip(StatusEffectInstance instance, Consumer<Text> tooltip, float tickRate) {
        MutableText text = Text.translatable(instance.getTranslationKey());
        if (instance.getAmplifier() > 0) {
            text = Text.translatable("potion.withAmplifier", text,
                    Text.literal(toRomanNumeral(instance.getAmplifier() + 1)));
        }
        if (instance.getDuration() > 20) {
            text = Text.translatable("potion.withDuration", text,
                    StatusEffectUtil.getDurationText(instance, 1.0F, tickRate));
        }
        tooltip.accept(text.formatted(instance.getEffectType().value().getCategory().getFormatting()));
    }

    private static String toRomanNumeral(int value) {
        int[] values = {1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
        String[] numerals = {"M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};
        StringBuilder result = new StringBuilder();
        for (int index = 0; index < values.length; index++) {
            while (value >= values[index]) {
                result.append(numerals[index]);
                value -= values[index];
            }
        }
        return result.toString();
    }

    private static ConsumableComponent withConsumeSeconds(ConsumableComponent consumable, float seconds) {
        return new ConsumableComponent(seconds, consumable.useAction(), consumable.sound(),
                consumable.hasConsumeParticles(), consumable.onConsumeEffects());
    }

    private static ConsumableComponent replaceMealEffects(Item item, ConsumableComponent consumable,
                                                           StatusEffectInstance categoryEffect) {
        List<ConsumeEffect> effects = new ArrayList<>();
        for (ConsumeEffect effect : consumable.onConsumeEffects()) {
            if (effect instanceof ApplyEffectsConsumeEffect applyEffects) {
                List<StatusEffectInstance> retained = applyEffects.effects().stream()
                        .filter(instance -> !isMealEffect(instance.getEffectType()))
                        .filter(instance -> !isRemovedSliceSpeedEffect(item, instance))
                        .toList();
                if (!retained.isEmpty()) {
                    effects.add(new ApplyEffectsConsumeEffect(retained, applyEffects.probability()));
                }
            } else {
                effects.add(effect);
            }
        }
        effects.add(new ApplyEffectsConsumeEffect(categoryEffect));
        return new ConsumableComponent(consumable.consumeSeconds(), consumable.useAction(), consumable.sound(),
                consumable.hasConsumeParticles(), List.copyOf(effects));
    }

    private static boolean isRemovedSliceSpeedEffect(Item item, StatusEffectInstance instance) {
        return instance.getEffectType().equals(StatusEffects.SPEED) && SLICE_ITEMS_WITHOUT_SPEED.contains(itemId(item));
    }

    private static boolean isMealEffect(RegistryEntry<StatusEffect> effect) {
        RegistryEntry<StatusEffect> nourishment = FarmersDelightCompat.farmersEffect("nourishment");
        RegistryEntry<StatusEffect> comfort = FarmersDelightCompat.farmersEffect("comfort");
        return effect.equals(nourishment) || effect.equals(comfort) || effect.equals(FarmersDelightCompat.HEARTY)
                || effect.equals(FarmersDelightCompat.VIGOR) || effect.equals(FarmersDelightCompat.SUGAR_RUSH);
    }

    private static void tickVigor(ServerPlayerEntity player) {
        StatusEffectInstance effect = player.getStatusEffect(FarmersDelightCompat.VIGOR);
        if (effect == null) {
            if (VIGOR_BLOCKING.remove(player.getUuid()) != null) {
                FarmersDelightNetworking.syncVigor(player, 0.0F);
            }
            return;
        }
        if (!VIGOR_BLOCKING.containsKey(player.getUuid())) {
            float blocking = maxVigorBlock(effect.getAmplifier());
            VIGOR_BLOCKING.put(player.getUuid(), blocking);
            FarmersDelightNetworking.syncVigor(player, blocking);
        }
    }

    private static void tickSugarRush(ServerPlayerEntity player) {
        StatusEffectInstance effect = player.getStatusEffect(FarmersDelightCompat.SUGAR_RUSH);
        if (effect == null) {
            SUGAR_STATES.remove(player.getUuid());
            updateSugarAttributes(player, 0.0D);
            return;
        }
        SugarState state = SUGAR_STATES.computeIfAbsent(player.getUuid(), ignored -> new SugarState(player));
        state.tick(player);
        updateSugarAttributes(player, state.charge);
    }

    private static void updateSugarAttributes(ServerPlayerEntity player, double charge) {
        updateModifier(player.getAttributeInstance(EntityAttributes.MOVEMENT_SPEED), SUGAR_SPEED_ID,
                charge > 0.0D ? charge * 0.1D : 0.0D, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        updateModifier(player.getAttributeInstance(EntityAttributes.STEP_HEIGHT), SUGAR_STEP_ID,
                charge >= 5.0D ? 0.5D : 0.0D, EntityAttributeModifier.Operation.ADD_VALUE);
    }

    public static float sugarRushAirMobility(PlayerEntity player, float originalSpeed) {
        EntityAttributeInstance movementSpeed = player.getAttributeInstance(EntityAttributes.MOVEMENT_SPEED);
        if (movementSpeed == null) {
            return originalSpeed;
        }
        EntityAttributeModifier speedModifier = movementSpeed.getModifier(SUGAR_SPEED_ID);
        if (speedModifier == null) {
            return originalSpeed;
        }
        double groundSpeedBonus = speedModifier.value();
        double charge = groundSpeedBonus / 0.1D;
        double airMobilityBonus = charge / SUGAR_MAX_CHARGE * SUGAR_MAX_AIR_MOBILITY_BONUS;
        return (float) (originalSpeed * (1.0D + airMobilityBonus) / (1.0D + groundSpeedBonus));
    }

    private static void updateModifier(EntityAttributeInstance attribute, Identifier id, double amount,
                                       EntityAttributeModifier.Operation operation) {
        if (attribute == null) return;
        attribute.removeModifier(id);
        if (amount != 0.0D) {
            attribute.addTemporaryModifier(new EntityAttributeModifier(id, amount, operation));
        }
    }

    private static boolean isVigorBlocked(DamageSource source) {
        return source.isOf(DamageTypes.FREEZE) || source.isOf(DamageTypes.IN_FIRE)
                || source.isOf(DamageTypes.CAMPFIRE) || source.isOf(DamageTypes.ON_FIRE)
                || source.isOf(DamageTypes.LAVA) || source.isOf(DamageTypes.HOT_FLOOR)
                || source.isOf(DamageTypes.MAGIC) || source.isOf(DamageTypes.INDIRECT_MAGIC)
                || source.isOf(DamageTypes.DROWN) || source.isOf(DamageTypes.FALL);
    }

    private static float maxVigorBlock(int amplifier) {
        return amplifier + 1.0F;
    }

    private static void resetVigor(LivingEntity entity, int duration, int amplifier) {
        entity.removeStatusEffect(FarmersDelightCompat.VIGOR);
        addEffect(entity, FarmersDelightCompat.VIGOR, duration, amplifier);
        float blocking = maxVigorBlock(amplifier);
        VIGOR_BLOCKING.put(entity.getUuid(), blocking);
        syncVigor(entity, blocking);
    }

    private static int vigorAmplifier(Item item) {
        return clamp(VIGOR_LEVELS.getOrDefault(itemId(item), 4), 4, 12) - 1;
    }

    private static void syncVigor(LivingEntity entity, float health) {
        syncVigor(entity, health, false);
    }

    private static void syncVigor(LivingEntity entity, float health, boolean flash) {
        if (entity instanceof ServerPlayerEntity player) {
            FarmersDelightNetworking.syncVigor(player, health, flash);
        }
    }

    private static TagKey<Item> foodTag(String path) {
        return TagKey.of(RegistryKeys.ITEM, FarmersDelightRework.id("food_categories/" + path));
    }

    private static TagKey<Item> conventionTag(String path) {
        return TagKey.of(RegistryKeys.ITEM, Identifier.of("c", path));
    }

    private static String itemId(Item item) {
        return Registries.ITEM.getId(item).toString();
    }

    private static boolean isReworkCandidate(Item item) {
        return !isStaticallyExcludedFromRework(item, item.getDefaultStack().get(DataComponentTypes.CONSUMABLE))
                && (FoodCategory.fromItem(item) != null || isCompatibilityAddon(item));
    }

    private static boolean isExcludedFromRework(Item item, ConsumableComponent consumable) {
        if (isStaticallyExcludedFromRework(item, consumable)) {
            return true;
        }
        String path = Registries.ITEM.getId(item).getPath();
        return isHarvestedIngredient(item) || isSingleIngredientCookedForm(item, path);
    }

    private static boolean isStaticallyExcludedFromRework(Item item, ConsumableComponent consumable) {
        String id = itemId(item);
        String path = Registries.ITEM.getId(item).getPath();
        if (path.contains("golden")) {
            return true;
        }
        if (consumable != null && consumable.useAction() == UseAction.DRINK) {
            return true;
        }
        if (UNPREPARED_FARMERS_DELIGHT_FOODS.contains(id) || isCutFood(path) || path.startsWith("raw_")) {
            return true;
        }
        return false;
    }

    private static boolean isHarvestedIngredient(Item item) {
        ItemStack stack = item.getDefaultStack();
        return stack.isIn(CROPS) || stack.isIn(VEGETABLES) || stack.isIn(LEAFY_GREENS)
                || stack.isIn(FRUITS) || stack.isIn(MUSHROOMS) || stack.isIn(RAW_MEAT)
                || stack.isIn(COOKED_MEAT) || stack.isIn(RAW_FISH) || stack.isIn(COOKED_FISH);
    }

    private static boolean isSingleIngredientCookedForm(Item item, String path) {
        for (String prefix : List.of("cooked_", "roasted_", "baked_", "grilled_", "smoked_", "dried_")) {
            if (!path.startsWith(prefix)) {
                continue;
            }
            Identifier id = Registries.ITEM.getId(item);
            Item baseItem = Registries.ITEM.get(Identifier.of(id.getNamespace(), path.substring(prefix.length())));
            return baseItem != Items.AIR && isHarvestedIngredient(baseItem);
        }
        return false;
    }

    private static boolean isCutFood(String path) {
        return path.contains("_slice") || path.contains("sliced_") || path.contains("_leaf")
                || path.contains("chopped_") || path.contains("_chopped") || path.contains("minced_")
                || path.contains("_minced") || path.contains("cut_") || path.contains("_cuts")
                || path.contains("_chunks") || path.contains("_strips");
    }

    private static FoodCategory addonFallbackCategory(Item item) {
        if (!isCompatibilityAddon(item)) {
            return null;
        }

        String path = Registries.ITEM.getId(item).getPath();
        if (containsAny(path, "soup", "stew", "chowder", "broth", "gumbo", "bisque", "goulash", "porridge",
                "caldo", "gazpacho", "stroganoff", "boil")) {
            return FoodCategory.SOUPS;
        }
        if (containsAny(path, "cookie", "cake", "pie", "parfait", "pudding", "flan", "trifle", "fudge",
                "candy", "churro", "beignet", "donut", "popsicle", "jelly", "jam", "marmalade", "sweet",
                "sugar", "cocoa", "chocolate", "ice_cream")) {
            return FoodCategory.DESSERT;
        }
        if (containsAny(path, "jerky", "skewer", "chips", "popcorn", "nugget", "slice", "brittle")) {
            return FoodCategory.SNACK;
        }
        if (containsAny(path, "salad", "stuffed_", "ratatouille", "casserole", "kimchi", "pickle", "curry")) {
            return FoodCategory.VEGGIES;
        }
        if (containsAny(path, "skewer", "steak_and", "sausage", "burger", "sandwich", "omelet", "roast_",
                "lasagna",
                "lumpia", "tocino", "sisig", "mechado", "kinilaw", "tiger")) {
            return FoodCategory.PROTEIN;
        }
        if (containsAny(path, "bread", "pasta", "noodle", "roll", "wrap", "tortilla", "pizza", "pancake",
                "pandesal", "hopia", "ensaymada", "croquette", "paella", "risotto", "pierogi", "soba", "fuumen",
                "toast")) {
            return FoodCategory.CARBS;
        }

        return null;
    }

    private static boolean isCompatibilityAddon(Item item) {
        String namespace = Registries.ITEM.getId(item).getNamespace();
        return COMPAT_ADDON_NAMESPACE_CACHE.computeIfAbsent(namespace, id -> {
            if (COMPAT_ADDON_NAMESPACES.contains(id)) {
                return true;
            }
            return FabricLoader.getInstance().getModContainer(id)
                    .map(container -> COMPAT_ADDON_NAMES.contains(container.getMetadata().getName().toLowerCase()))
                    .orElse(false);
        });
    }

    private static boolean containsAny(String value, String... parts) {
        for (String part : parts) {
            if (value.contains(part)) {
                return true;
            }
        }
        return false;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static final Map<String, Integer> VIGOR_LEVELS = Map.ofEntries(
            Map.entry("farmersdelight:mixed_salad", 4),
            Map.entry("farmersdelight:nether_salad", 4),
            Map.entry("farmersdelight:stuffed_potato", 4),
            Map.entry("farmersdelight:ratatouille", 6),
            Map.entry("farmersdelight:stuffed_pumpkin", 8),
            Map.entry("farmersdelight:gleaming_salad", 10),
            Map.entry("farmersdelight:gleaming_salad_block", 12),
            Map.entry("farmersdelight:stuffed_pumpkin_block", 12)
    );

    private static final Map<String, Integer> DESSERT_DURATIONS = Map.ofEntries(
            Map.entry("minecraft:pumpkin_pie", 180),
            Map.entry("minecraft:cake", 180),
            Map.entry("farmersdelight:apple_pie", 180),
            Map.entry("farmersdelight:apple_pie_slice", 180),
            Map.entry("farmersdelight:chocolate_pie", 180),
            Map.entry("farmersdelight:chocolate_pie_slice", 180),
            Map.entry("farmersdelight:pumpkin_pie_slice", 180),
            Map.entry("farmersdelight:sweet_berry_cheesecake", 180),
            Map.entry("farmersdelight:sweet_berry_cheesecake_slice", 180),
            Map.entry("farmersdelight:cake_slice", 180),
            Map.entry("farmersdelight:hot_cocoa", 105),
            Map.entry("farmersdelight:glow_berry_custard", 90),
            Map.entry("farmersdelight:fruit_salad", 75),
            Map.entry("farmersdelight:apple_cider", 60),
            Map.entry("farmersdelight:melon_juice", 45)
    );

    private record DurationRange(int minSeconds, int maxSeconds) {
        private int secondsFor(FoodComponent food, FoodComplexity complexity) {
            int nutrition = Math.max(0, food.nutrition());
            double hunger = clamp01(nutrition / TOP_TIER_NUTRITION);
            double saturation = clamp01(Math.max(0.0D, nutrition * food.saturation() * 2.0D) / TOP_TIER_SATURATION);
            int raw = (int) Math.round(minSeconds + (maxSeconds - minSeconds)
                    * (hunger * 0.6D + saturation * 0.4D) * complexity.multiplier());
            return clamp(Math.round(raw / (float) DURATION_STEP_SECONDS) * DURATION_STEP_SECONDS, minSeconds, maxSeconds);
        }

        private static double clamp01(double value) {
            return Math.max(0.0D, Math.min(1.0D, value));
        }
    }

    private enum FoodComplexity {
        VERY_SIMPLE(0.35D), SIMPLE(0.55D), STANDARD(0.75D), INVOLVED(0.9D), COMPLEX(1.0D), FEAST(1.1D);

        private final double multiplier;

        FoodComplexity(double multiplier) {
            this.multiplier = multiplier;
        }

        private double multiplier() {
            return multiplier;
        }

        private static FoodComplexity of(Item item) {
            return VALUES.getOrDefault(itemId(item), STANDARD);
        }

        private static final Map<String, FoodComplexity> VALUES = createValues();

        private static Map<String, FoodComplexity> createValues() {
            Map<String, FoodComplexity> values = new HashMap<>();
            add(values, VERY_SIMPLE, "minecraft:cookie", "farmersdelight:rice", "farmersdelight:rice_panicle",
                    "farmersdelight:wheat_dough", "farmersdelight:raw_pasta", "farmersdelight:pie_crust",
                    "farmersdelight:cooked_rice", "farmersdelight:cabbage", "farmersdelight:tomato",
                    "farmersdelight:onion", "farmersdelight:tomato_sauce", "farmersdelight:pumpkin_slice",
                    "farmersdelight:cabbage_leaf", "farmersdelight:chicken_cuts", "farmersdelight:cod_slice",
                    "farmersdelight:salmon_slice", "farmersdelight:mutton_chops", "farmersdelight:minced_beef",
                    "farmersdelight:milk_bottle");
            add(values, SIMPLE, "minecraft:pumpkin_pie", "farmersdelight:bone_broth", "farmersdelight:apple_cider",
                    "farmersdelight:hot_cocoa", "farmersdelight:melon_juice", "farmersdelight:cake_slice",
                    "farmersdelight:apple_pie_slice", "farmersdelight:sweet_berry_cheesecake_slice",
                    "farmersdelight:chocolate_pie_slice", "farmersdelight:pumpkin_pie_slice",
                    "farmersdelight:sweet_berry_cookie", "farmersdelight:honey_cookie", "farmersdelight:melon_popsicle",
                    "farmersdelight:glow_berry_custard", "farmersdelight:fruit_salad", "farmersdelight:kelp_roll_slice",
                    "farmersdelight:salmon_roll", "farmersdelight:cod_roll", "farmersdelight:fried_egg",
                    "farmersdelight:beef_patty", "farmersdelight:cooked_chicken_cuts", "farmersdelight:cooked_bacon",
                    "farmersdelight:cooked_cod_slice", "farmersdelight:cooked_salmon_slice",
                    "farmersdelight:cooked_mutton_chops", "farmersdelight:bacon", "farmersdelight:ham",
                    "farmersdelight:smoked_ham");
            add(values, STANDARD, "farmersdelight:fried_rice", "farmersdelight:mushroom_rice",
                    "farmersdelight:vegetable_noodles", "farmersdelight:dumplings", "farmersdelight:mutton_wrap",
                    "farmersdelight:kelp_roll", "farmersdelight:mixed_salad", "farmersdelight:nether_salad",
                    "farmersdelight:stuffed_potato", "farmersdelight:barbecue_stick", "farmersdelight:egg_sandwich",
                    "farmersdelight:cabbage_rolls", "farmersdelight:dog_food");
            add(values, INVOLVED, "farmersdelight:beef_stew", "farmersdelight:chicken_soup",
                    "farmersdelight:vegetable_soup", "farmersdelight:fish_stew", "farmersdelight:pumpkin_soup",
                    "farmersdelight:baked_cod_stew", "farmersdelight:noodle_soup", "farmersdelight:onion_soup",
                    "farmersdelight:pasta_with_meatballs", "farmersdelight:pasta_with_mutton_chop",
                    "farmersdelight:squid_ink_pasta", "farmersdelight:chicken_sandwich", "farmersdelight:hamburger",
                    "farmersdelight:bacon_sandwich", "farmersdelight:bacon_and_eggs", "farmersdelight:roasted_mutton_chops",
                    "farmersdelight:steak_and_potatoes", "farmersdelight:grilled_salmon", "farmersdelight:ratatouille",
                    "farmersdelight:horse_feed");
            add(values, COMPLEX, "minecraft:cake", "farmersdelight:apple_pie", "farmersdelight:sweet_berry_cheesecake",
                    "farmersdelight:chocolate_pie", "farmersdelight:stuffed_pumpkin",
                    "farmersdelight:stuffed_pumpkin_block", "farmersdelight:gleaming_salad",
                    "farmersdelight:gleaming_salad_block", "farmersdelight:rice_roll_medley_block");
            add(values, FEAST, "farmersdelight:roast_chicken", "farmersdelight:honey_glazed_ham",
                    "farmersdelight:shepherds_pie");
            return Map.copyOf(values);
        }

        private static void add(Map<String, FoodComplexity> values, FoodComplexity complexity, String... ids) {
            for (String id : ids) values.put(id, complexity);
        }
    }

    private enum FoodCategory {
        SOUPS, DESSERT, CARBS, VEGGIES, PROTEIN, SNACK;

        private static FoodCategory of(ItemStack stack) {
            return of(stack.getItem(), stack.get(DataComponentTypes.CONSUMABLE));
        }

        private static FoodCategory of(Item item, ConsumableComponent consumable) {
            if (isExcludedFromRework(item, consumable)) {
                return null;
            }
            FoodCategory builtinCategory = fromItem(item);
            if (builtinCategory == null && !isCompatibilityAddon(item)) {
                return null;
            }
            ItemStack stack = item.getDefaultStack();
            if (stack.isIn(FarmersDelightFoodEffects.SNACK)) return SNACK;
            if (stack.isIn(FarmersDelightFoodEffects.SOUPS)) return SOUPS;
            if (stack.isIn(FarmersDelightFoodEffects.DESSERT)) return DESSERT;
            if (stack.isIn(FarmersDelightFoodEffects.CARBS)) return CARBS;
            if (stack.isIn(FarmersDelightFoodEffects.VEGGIES)) return VEGGIES;
            if (stack.isIn(FarmersDelightFoodEffects.PROTEIN)) return PROTEIN;
            return builtinCategory != null ? builtinCategory : addonFallbackCategory(stack.getItem());
        }

        private static FoodCategory forDefaultComponents(Item item, ConsumableComponent consumable) {
            if (isStaticallyExcludedFromRework(item, consumable)) {
                return null;
            }
            FoodCategory builtinCategory = fromItem(item);
            if (builtinCategory != null) {
                return builtinCategory;
            }
            return isCompatibilityAddon(item) ? addonFallbackCategory(item) : null;
        }

        private static FoodCategory fromItem(Item item) {
            return BUILTIN_CATEGORIES.get(itemId(item));
        }

        private static final Map<String, FoodCategory> BUILTIN_CATEGORIES = createCategories();

        private static Map<String, FoodCategory> createCategories() {
            Map<String, FoodCategory> categories = new HashMap<>();
            add(categories, SOUPS, "minecraft:beetroot_soup", "minecraft:mushroom_stew", "minecraft:rabbit_stew",
                    "farmersdelight:bone_broth", "farmersdelight:beef_stew", "farmersdelight:chicken_soup",
                    "farmersdelight:vegetable_soup", "farmersdelight:fish_stew", "farmersdelight:pumpkin_soup",
                    "farmersdelight:baked_cod_stew", "farmersdelight:noodle_soup", "farmersdelight:onion_soup");
            add(categories, DESSERT, "minecraft:cake", "minecraft:pumpkin_pie", "farmersdelight:apple_pie",
                    "farmersdelight:sweet_berry_cheesecake", "farmersdelight:chocolate_pie",
                    "farmersdelight:glow_berry_custard", "farmersdelight:fruit_salad");
            add(categories, SNACK, "minecraft:cookie", "minecraft:dried_kelp", "farmersdelight:sweet_berry_cookie",
                    "farmersdelight:honey_cookie", "farmersdelight:melon_popsicle");
            add(categories, CARBS, "farmersdelight:fried_rice", "farmersdelight:mushroom_rice", "farmersdelight:vegetable_noodles",
                    "farmersdelight:pasta_with_meatballs", "farmersdelight:pasta_with_mutton_chop",
                    "farmersdelight:squid_ink_pasta", "farmersdelight:dumplings", "farmersdelight:mutton_wrap",
                    "farmersdelight:kelp_roll", "farmersdelight:salmon_roll", "farmersdelight:cod_roll",
                    "farmersdelight:rice_roll_medley_block", "farmersdelight:horse_feed");
            add(categories, VEGGIES, "farmersdelight:mixed_salad", "farmersdelight:nether_salad", "farmersdelight:stuffed_potato",
                    "farmersdelight:ratatouille", "farmersdelight:stuffed_pumpkin",
                    "farmersdelight:stuffed_pumpkin_block", "farmersdelight:gleaming_salad",
                    "farmersdelight:gleaming_salad_block");
            add(categories, PROTEIN, "farmersdelight:barbecue_stick", "farmersdelight:egg_sandwich",
                    "farmersdelight:chicken_sandwich", "farmersdelight:hamburger", "farmersdelight:bacon_sandwich",
                    "farmersdelight:cabbage_rolls", "farmersdelight:bacon_and_eggs", "farmersdelight:steak_and_potatoes", "farmersdelight:roast_chicken",
                    "farmersdelight:honey_glazed_ham", "farmersdelight:shepherds_pie", "farmersdelight:dog_food");
            return Map.copyOf(categories);
        }

        private static void add(Map<String, FoodCategory> categories, FoodCategory category, String... ids) {
            for (String id : ids) categories.put(id, category);
        }
    }

    private static final class SugarState {
        private double charge;
        private double lastX;
        private double lastZ;

        private SugarState(ServerPlayerEntity player) {
            lastX = player.getX();
            lastZ = player.getZ();
        }

        private void tick(ServerPlayerEntity player) {
            double dx = player.getX() - lastX;
            double dz = player.getZ() - lastZ;
            lastX = player.getX();
            lastZ = player.getZ();
            if (player.isOnGround() && dx * dx + dz * dz > 0.0025D) {
                charge = Math.min(SUGAR_MAX_CHARGE, charge + SUGAR_GAIN_PER_TICK);
            } else if (!player.isOnGround()) {
                charge = Math.max(0.0D, charge - SUGAR_LOSS_PER_TICK);
            }
        }
    }
}
