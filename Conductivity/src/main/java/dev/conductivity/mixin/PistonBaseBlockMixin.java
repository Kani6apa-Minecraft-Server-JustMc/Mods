package dev.conductivity.mixin;

import dev.conductivity.ActformatorBlock;
import dev.conductivity.ConductivityMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PistonBaseBlock.class)
public abstract class PistonBaseBlockMixin {
    @Inject(method = "isPushable", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;hasBlockEntity()Z"), cancellable = true)
    private static void conductivity$allowBlockEntities(BlockState state, Level level, BlockPos pos, Direction direction,
                                                        boolean pushOnly, Direction pistonDirection,
                                                        CallbackInfoReturnable<Boolean> cir) {
        if (state.getBlock() instanceof ActformatorBlock) {
            cir.setReturnValue(true);
            return;
        }
        if (level instanceof ServerLevel server && server.getGameRules().get(ConductivityMod.PISTON_BLOCK_ENTITIES)) {
            cir.setReturnValue(true);
        }
    }
}
