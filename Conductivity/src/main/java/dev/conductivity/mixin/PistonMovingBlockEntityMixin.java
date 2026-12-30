package dev.conductivity.mixin;

import dev.conductivity.ActformatorBlock;
import dev.conductivity.ConductivityMod;
import dev.conductivity.PistonMovingBlockEntityAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PistonMovingBlockEntity.class)
public abstract class PistonMovingBlockEntityMixin implements PistonMovingBlockEntityAccess {
    @Unique
    private CompoundTag conductivity$savedBlockEntity;

    @Inject(method = "setLevel", at = @At("RETURN"))
    private void conductivity$captureBlockEntity(Level level, CallbackInfo ci) {
        if (level.isClientSide() || conductivity$savedBlockEntity != null) return;
        PistonMovingBlockEntity self = (PistonMovingBlockEntity) (Object) this;
        if (!self.getMovedState().hasBlockEntity()) return;
        boolean allowed = self.getMovedState().getBlock() instanceof ActformatorBlock
                || level instanceof ServerLevel server
                && server.getGameRules().get(ConductivityMod.PISTON_BLOCK_ENTITIES);
        if (!allowed) return;
        BlockPos source = self.getBlockPos().relative(self.isExtending()
                ? self.getDirection().getOpposite() : self.getDirection());
        BlockEntity original = level.getBlockEntity(source);
        if (original == null || original instanceof PistonMovingBlockEntity) return;
        CompoundTag tag = original.saveWithFullMetadata(level.registryAccess());
        tag.remove("x");
        tag.remove("y");
        tag.remove("z");
        conductivity$savedBlockEntity = tag;
    }

    @Inject(method = "finalTick", at = @At("RETURN"))
    private void conductivity$restoreAfterFinalTick(CallbackInfo ci) {
        conductivity$restore();
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private static void conductivity$restoreAfterTick(Level level, BlockPos pos, BlockState state,
                                                       PistonMovingBlockEntity blockEntity, CallbackInfo ci) {
        if (level.getBlockState(pos).getBlock() != Blocks.MOVING_PISTON) {
            ((PistonMovingBlockEntityAccess) blockEntity).conductivity$restore();
        }
    }

    @Override
    @Unique
    public void conductivity$restore() {
        Level level = ((PistonMovingBlockEntity) (Object) this).getLevel();
        if (level == null || level.isClientSide() || conductivity$savedBlockEntity == null) return;
        PistonMovingBlockEntity self = (PistonMovingBlockEntity) (Object) this;
        BlockPos pos = self.getBlockPos();
        if (level.getBlockState(pos).getBlock() == Blocks.MOVING_PISTON) return;
        CompoundTag tag = conductivity$savedBlockEntity.copy();
        BlockEntity restored = BlockEntity.loadStatic(pos, level.getBlockState(pos), tag, level.registryAccess());
        if (restored != null) {
            level.removeBlockEntity(pos);
            level.setBlockEntity(restored);
        }
        conductivity$savedBlockEntity = null;
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void conductivity$saveBlockEntity(ValueOutput output, CallbackInfo ci) {
        if (conductivity$savedBlockEntity != null) {
            output.store("ConductivityBlockEntity", CompoundTag.CODEC, conductivity$savedBlockEntity);
        }
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void conductivity$loadBlockEntity(ValueInput input, CallbackInfo ci) {
        input.read("ConductivityBlockEntity", CompoundTag.CODEC)
                .ifPresent(tag -> conductivity$savedBlockEntity = tag);
    }
}
