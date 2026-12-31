package dev.conductivity;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class ActformatorScreen extends AbstractContainerScreen<ActformatorMenu> {
    public ActformatorScreen(ActformatorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 166);
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
    }

    @Override
    protected void extractSlot(GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY) {
        if (menu.isLocked(slot.index)) {
            int x = this.leftPos + slot.x - 1;
            int y = this.topPos + slot.y - 1;
            graphics.fill(x, y, x + 18, y + 18, 0xAA101010);
            graphics.fill(x + 3, y + 3, x + 15, y + 4, 0xFF777777);
            graphics.fill(x + 3, y + 14, x + 15, y + 15, 0xFF777777);
            graphics.fill(x + 3, y + 3, x + 4, y + 15, 0xFF777777);
            graphics.fill(x + 14, y + 3, x + 15, y + 15, 0xFF777777);
            if (mouseX >= x && mouseX < x + 18 && mouseY >= y && mouseY < y + 18) {
                graphics.setTooltipForNextFrame(Component.translatable("message.conductivity.slot_locked"), mouseX, mouseY);
            }
            return;
        }
        super.extractSlot(graphics, slot, mouseX, mouseY);
    }
}
