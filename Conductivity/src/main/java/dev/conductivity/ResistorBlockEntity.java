package dev.conductivity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class ResistorBlockEntity extends BlockEntity {
    private int overloadTicks;

    public ResistorBlockEntity(BlockPos pos, BlockState state) {
        super(ConductivityMod.RESISTOR_ENTITY_TYPE, pos, state);
    }

    public int getOverloadTicks() {
        return overloadTicks;
    }

    public void setOverloadTicks(int overloadTicks) {
        if (this.overloadTicks == overloadTicks) return;
        this.overloadTicks = overloadTicks;
        setChanged();
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        overloadTicks = input.getIntOr("OverloadTicks", 0);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("OverloadTicks", overloadTicks);
    }
}
