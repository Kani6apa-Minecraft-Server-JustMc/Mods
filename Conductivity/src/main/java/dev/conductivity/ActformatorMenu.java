package dev.conductivity;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ActformatorMenu extends AbstractContainerMenu {
    public static final int CENTER_SLOT = 4;
    public static final int MODULE_SLOT = 0;
    private final Container container;
    private final boolean breaker;
    private final boolean sound;

    public ActformatorMenu(int containerId, Inventory inventory, Container container, boolean breaker, boolean sound) {
        super(MenuType.GENERIC_3x3, containerId);
        this.container = container;
        this.breaker = breaker;
        this.sound = sound;
        for (int i = 0; i < 9; i++) {
            final int index = i;
            addSlot(new Slot(container, i, 62 + (i % 3) * 18, 17 + (i / 3) * 18) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    if (stack.is(ConductivityMod.SWORD_MODULE)) return false;
                    if (index == MODULE_SLOT && (breaker || sound)) {
                        return breaker ? stack.is(ConductivityMod.BREAKER_MODULE)
                                : stack.is(ConductivityMod.SOUND_EFFECT_MODULE);
                    }
                    return !breaker || index == CENTER_SLOT;
                }

                @Override
                public boolean mayPickup(Player player) {
                    return !breaker || index == MODULE_SLOT || index == CENTER_SLOT;
                }

                @Override
                public boolean allowModification(Player player) {
                    return mayPickup(player);
                }
            });
        }
        addStandardInventorySlots(inventory, 8, 84);
    }

    public boolean isBreaker() {
        return breaker;
    }

    public boolean isSound() {
        return sound;
    }

    public boolean isLocked(int index) {
        return breaker && index != MODULE_SLOT && index != CENTER_SLOT;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = getSlot(index);
        if (!slot.hasItem() || isLocked(index)) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        if (stack.is(ConductivityMod.SWORD_MODULE)) return ItemStack.EMPTY;
        ItemStack result = stack.copy();
        if (index < 9) {
            if (!moveItemStackTo(stack, 9, 45, true)) return ItemStack.EMPTY;
        } else if (stack.is(ConductivityMod.BREAKER_MODULE) || stack.is(ConductivityMod.SOUND_EFFECT_MODULE)) {
            boolean allowed = breaker ? stack.is(ConductivityMod.BREAKER_MODULE)
                    : sound ? stack.is(ConductivityMod.SOUND_EFFECT_MODULE) : true;
            if (!allowed || !moveItemStackTo(stack, MODULE_SLOT, MODULE_SLOT + 1, false)) return ItemStack.EMPTY;
        } else if (breaker) {
            if (!moveItemStackTo(stack, CENTER_SLOT, CENTER_SLOT + 1, false)) return ItemStack.EMPTY;
        } else if (sound) {
            if (!moveItemStackTo(stack, 1, 9, false)) return ItemStack.EMPTY;
        } else {
            if (!moveItemStackTo(stack, 0, 9, false)) return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        if (stack.getCount() == result.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return result;
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        container.stopOpen(player);
    }
}
