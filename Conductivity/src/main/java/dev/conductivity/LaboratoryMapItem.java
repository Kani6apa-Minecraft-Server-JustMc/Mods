package dev.conductivity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

import java.util.function.Consumer;

public class LaboratoryMapItem extends Item {
    public LaboratoryMapItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResult.PASS;
        ServerLevel serverLevel = serverPlayer.level();
        BlockPos target = LaboratoryLocations.get(serverLevel).nearest(serverPlayer.blockPosition());
        if (target == null) target = findNearestLaboratory(serverLevel, serverPlayer);
        if (target == null) {
            serverPlayer.sendSystemMessage(Component.translatable("message.conductivity.no_laboratory"), true);
            return InteractionResult.FAIL;
        }
        BlockPos destination = target;
        ItemStack map = MapItem.create(serverLevel, serverPlayer.getBlockX(), serverPlayer.getBlockZ(),
                (byte) 0, true, false);
        map.set(DataComponents.CUSTOM_NAME, Component.translatable("item.conductivity.laboratory_map"));
        MapItemSavedData.addTargetDecoration(map, destination, "conductivity:laboratory",
                ConductivityMod.LABORATORY_MAP_MARKER);
        CustomData.update(DataComponents.CUSTOM_DATA, map, tag -> tag.putLong("LaboratoryTarget", destination.asLong()));
        serverPlayer.getInventory().placeItemBackInInventory(map, Prediction.SERVER_ONLY);
        serverPlayer.getItemInHand(hand).shrink(1);
        return InteractionResult.SUCCESS;
    }

    private BlockPos findNearestLaboratory(ServerLevel level, ServerPlayer player) {
        ResourceKey<Structure> key = ResourceKey.create(Registries.STRUCTURE,
                Identifier.fromNamespaceAndPath(ConductivityMod.MOD_ID, "laboratory"));
        var structure = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).get(key).orElse(null);
        if (structure == null) return null;
        var nearest = level.getChunkSource().getGenerator().findNearestMapStructure(level,
                HolderSet.direct(structure), player.blockPosition(), 100, false);
        if (nearest == null) return null;
        return nearest.getFirst().offset(4, 0, 16);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        tooltip.accept(Component.translatable("item.conductivity.laboratory_map.description"));
    }
}
