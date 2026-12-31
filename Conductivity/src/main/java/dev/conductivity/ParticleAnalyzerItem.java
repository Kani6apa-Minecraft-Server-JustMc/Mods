package dev.conductivity;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

public class ParticleAnalyzerItem extends Item {
    public ParticleAnalyzerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getPlayer() instanceof ServerPlayer player && !context.getLevel().isClientSide()) {
            Analyzer.analyzeBlock(player, context.getLevel(), context.getClickedPos());
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity entity, InteractionHand hand) {
        if (player instanceof ServerPlayer serverPlayer && !entity.level().isClientSide()) {
            Analyzer.analyzeEntity(serverPlayer, entity);
        }
        return InteractionResult.SUCCESS;
    }
}
