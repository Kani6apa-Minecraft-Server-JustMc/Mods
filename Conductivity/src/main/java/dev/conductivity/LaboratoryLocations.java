package dev.conductivity;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.ArrayList;
import java.util.List;

public final class LaboratoryLocations extends SavedData {
    private static final Codec<LaboratoryLocations> CODEC = CompoundTag.CODEC.xmap(
            LaboratoryLocations::new, locations -> locations.tag);
    private static final SavedDataType<LaboratoryLocations> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(ConductivityMod.MOD_ID, "laboratory_locations"),
            LaboratoryLocations::new, CODEC, DataFixTypes.SAVED_DATA_MAP_INDEX);

    private final CompoundTag tag;

    public LaboratoryLocations() {
        this(new CompoundTag());
    }

    private LaboratoryLocations(CompoundTag tag) {
        this.tag = tag;
    }

    public static synchronized LaboratoryLocations get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(TYPE);
    }

    public synchronized void add(BlockPos pos) {
        long[] current = tag.getLongArray("Entrances").orElse(new long[0]);
        for (long value : current) {
            if (BlockPos.of(value).equals(pos)) return;
        }
        long[] updated = new long[current.length + 1];
        System.arraycopy(current, 0, updated, 0, current.length);
        updated[current.length] = pos.asLong();
        tag.putLongArray("Entrances", updated);
        setDirty();
    }

    public synchronized BlockPos nearest(BlockPos from) {
        long[] values = tag.getLongArray("Entrances").orElse(new long[0]);
        BlockPos nearest = null;
        double best = Double.MAX_VALUE;
        for (long value : values) {
            BlockPos candidate = BlockPos.of(value);
            double distance = candidate.distSqr(from);
            if (distance < best) {
                best = distance;
                nearest = candidate;
            }
        }
        return nearest;
    }

    public synchronized List<BlockPos> all() {
        List<BlockPos> result = new ArrayList<>();
        for (long value : tag.getLongArray("Entrances").orElse(new long[0])) {
            result.add(BlockPos.of(value));
        }
        return result;
    }
}
