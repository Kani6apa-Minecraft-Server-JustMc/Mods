package dev.conductivity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class RedstoneUtils {
    private RedstoneUtils() {
    }

    public static int powerAt(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() == Blocks.REDSTONE_BLOCK) return 15;
        if (state.getBlock() instanceof RedstoneWireBlock && state.hasProperty(RedstoneWireBlock.POWER)) {
            return state.getValue(RedstoneWireBlock.POWER);
        }
        int power = state.getOwnSignal(level, pos);
        for (Direction direction : Direction.values()) {
            power = Math.max(power, state.getDirectSignal(level, pos, direction));
            power = Math.max(power, state.getSignal(level, pos, direction));
        }
        return Math.max(0, Math.min(15, power));
    }

    public static int nearbyPower(Level level, BlockPos center, int radius) {
        int strongest = 0;
        int total = 0;
        int sources = 0;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -radius, -radius),
                center.offset(radius, radius, radius))) {
            if (pos.equals(center)) continue;
            int power = powerAt(level, pos);
            if (power <= 0) continue;
            double distance = Math.sqrt(pos.distSqr(center));
            if (distance > radius) continue;
            strongest = Math.max(strongest, power);
            total += power;
            sources++;
        }
        if (sources == 0) return 0;
        return Math.min(15, Math.max(strongest, Math.round((float) total / sources)));
    }

    public static float damagePenalty(Level level, BlockPos center, int radius) {
        float penalty = 0.0f;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -radius, -radius),
                center.offset(radius, radius, radius))) {
            if (pos.equals(center)) continue;
            int power = powerAt(level, pos);
            if (power <= 0) continue;
            double distance = Math.sqrt(pos.distSqr(center));
            if (distance > radius) continue;
            double distanceFactor = Math.max(0.15, 1.0 - distance / (radius + 1.0));
            penalty += power * distanceFactor * 0.08f;
        }
        return Math.min(6.0f, penalty);
    }
}
