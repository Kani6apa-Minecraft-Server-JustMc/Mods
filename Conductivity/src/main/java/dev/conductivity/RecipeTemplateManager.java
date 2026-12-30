package dev.conductivity;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.component.CustomData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class RecipeTemplateManager {
    private static final List<TemplateDefinition> DEFINITIONS = new ArrayList<>();
    private static final Map<Item, Set<ResourceKey<Recipe<?>>>> LOCKED = new HashMap<>();
    private static boolean defaultsRegistered;

    private RecipeTemplateManager() {
    }

    public record TemplateDefinition(ResourceKey<Recipe<?>> key, Item result) {
    }

    public static synchronized void registerDefaults() {
        if (defaultsRegistered) return;
        defaultsRegistered = true;
        lock("actformator", ConductivityMod.ACTFORMATOR.asItem());
        lock("electromagnet", ConductivityMod.ELECTROMAGNET.asItem());
        lock("glue_clot", ConductivityMod.GLUE_CLOT);
        lock("particle_analyzer", ConductivityMod.PARTICLE_ANALYZER);
        lock("sound_effect_module", ConductivityMod.SOUND_EFFECT_MODULE);
        lock("mechanical_sword", ConductivityMod.MECHANICAL_SWORD);
        lock("breaker_module", ConductivityMod.BREAKER_MODULE);
    }

    private static synchronized void lock(String recipe, Item result) {
        lock(ResourceKey.create(Registries.RECIPE,
                Identifier.fromNamespaceAndPath(ConductivityMod.MOD_ID, recipe)), result);
    }

    private static synchronized void lock(ResourceKey<Recipe<?>> key, Item result) {
        if (result == null) return;
        boolean exists = DEFINITIONS.stream().anyMatch(definition -> definition.key().equals(key));
        if (!exists) DEFINITIONS.add(new TemplateDefinition(key, result));
        LOCKED.computeIfAbsent(result, ignored -> new HashSet<>()).add(key);
    }

    public static synchronized ItemStack create(ResourceKey<Recipe<?>> key, Item result) {
        registerDefaults();
        ItemStack stack = new ItemStack(ConductivityMod.RECIPE_TEMPLATE);
        String resultId = BuiltInRegistries.ITEM.getKey(result).toString();
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            tag.putString("Recipe", key.identifier().toString());
            tag.putString("Result", resultId);
        });
        lock(key, result);
        return stack;
    }

    public static synchronized List<ItemStack> randomTemplates(RandomSource random, int count) {
        registerDefaults();
        List<TemplateDefinition> pool = new ArrayList<>(DEFINITIONS);
        List<ItemStack> result = new ArrayList<>();
        while (result.size() < count && !pool.isEmpty()) {
            TemplateDefinition definition = pool.remove(random.nextInt(pool.size()));
            result.add(create(definition.key(), definition.result()));
        }
        return result;
    }

    public static ResourceKey<Recipe<?>> getRecipeKey(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return null;
        return data.copyTag().getString("Recipe").map(id -> {
            Identifier identifier = Identifier.tryParse(id);
            return identifier == null ? null : ResourceKey.create(Registries.RECIPE, identifier);
        }).orElse(null);
    }

    public static String getResultId(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return "";
        return data.copyTag().getStringOr("Result", "");
    }

    public static boolean isKnown(ServerPlayer player, ResourceKey<Recipe<?>> key) {
        return key != null && player.getRecipeBook().contains(key);
    }

    public static void learn(ServerPlayer player, ResourceKey<Recipe<?>> key) {
        if (key != null) player.awardRecipesByKey(List.of(key));
    }

    public static synchronized boolean isRecipeAllowed(ServerPlayer player, ResourceKey<Recipe<?>> key) {
        registerDefaults();
        if (key == null) return true;
        for (Set<ResourceKey<Recipe<?>>> keys : LOCKED.values()) {
            if (keys.contains(key) && !player.getRecipeBook().contains(key)) return false;
        }
        return true;
    }

    public static synchronized boolean isCraftAllowed(ServerPlayer player, ItemStack result) {
        registerDefaults();
        if (result.isEmpty()) return true;
        Set<ResourceKey<Recipe<?>>> keys = LOCKED.get(result.getItem());
        if (keys == null || keys.isEmpty()) return true;
        for (ResourceKey<Recipe<?>> key : keys) {
            if (player.getRecipeBook().contains(key)) return true;
        }
        return false;
    }
}
