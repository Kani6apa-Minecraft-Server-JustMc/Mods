package dev.conductivity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

public final class Analyzer {
    private Analyzer() {
    }

    public static void analyzeBlock(ServerPlayer player, Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        title(player, "=== Анализ блока ===");
        line(player, "Название: ", state.getBlock().getName());

        Identifier biome = level.getBiome(pos).unwrapKey().map(key -> key.identifier()).orElse(null);
        if (biome != null) {
            line(player, "Биом: ", Component.translatable(
                    "biome." + biome.getNamespace() + "." + biome.getPath()));
        }
        line(player, "Инструмент: ", tool(state));

        for (Property.Value<?> value : state.getValues().toList()) {
            line(player, propertyName(value.property().getName()).getString() + ": ", propertyValue(value));
        }

        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof Container container) {
            boolean empty = true;
            for (int i = 0; i < container.getContainerSize(); i++) {
                ItemStack stack = container.getItem(i);
                if (stack.isEmpty()) continue;
                empty = false;
                line(player, "Содержимое: ", Component.literal(
                        stack.getItemName().getString() + " x" + stack.getCount()));
            }
            if (empty) text(player, "Контейнер пуст", ChatFormatting.GRAY);
        }

        String id = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
        description(player, Descriptions.get(id));
    }

    public static void analyzeEntity(ServerPlayer player, LivingEntity entity) {
        title(player, "=== Анализ существа ===");
        line(player, "Существо: ", entity.getName());
        line(player, "Тип: ", Component.literal(
                BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString()));
        line(player, "Здоровье: ", Component.literal(
                entity.getHealth() + " / " + entity.getMaxHealth()));

        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = entity.getItemBySlot(slot);
            if (!stack.isEmpty()) {
                line(player, "Экипировка: ", Component.literal(
                        slot.getName() + ": " + stack.getItemName().getString()));
            }
        }
        for (var effect : entity.getActiveEffects()) {
            line(player, "Эффект: ", Component.literal(
                    effect.getEffect().value().getDisplayName().getString()
                            + " (" + effect.getDuration() + " т.)"));
        }

        if (entity instanceof Player target) {
            var inventory = target.getInventory();
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                ItemStack stack = inventory.getItem(i);
                if (!stack.isEmpty()) {
                    line(player, "Инвентарь: ", Component.literal(
                            stack.getItemName().getString() + " x" + stack.getCount()));
                }
            }
            line(player, "Голод: ", Component.literal(target.getFoodData().getFoodLevel() + " / 20"));
            if (target instanceof ServerPlayer serverPlayer) {
                var respawn = serverPlayer.getRespawnConfig().respawnData();
                line(player, "Точка спавна: ", Component.literal(
                        respawn.dimension().identifier() + " " + respawn.pos().toShortString()));
            }
        }

        String id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
        description(player, Descriptions.get(id));
    }

    private static Component tool(BlockState state) {
        var block = state.getBlock().builtInRegistryHolder();
        if (block.is(BlockTags.MINEABLE_WITH_PICKAXE)) return Component.literal("Кирка");
        if (block.is(BlockTags.MINEABLE_WITH_AXE)) return Component.literal("Топор");
        if (block.is(BlockTags.MINEABLE_WITH_SHOVEL)) return Component.literal("Лопата");
        if (block.is(BlockTags.MINEABLE_WITH_HOE)) return Component.literal("Мотыга");
        return Component.literal("Любой инструмент");
    }

    private static Component propertyName(String name) {
        return switch (name) {
            case "waterlogged" -> Component.literal("Вода");
            case "facing" -> Component.literal("Направление");
            case "powered" -> Component.literal("Питание");
            case "age" -> Component.literal("Возраст");
            case "level" -> Component.literal("Уровень");
            case "half" -> Component.literal("Половина");
            default -> Component.literal(name);
        };
    }

    private static Component propertyValue(Property.Value<?> value) {
        return switch (value.valueName()) {
            case "true" -> Component.literal("Есть");
            case "false" -> Component.literal("Нет");
            case "north" -> Component.literal("Север");
            case "south" -> Component.literal("Юг");
            case "east" -> Component.literal("Восток");
            case "west" -> Component.literal("Запад");
            case "up" -> Component.literal("Верх");
            case "down" -> Component.literal("Низ");
            case "top" -> Component.literal("Верх");
            case "bottom" -> Component.literal("Низ");
            default -> Component.literal(value.valueName());
        };
    }

    private static void description(ServerPlayer player, String description) {
        if (description == null) {
            text(player, "Описания нету", ChatFormatting.DARK_GRAY);
        } else {
            line(player, "Описание: ", Component.literal(description));
        }
    }

    private static void title(ServerPlayer player, String value) {
        player.sendSystemMessage(Component.literal(value).withStyle(ChatFormatting.GOLD));
    }

    private static void line(ServerPlayer player, String label, Component value) {
        player.sendSystemMessage(Component.literal(label).append(value));
    }

    private static void text(ServerPlayer player, String value, ChatFormatting formatting) {
        player.sendSystemMessage(Component.literal(value).withStyle(formatting));
    }
}
