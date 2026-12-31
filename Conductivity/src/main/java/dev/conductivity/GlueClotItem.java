package dev.conductivity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public class GlueClotItem extends Item {
    public GlueClotItem(Properties properties) {
        super(properties.food(new FoodProperties(0, 0.0f, true)).usingConvertsTo(Items.GLASS_BOTTLE));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
        if (!level.getBlockState(pos).canBeReplaced()) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            BlockState state = ConductivityMod.GLUE_PATCH.defaultBlockState()
                    .setValue(GluePatchBlock.FACING, context.getClickedFace().getOpposite());
            level.setBlock(pos, state, Block.UPDATE_ALL);
            context.getItemInHand().shrink(1);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide()) entity.addEffect(new MobEffectInstance(ConductivityMod.STICKY, 3600));
        return result;
    }
}
