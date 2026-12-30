package dev.conductivity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SpawnerBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class LaboratorySpawnerBlock extends SpawnerBlock {
    public LaboratorySpawnerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LaboratorySpawnerBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        return (tickLevel, tickPos, tickState, blockEntity) -> {
            if (!(blockEntity instanceof LaboratorySpawnerBlockEntity laboratory)) return;
            if (tickLevel.isClientSide()) {
                LaboratorySpawnerBlockEntity.clientTick(tickLevel, tickPos, tickState, laboratory);
            } else {
                LaboratorySpawnerBlockEntity.serverTick(tickLevel, tickPos, tickState, laboratory);
            }
        };
    }
}
