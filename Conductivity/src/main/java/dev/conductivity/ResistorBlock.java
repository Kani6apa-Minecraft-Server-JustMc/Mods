package dev.conductivity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneWireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.Orientation;

public class ResistorBlock extends BaseEntityBlock {
    public static final BooleanProperty POWERED = BooleanProperty.create("powered");
    public static final BooleanProperty BOILING = BooleanProperty.create("boiling");
    private static final int BOILING_START_TICKS = 40;
    private static final int EXPLOSION_TICKS = 140;

    public ResistorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(POWERED, false).setValue(BOILING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED, BOILING);
    }

    @Override
    protected boolean shouldChangedStateKeepBlockEntity(BlockState state) {
        return true;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ResistorBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        return (tickLevel, tickPos, tickState, blockEntity) -> {
            if (tickLevel instanceof ServerLevel server && blockEntity instanceof ResistorBlockEntity resistor) {
                serverTick(server, tickPos, tickState, resistor);
            }
        };
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return state.getValue(BOILING);
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return signalStrength(state);
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return signalStrength(state);
    }

    @Override
    protected int ownSignal(BlockState state, BlockGetter level, BlockPos pos) {
        return signalStrength(state);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return state.getValue(BOILING);
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        return signalStrength(state);
    }

    private int signalStrength(BlockState state) {
        return state.getValue(BOILING) ? 15 : 0;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moved) {
        super.onPlace(state, level, pos, oldState, moved);
        update(level, pos);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block,
                                   Orientation orientation, boolean moved) {
        super.neighborChanged(state, level, pos, block, orientation, moved);
        update(level, pos);
    }

    private void update(Level level, BlockPos pos) {
        if (level.isClientSide()) return;
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof ResistorBlock)) return;
        boolean powered = hasInput(level, pos);
        if (state.getValue(POWERED) != powered) {
            level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
        }
        absorbRedstoneBlocks(level, pos);
        if (powered) applyAbsorption(level, pos);
        else level.updateNeighbourForOutputSignal(pos, this);
    }

    private static void serverTick(ServerLevel level, BlockPos pos, BlockState state,
                                   ResistorBlockEntity blockEntity) {
        if (!(state.getBlock() instanceof ResistorBlock resistor)) return;
        resistor.update(level, pos);
        state = level.getBlockState(pos);
        int redstoneBlocks = countRedstoneBlocks(level, pos);
        if (redstoneBlocks < 2) {
            if (blockEntity.getOverloadTicks() != 0) blockEntity.setOverloadTicks(0);
            resistor.setBoiling(level, pos, state, false);
            return;
        }

        int ticks = blockEntity.getOverloadTicks() + 1;
        blockEntity.setOverloadTicks(ticks);
        boolean boiling = ticks >= BOILING_START_TICKS;
        resistor.setBoiling(level, pos, state, boiling);
        if (boiling) {
            if (ticks == BOILING_START_TICKS || ticks % 20 == 0) {
                level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.8f, 0.65f);
            }
            if (ticks % 5 == 0) {
                level.sendParticles(ParticleTypes.LARGE_SMOKE,
                        pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5,
                        2, 0.2, 0.25, 0.2, 0.01);
            }
        }
        if (ticks >= EXPLOSION_TICKS) {
            level.removeBlock(pos, false);
            level.explode(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                    2.5f, true, Level.ExplosionInteraction.TNT);
        }
    }

    private void setBoiling(Level level, BlockPos pos, BlockState state, boolean boiling) {
        if (state.getValue(BOILING) == boiling) return;
        level.setBlock(pos, state.setValue(BOILING, boiling), Block.UPDATE_ALL);
        level.updateNeighbourForOutputSignal(pos, this);
    }

    private static int countRedstoneBlocks(Level level, BlockPos pos) {
        int count = 0;
        for (Direction direction : Direction.values()) {
            if (isRedstoneBlock(level.getBlockState(pos.relative(direction)))) count++;
        }
        return count;
    }

    private static boolean isRedstoneBlock(BlockState state) {
        return state.getBlock() == Blocks.REDSTONE_BLOCK
                || state.getBlock() == ConductivityMod.ABSORBED_REDSTONE_BLOCK;
    }

    private boolean hasInput(Level level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            BlockPos neighbor = pos.relative(direction);
            BlockState state = level.getBlockState(neighbor);
            if (isRedstoneBlock(state)) return true;
            if (state.getDirectSignal(level, neighbor, direction.getOpposite()) > 0
                    || state.getSignal(level, neighbor, direction.getOpposite()) > 0) return true;
        }
        return false;
    }

    private void absorbRedstoneBlocks(Level level, BlockPos center) {
        for (Direction direction : Direction.values()) {
            BlockPos pos = center.relative(direction);
            if (level.getBlockState(pos).getBlock() == Blocks.REDSTONE_BLOCK) {
                level.setBlock(pos, ConductivityMod.ABSORBED_REDSTONE_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
            }
        }
    }

    private void applyAbsorption(Level level, BlockPos center) {
        for (Direction direction : Direction.values()) {
            for (int distance = 1; distance <= 15; distance++) {
                BlockPos pos = center.relative(direction, distance);
                BlockState state = level.getBlockState(pos);
                if (!(state.getBlock() instanceof RedstoneWireBlock)) break;
                int power = Math.max(0, 16 - distance);
                if (state.getValue(RedstoneWireBlock.POWER) != power) {
                    level.setBlock(pos, state.setValue(RedstoneWireBlock.POWER, power), Block.UPDATE_CLIENTS);
                }
            }
        }
    }
}
