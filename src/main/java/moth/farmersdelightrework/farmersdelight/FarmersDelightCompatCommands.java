package moth.farmersdelightrework.farmersdelight;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class FarmersDelightCompatCommands {
    private FarmersDelightCompatCommands() {}

    public static void init() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> register(dispatcher));
    }

    private static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("fdrcompat")
                .then(CommandManager.literal("audit").executes(context -> audit(context.getSource())))
                .then(CommandManager.literal("inspect")
                        .then(CommandManager.argument("item", StringArgumentType.word())
                                .executes(context -> inspect(context.getSource(),
                                        StringArgumentType.getString(context, "item"))))));
    }

    private static int audit(ServerCommandSource source) {
        Map<String, Integer> categories = new TreeMap<>();
        List<String> unclassifiedIds = new ArrayList<>();
        int foodCount = 0;
        int excluded = 0;
        int unclassified = 0;

        for (Item item : Registries.ITEM) {
            ItemStack stack = new ItemStack(item);
            if (stack.get(DataComponentTypes.FOOD) == null
                    || !FarmersDelightFoodEffects.isCompatibilityAddonFood(stack)) {
                continue;
            }

            foodCount++;
            if (FarmersDelightFoodEffects.isExcludedFood(stack)) {
                excluded++;
                continue;
            }
            String category = FarmersDelightFoodEffects.categoryName(stack);
            categories.merge(category, 1, Integer::sum);
            if (category.equals("unclassified")) {
                unclassified++;
                if (unclassifiedIds.size() < 12) {
                    unclassifiedIds.add(Registries.ITEM.getId(item).toString());
                }
            }
        }

        String result = "FDR compatibility audit: " + foodCount
                + " add-on foods; applied=" + categories + "; excluded=" + excluded
                + "; unclassified=" + unclassified
                + (unclassifiedIds.isEmpty() ? "" : "; first=" + unclassifiedIds);
        source.sendFeedback(() -> Text.literal(result), false);
        return unclassified == 0 ? 1 : 0;
    }

    private static int inspect(ServerCommandSource source, String itemText) {
        Identifier id;
        try {
            id = Identifier.of(itemText);
        } catch (IllegalArgumentException exception) {
            source.sendError(Text.literal("Invalid item identifier: " + itemText));
            return 0;
        }

        Item item = Registries.ITEM.get(id);
        if (item == Items.AIR && !id.equals(Registries.ITEM.getId(Items.AIR))) {
            source.sendError(Text.literal("Unknown item: " + itemText));
            return 0;
        }

        ItemStack stack = new ItemStack(item);
        boolean food = stack.get(DataComponentTypes.FOOD) != null;
        boolean excluded = food && FarmersDelightFoodEffects.isExcludedFood(stack);
        String category = !food ? "not food"
                : excluded ? "excluded"
                : FarmersDelightFoodEffects.categoryName(stack);
        int vigorLevel = food ? FarmersDelightFoodEffects.vigorLevel(stack) : 0;
        source.sendFeedback(() -> Text.literal(id + ": " + category
                + (vigorLevel == 0 ? "" : "; Vigor " + vigorLevel)), false);
        return food && !category.equals("unclassified") ? 1 : 0;
    }
}
