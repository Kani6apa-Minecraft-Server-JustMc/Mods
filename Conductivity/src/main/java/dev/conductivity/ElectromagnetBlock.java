package dev.conductivity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.Orientation;

public class ElectromagnetBlock extends Block {
    public static final BooleanProperty POWERED = BooleanProperty.create("powered");

    public ElectromagnetBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return false;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 0;
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 0;
    }

    @Override
    protected int ownSignal(BlockState state, BlockGetter level, BlockPos pos) {
        return 0;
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

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        update(level, pos);
        if (level.getBlockState(pos).getValue(POWERED)) level.scheduleTick(pos, this, 2);
    }

    private void update(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        boolean powered = hasInput(level, pos);
        if (state.getValue(POWERED) != powered) {
            level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
        }
        if (!level.isClientSide()) {
            if (powered) {
                applyAbsorption(level, pos);
                if (level instanceof ServerLevel serverLevel) serverLevel.scheduleTick(pos, this, 2);
            } else {
                level.updateNeighbourForOutputSignal(pos, this);
            }
        }
    }

    private boolean hasInput(Level level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            BlockPos neighbor = pos.relative(direction);
            BlockState state = level.getBlockState(neighbor);
            if (state.getBlock() == Blocks.REDSTONE_BLOCK) return true;
            if (state.getDirectSignal(level, neighbor, direction.getOpposite()) > 0
                    || state.getSignal(level, neighbor, direction.getOpposite()) > 0) return true;
        }
        return false;
    }

    private void applyAbsorption(Level level, BlockPos center) {
        for (Direction direction : Direction.values()) {
            for (int distance = 1; distance <= 15; distance++) {
                BlockPos pos = center.relative(direction, distance);
                BlockState state = level.getBlockState(pos);
                if (!(state.getBlock() instanceof RedstoneWireBlock)) break;
                int power = Math.min(15, distance - 1);
                if (state.getValue(RedstoneWireBlock.POWER) != power) {
                    level.setBlock(pos, state.setValue(RedstoneWireBlock.POWER, power), Block.UPDATE_CLIENTS);
                }
            }
        }
    }
}
