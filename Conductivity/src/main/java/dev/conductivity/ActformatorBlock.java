package dev.conductivity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseItemBehavior;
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
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

public class ActformatorBlock extends DispenserBlock {
    public static final BooleanProperty SOUND_MODULE = BooleanProperty.create("sound_module");
    public static final BooleanProperty BREAKER_MODULE = BooleanProperty.create("breaker_module");

    public ActformatorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(SOUND_MODULE, false).setValue(BREAKER_MODULE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(SOUND_MODULE, BREAKER_MODULE);
    }

    @Override
    public ActformatorBlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ActformatorBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hit) {
        boolean sound = stack.is(ConductivityMod.SOUND_EFFECT_MODULE);
        boolean breaker = stack.is(ConductivityMod.BREAKER_MODULE);
        if (stack.is(ConductivityMod.SWORD_MODULE)) {
            if (!level.isClientSide()) {
                player.sendSystemMessage(Component.translatable("message.conductivity.module_not_compatible"));
            }
            return InteractionResult.FAIL;
        }
        if (!sound && !breaker) return super.useItemOn(stack, state, level, pos, player, hand, hit);
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        ActformatorBlockEntity actformator = ensureCustomBlockEntity(level, pos, state);
        if (actformator == null) return InteractionResult.FAIL;
        if ((sound && state.getValue(SOUND_MODULE)) || (breaker && state.getValue(BREAKER_MODULE))) {
            player.sendSystemMessage(Component.translatable("message.conductivity.module_already_installed"));
            return InteractionResult.FAIL;
        }
        if ((sound && state.getValue(BREAKER_MODULE)) || (breaker && state.getValue(SOUND_MODULE))) {
            player.sendSystemMessage(Component.translatable("message.conductivity.modules_incompatible"));
            return InteractionResult.FAIL;
        }
        actformator.setItem(ActformatorMenu.MODULE_SLOT, stack.copyWithCount(1));
        if (!player.isCreative()) stack.shrink(1);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        ActformatorBlockEntity actformator = level.isClientSide() ? null : ensureCustomBlockEntity(level, pos, state);
        if (player.isShiftKeyDown() && (state.getValue(SOUND_MODULE) || state.getValue(BREAKER_MODULE))) {
            if (actformator != null) {
                ItemStack module = actformator.getItem(ActformatorMenu.MODULE_SLOT).copy();
                actformator.setItem(ActformatorMenu.MODULE_SLOT, ItemStack.EMPTY);
                if (!module.isEmpty()) Block.popResource(level, pos, module);
            }
            return InteractionResult.SUCCESS;
        }
        InteractionResult result = super.useWithoutItem(state, level, pos, player, hit);
        if (!level.isClientSide() && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer
                && serverPlayer.containerMenu instanceof ActformatorMenu menu) {
            net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(serverPlayer,
                    new ActformatorMenuPayload(menu.containerId, pos, menu.isBreaker(), menu.isSound(),
                            menu.getItems(), menu.getCarried()));
        }
        return result;
    }

    @Override
    public <T extends net.minecraft.world.level.block.entity.BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(
            Level level, BlockState state, net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
        if (level.isClientSide()) return null;
        return (tickLevel, tickPos, tickState, blockEntity) -> {
            if (blockEntity instanceof ActformatorBlockEntity actformator
                    && tickLevel instanceof ServerLevel serverLevel) {
                actformator.tick(serverLevel, tickPos, tickState);
            }
        };
    }

    @Override
    protected void dispenseFrom(ServerLevel level, BlockState state, BlockPos pos) {
        ActformatorBlockEntity actformator = ensureCustomBlockEntity(level, pos, state);
        if (actformator == null) return;
        if (state.getValue(BREAKER_MODULE)) {
            actformator.breakAhead(level, state);
            return;
        }
        if (!state.getValue(SOUND_MODULE)) {
            dispenseLikeVanilla(level, state, pos, actformator);
            return;
        }
        int slot = actformator.getRandomSoundSlot(level.getRandom());
        if (slot < 0) {
            level.levelEvent(1001, pos, 0);
            return;
        }
        ItemStack stack = actformator.getItem(slot);
        if (stack.is(ConductivityMod.DEJA_VU_DISC)) {
            if (!DejaVuDiscManager.playNext(level, pos, stack)) level.levelEvent(1001, pos, 0);
            return;
        }
        SoundEvent sound = SoundEffectModule.soundOf(stack);
        if (sound == null) return;
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0f, 1.0f);
        stack.shrink(1);
        actformator.setItem(slot, stack);
    }

    private ActformatorBlockEntity ensureCustomBlockEntity(Level level, BlockPos pos, BlockState state) {
        if (level.getBlockEntity(pos) instanceof ActformatorBlockEntity actformator) return actformator;
        if (!(level.getBlockEntity(pos) instanceof DispenserBlockEntity oldDispenser)) return null;
        ActformatorBlockEntity upgraded = new ActformatorBlockEntity(pos, state);
        for (int slot = 0; slot < oldDispenser.getContainerSize(); slot++) {
            upgraded.setItem(slot, oldDispenser.getItem(slot).copy());
        }
        upgraded.setLevel(level);
        level.setBlockEntity(upgraded);
        return upgraded;
    }

    private void dispenseLikeVanilla(ServerLevel level, BlockState state, BlockPos pos,
                                     DispenserBlockEntity dispenser) {
        BlockSource source = new BlockSource(level, pos, state, dispenser);
        int slot = dispenser.getRandomSlot(level.getRandom());
        if (slot < 0) {
            level.levelEvent(1001, pos, 0);
            level.gameEvent(GameEvent.BLOCK_ACTIVATE, pos, GameEvent.Context.of(dispenser.getBlockState()));
            return;
        }
        ItemStack stack = dispenser.getItem(slot);
        DispenseItemBehavior behavior = getDispenseMethod(level, stack);
        if (behavior != DispenseItemBehavior.NOOP) {
            dispenser.setItem(slot, behavior.dispense(source, stack));
        }
    }
}
