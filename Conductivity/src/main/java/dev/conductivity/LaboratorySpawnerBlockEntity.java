package dev.conductivity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Spawner;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class LaboratorySpawnerBlockEntity extends BlockEntity implements Spawner {
    private final BaseSpawner spawner = new BaseSpawner() {
        @Override
        public void broadcastEvent(Level level, BlockPos pos, int event) {
            level.blockEvent(pos, ConductivityMod.LAB_SPAWNER, event, 0);
        }
    };

    public LaboratorySpawnerBlockEntity(BlockPos pos, BlockState state) {
        super(ConductivityMod.LAB_SPAWNER_ENTITY_TYPE, pos, state);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state,
                                  LaboratorySpawnerBlockEntity blockEntity) {
        blockEntity.spawner.clientTick(level, pos);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state,
                                  LaboratorySpawnerBlockEntity blockEntity) {
        if (level instanceof ServerLevel serverLevel) blockEntity.spawner.serverTick(serverLevel, pos);
    }

    public BaseSpawner getSpawner() {
        return spawner;
    }

    @Override
    public void setEntityId(EntityType<?> type, RandomSource random) {
        if (getLevel() != null) spawner.setEntityId(type, getLevel(), random, getBlockPos());
        setChanged();
    }

    @Override
    public void setEntityData(TypedEntityData<EntityType<?>> data, RandomSource random) {
        if (getLevel() != null) spawner.setEntityData(data, getLevel(), random, getBlockPos());
        setChanged();
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        if (getLevel() != null) spawner.load(getLevel(), getBlockPos(), input);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        spawner.save(output);
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        return (getLevel() != null && spawner.onEventTriggered(getLevel(), id)) || super.triggerEvent(id, param);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider provider) {
        return saveCustomOnly(provider);
    }
}
