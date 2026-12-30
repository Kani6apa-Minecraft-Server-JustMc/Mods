package dev.conductivity;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class SwordMenu extends AbstractContainerMenu {
    public static final int MODULE_SLOT = 0;
    private final SimpleContainer moduleContainer;
    private final Inventory inventory;
    private final int swordSlot;

    public SwordMenu(int containerId, Inventory inventory, int swordSlot) {
        super(MenuType.GENERIC_9x1, containerId);
        this.inventory = inventory;
        this.swordSlot = swordSlot;
        this.moduleContainer = new SimpleContainer(1) {
            @Override
            public void setChanged() {
                super.setChanged();
                updateSwordModule();
            }
        };
        String module = MechanicalSwordItem.getModule(getSword());
        if (!module.isEmpty()) {
            var identifier = net.minecraft.resources.Identifier.tryParse(module);
            var item = identifier == null ? null : BuiltInRegistries.ITEM.getValue(identifier);
            if (item == ConductivityMod.SWORD_MODULE) moduleContainer.setItem(0, new ItemStack(item));
        }
        addSlot(new Slot(moduleContainer, MODULE_SLOT, 80, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(ConductivityMod.SWORD_MODULE);
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        addStandardInventorySlots(inventory, 8, 84);
    }

    private void updateSwordModule() {
        ItemStack sword = getSword();
        if (!sword.is(ConductivityMod.MECHANICAL_SWORD)) return;
        ItemStack module = moduleContainer.getItem(0);
        MechanicalSwordItem.setModule(sword, module.isEmpty() ? ""
                : BuiltInRegistries.ITEM.getKey(module.getItem()).toString());
    }

    public ItemStack getSword() {
        return swordSlot >= 0 && swordSlot < inventory.getContainerSize()
                ? inventory.getItem(swordSlot) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = getSlot(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack result = stack.copy();
        if (index == MODULE_SLOT) {
            if (!moveItemStackTo(stack, 1, 37, true)) return ItemStack.EMPTY;
        } else if (stack.is(ConductivityMod.SWORD_MODULE)) {
            if (!moveItemStackTo(stack, MODULE_SLOT, MODULE_SLOT + 1, false)) return ItemStack.EMPTY;
        } else {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        if (stack.getCount() == result.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return result;
    }

    @Override
    public boolean stillValid(Player player) {
        return getSword().is(ConductivityMod.MECHANICAL_SWORD);
    }
}
