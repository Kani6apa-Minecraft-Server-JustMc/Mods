package dev.conductivity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public class RecipeTemplateItem extends Item {
    public RecipeTemplateItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer serverPlayer) {
            if (RecipeTemplateManager.isKnown(serverPlayer,
                    RecipeTemplateManager.getRecipeKey(player.getItemInHand(hand)))) {
                return InteractionResult.FAIL;
            }
        }
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 60;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BOW;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide() && entity instanceof ServerPlayer player) {
            var key = RecipeTemplateManager.getRecipeKey(stack);
            if (key != null && !RecipeTemplateManager.isKnown(player, key)) {
                RecipeTemplateManager.learn(player, key);
                ConductivityMod.RECIPE_LEARNED.trigger(player);
                level.playSound(null, entity.blockPosition(), SoundEvents.ITEM_BREAK.value(),
                        SoundSource.PLAYERS, 1.0f, 1.0f);
                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, ItemStackTemplate.fromStack(stack)),
                            entity.getX(), entity.getY() + 0.5, entity.getZ(), 8, 0.1, 0.1, 0.1, 0.02);
                }
                stack.shrink(1);
                player.sendSystemMessage(Component.translatable("message.conductivity.recipe_learned"), true);
            }
        }
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        String resultId = RecipeTemplateManager.getResultId(stack);
        Identifier identifier = Identifier.tryParse(resultId);
        Component result = identifier == null ? Component.literal(resultId)
                : new ItemStack(BuiltInRegistries.ITEM.getValue(identifier)).getHoverName();
        tooltip.accept(Component.translatable("item.conductivity.recipe_template.result", result)
                .withStyle(ChatFormatting.GRAY));
    }
}
