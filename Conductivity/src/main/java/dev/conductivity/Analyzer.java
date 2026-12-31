package dev.conductivity;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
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

import java.util.ArrayList;
import java.util.List;

public final class Analyzer {
    private Analyzer() {
    }

    public static void analyzeBlock(ServerPlayer player, Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        List<Component> lines = new ArrayList<>();
        lines.add(line("Название: ", state.getBlock().getName()));

        Identifier biome = level.getBiome(pos).unwrapKey().map(key -> key.identifier()).orElse(null);
        if (biome != null) {
            lines.add(line("Биом: ", Component.translatable(
                    "biome." + biome.getNamespace() + "." + biome.getPath())));
        }
        lines.add(line("Инструмент: ", tool(state)));

        for (Property.Value<?> value : state.getValues().toList()) {
            lines.add(line(propertyName(value.property().getName()).getString() + ": ", propertyValue(value)));
        }

        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof Container container) {
            boolean empty = true;
            for (int i = 0; i < container.getContainerSize(); i++) {
                ItemStack stack = container.getItem(i);
                if (stack.isEmpty()) continue;
                empty = false;
                lines.add(line("Содержимое: ", Component.literal(
                        stack.getItemName().getString() + " x" + stack.getCount())));
            }
            if (empty) lines.add(Component.literal("Контейнер пуст").withStyle(ChatFormatting.GRAY));
        }

        String id = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
        int descriptionLine = lines.size();
        String description = Descriptions.get(id);
        boolean missing = description == null;
        if (missing) {
            lines.add(Component.literal("Описания нету").withStyle(ChatFormatting.DARK_GRAY));
        } else {
            lines.add(line("Описание: ", Component.literal(description)));
        }

        ServerPlayNetworking.send(player, new AnalysisPayload("block", NbtUtils.writeBlockState(state), null,
                Component.literal("Анализ блока").withStyle(ChatFormatting.GOLD),
                lines, descriptionLine, missing));
    }

    public static void analyzeEntity(ServerPlayer player, LivingEntity entity) {
        List<Component> lines = new ArrayList<>();
        lines.add(line("Существо: ", entity.getName()));
        lines.add(line("Тип: ", Component.literal(
                BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString())));
        lines.add(line("Здоровье: ", Component.literal(
                entity.getHealth() + " / " + entity.getMaxHealth())));

        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = entity.getItemBySlot(slot);
            if (!stack.isEmpty()) {
                lines.add(line("Экипировка: ", Component.literal(
                        slot.getName() + ": " + stack.getItemName().getString())));
            }
        }
        for (var effect : entity.getActiveEffects()) {
            lines.add(line("Эффект: ", Component.literal(
                    effect.getEffect().value().getDisplayName().getString()
                            + " (" + effect.getDuration() + " т.)")));
        }

        if (entity instanceof Player target) {
            var inventory = target.getInventory();
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                ItemStack stack = inventory.getItem(i);
                if (!stack.isEmpty()) {
                    lines.add(line("Инвентарь: ", Component.literal(
                            stack.getItemName().getString() + " x" + stack.getCount())));
                }
            }
            lines.add(line("Голод: ", Component.literal(target.getFoodData().getFoodLevel() + " / 20")));
            if (target instanceof ServerPlayer serverPlayer) {
                var respawn = serverPlayer.getRespawnConfig().respawnData();
                lines.add(line("Точка спавна: ", Component.literal(
                        respawn.dimension().identifier() + " " + respawn.pos().toShortString())));
            }
        }

        String id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
        int descriptionLine = lines.size();
        String description = Descriptions.get(id);
        boolean missing = description == null;
        if (missing) {
            lines.add(Component.literal("Описания нету").withStyle(ChatFormatting.DARK_GRAY));
        } else {
            lines.add(line("Описание: ", Component.literal(description)));
        }

        Component title = Component.literal(entity instanceof Player ? "Анализ игрока" : "Анализ существа")
                .withStyle(ChatFormatting.GOLD);
        ServerPlayNetworking.send(player, new AnalysisPayload("entity", null, entity.getUUID(),
                title, lines, descriptionLine, missing));
    }

    private static Component line(String label, Component value) {
        return Component.literal(label).append(value);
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
            case "boiling" -> Component.literal("Кипение");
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
}
