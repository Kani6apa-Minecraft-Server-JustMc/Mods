package dev.conductivity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.resources.ResourceKey;

public class ActformatorBlockEntity extends DispenserBlockEntity {
    private int breakerProgress;
    private int breakerRequired;
    private long breakerTarget;
    private boolean breakerActive;

    public ActformatorBlockEntity(BlockPos pos, BlockState state) {
        super(ConductivityMod.ACTFORMATOR_ENTITY_TYPE, pos, state);
    }

    public ActformatorBlockEntity(net.minecraft.world.level.block.entity.BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public boolean hasBreakerModule() {
        return getBlockState().hasProperty(ActformatorBlock.BREAKER_MODULE)
                && getBlockState().getValue(ActformatorBlock.BREAKER_MODULE);
    }

    public boolean hasSoundModule() {
        return getBlockState().hasProperty(ActformatorBlock.SOUND_MODULE)
                && getBlockState().getValue(ActformatorBlock.SOUND_MODULE);
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new ActformatorMenu(containerId, inventory, this, hasBreakerModule(), hasSoundModule());
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        super.setItem(slot, stack);
        if (slot == ActformatorMenu.MODULE_SLOT) updateModuleProperties(stack);
        if (slot == ActformatorMenu.CENTER_SLOT && breakerActive) {
            breakerActive = false;
            breakerProgress = 0;
            breakerRequired = 0;
        }
    }

    private void updateModuleProperties(ItemStack stack) {
        if (level == null || level.isClientSide() || !getBlockState().hasProperty(ActformatorBlock.BREAKER_MODULE)) return;
        boolean breaker = stack.is(ConductivityMod.BREAKER_MODULE);
        boolean sound = stack.is(ConductivityMod.SOUND_EFFECT_MODULE);
        BlockState state = getBlockState();
        if (state.getValue(ActformatorBlock.BREAKER_MODULE) != breaker
                || state.getValue(ActformatorBlock.SOUND_MODULE) != sound) {
            level.setBlock(worldPosition, state.setValue(ActformatorBlock.BREAKER_MODULE, breaker)
                    .setValue(ActformatorBlock.SOUND_MODULE, sound), Block.UPDATE_ALL);
        }
    }

    public int getRandomSoundSlot(net.minecraft.util.RandomSource random) {
        int selected = -1;
        int count = 0;
        for (int slot = 1; slot < getContainerSize(); slot++) {
            if (getItem(slot).isEmpty()) continue;
            count++;
            if (random.nextInt(count) == 0) selected = slot;
        }
        return selected;
    }

    public void breakAhead(ServerLevel level, BlockState state) {
        if (!hasBreakerModule()) return;
        ItemStack tool = getItem(ActformatorMenu.CENTER_SLOT);
        if (tool.isEmpty()) return;
        Direction facing = state.getValue(DispenserBlock.FACING);
        BlockPos target = worldPosition.relative(facing);
        if (breakerTarget != target.asLong()) {
            clearCracks();
            breakerProgress = 0;
            breakerRequired = 0;
            breakerTarget = target.asLong();
        }
        BlockState targetState = level.getBlockState(target);
        if (targetState.isAir() || targetState.getDestroySpeed(level, target) < 0) {
            breakerActive = false;
            return;
        }
        if (!breakerActive) {
            breakerRequired = requiredTicks(level, tool, targetState);
            damageTool(level, tool);
            if (tool.isEmpty() || tool.isBroken()) {
                setItem(ActformatorMenu.CENTER_SLOT, ItemStack.EMPTY);
                breakerActive = false;
                return;
            }
            breakerActive = true;
        }
        setChanged();
    }

    public void tick(ServerLevel level, BlockPos pos, BlockState state) {
        if (!breakerActive || !hasBreakerModule()) return;
        if (!level.hasNeighborSignal(pos) && !level.hasNeighborSignal(pos.above())) {
            breakerActive = false;
            setChanged();
            return;
        }
        ItemStack tool = getItem(ActformatorMenu.CENTER_SLOT);
        if (tool.isEmpty()) {
            breakerActive = false;
            return;
        }
        Direction facing = state.getValue(DispenserBlock.FACING);
        BlockPos target = pos.relative(facing);
        if (breakerTarget != target.asLong()) {
            breakerActive = false;
            return;
        }
        BlockState targetState = level.getBlockState(target);
        if (targetState.isAir() || targetState.getDestroySpeed(level, target) < 0) {
            breakerActive = false;
            clearCracks();
            return;
        }
        if (breakerRequired <= 0) breakerRequired = requiredTicks(level, tool, targetState);
        breakerProgress++;
        int stage = Math.min(9, breakerProgress * 10 / breakerRequired);
        level.destroyBlockProgress(1, target, stage);
        if (breakerProgress >= breakerRequired) finishBreaking(level, target, targetState, tool);
        setChanged();
    }

    private int requiredTicks(ServerLevel level, ItemStack tool, BlockState targetState) {
        int efficiency = enchantmentLevel(level, tool, Enchantments.EFFICIENCY);
        float speedFactor = Math.max(1.0f, tool.getDestroySpeed(targetState) / 4.0f);
        return Math.max(1, Math.round(7.0f / speedFactor) - efficiency);
    }

    private int enchantmentLevel(ServerLevel level, ItemStack stack, ResourceKey<Enchantment> enchantment) {
        return level.holderLookup(Registries.ENCHANTMENT).get(enchantment)
                .map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, stack)).orElse(0);
    }

    private void damageTool(ServerLevel level, ItemStack tool) {
        int efficiency = enchantmentLevel(level, tool, Enchantments.EFFICIENCY);
        if (efficiency > 0 && level.getRandom().nextInt(efficiency + 1) > 0) return;
        tool.hurtAndBreak(1, level, null, broken -> {
            setItem(ActformatorMenu.CENTER_SLOT, ItemStack.EMPTY);
            breakerActive = false;
        });
    }

    private void finishBreaking(ServerLevel level, BlockPos target, BlockState targetState, ItemStack tool) {
        var drops = Block.getDrops(targetState, level, target, level.getBlockEntity(target), null, tool);
        for (ItemStack drop : drops) Block.popResource(level, target, drop);
        level.destroyBlockProgress(-1, target, -1);
        level.removeBlock(target, false);
        level.levelEvent(2001, target, Block.getId(targetState));
        breakerActive = false;
        breakerProgress = 0;
        breakerRequired = 0;
        breakerTarget = 0L;
    }

    private void clearCracks() {
        if (level instanceof ServerLevel server && breakerTarget != 0L) {
            server.destroyBlockProgress(-1, BlockPos.of(breakerTarget), -1);
        }
    }

    @Override
    protected void loadAdditional(net.minecraft.world.level.storage.ValueInput input) {
        super.loadAdditional(input);
        breakerProgress = input.getIntOr("BreakerProgress", 0);
        breakerRequired = input.getIntOr("BreakerRequired", 0);
        breakerTarget = input.getLongOr("BreakerTarget", 0L);
        breakerActive = input.getBooleanOr("BreakerActive", false);
    }

    @Override
    protected void saveAdditional(net.minecraft.world.level.storage.ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("BreakerProgress", breakerProgress);
        output.putInt("BreakerRequired", breakerRequired);
        output.putLong("BreakerTarget", breakerTarget);
        output.putBoolean("BreakerActive", breakerActive);
    }
}
