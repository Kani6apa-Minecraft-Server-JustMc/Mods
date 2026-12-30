package dev.conductivity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

public class ActformatorBlock extends DispenserBlock {
    public static final BooleanProperty SOUND_MODULE = BooleanProperty.create("sound_module");

    public ActformatorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(SOUND_MODULE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(SOUND_MODULE);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(ConductivityMod.SOUND_EFFECT_MODULE)) {
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (state.getValue(SOUND_MODULE)) {
            player.sendSystemMessage(Component.literal("В Актформатор уже установлен модуль «Звукоэффект»."));
            return InteractionResult.FAIL;
        }
        level.setBlock(pos, state.setValue(SOUND_MODULE, true), Block.UPDATE_ALL);
        if (!player.isCreative()) stack.shrink(1);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (state.getValue(SOUND_MODULE) && player.isShiftKeyDown()) {
            if (!level.isClientSide()) {
                level.setBlock(pos, state.setValue(SOUND_MODULE, false), Block.UPDATE_ALL);
                Block.popResource(level, pos, new ItemStack(ConductivityMod.SOUND_EFFECT_MODULE));
            }
            return InteractionResult.SUCCESS;
        }
        return super.useWithoutItem(state, level, pos, player, hit);
    }

    @Override
    protected void dispenseFrom(ServerLevel level, BlockState state, BlockPos pos) {
        if (!state.getValue(SOUND_MODULE)) {
            super.dispenseFrom(level, state, pos);
            return;
        }
        if (!(level.getBlockEntity(pos) instanceof DispenserBlockEntity dispenser)) return;
        int slot = dispenser.getRandomSlot(level.getRandom());
        if (slot < 0) {
            level.levelEvent(1001, pos, 0);
            return;
        }
        ItemStack stack = dispenser.getItem(slot);
        if (stack.is(ConductivityMod.DEJA_VU_DISC)) {
            if (!DejaVuDiscManager.playNext(level, pos, stack)) level.levelEvent(1001, pos, 0);
            return;
        }
        SoundEvent sound = SoundEffectModule.soundOf(stack);
        if (sound == null) return;
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0f, 1.0f);
        stack.shrink(1);
        dispenser.setItem(slot, stack);
    }
}
