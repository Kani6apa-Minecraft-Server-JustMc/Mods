package dev.conductivity;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public class DejaVuDiscItem extends Item {
    public DejaVuDiscItem(Properties properties) {
        super(properties);
    }

    public static boolean hasInInventory(Player player) {
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (inventory.getItem(i).is(ConductivityMod.DEJA_VU_DISC)) return true;
        }
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        tooltip.accept(Component.translatable("item.conductivity.deja_vu_disc.description"));
        tooltip.accept(Component.translatable("item.conductivity.deja_vu_disc.recording"));
    }
}
