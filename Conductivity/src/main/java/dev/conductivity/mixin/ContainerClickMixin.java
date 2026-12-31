package dev.conductivity.mixin;

import dev.conductivity.ConductivityMod;
import dev.conductivity.SwordMenuPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ContainerClickMixin {
    @Shadow
    public ServerPlayer player;

    @Inject(method = "handleContainerClick", at = @At("HEAD"), cancellable = true)
    private void conductivity$openSwordMenu(ServerboundContainerClickPacket packet, CallbackInfo ci) {
        if (player.containerMenu != player.inventoryMenu || packet.containerId() != InventoryMenu.CONTAINER_ID
                || packet.buttonNum() != 1 || packet.slotNum() < 0
                || packet.slotNum() >= player.inventoryMenu.slots.size()) return;
        Slot slot = player.inventoryMenu.getSlot(packet.slotNum());
        if (slot.container != player.getInventory()) return;
        ItemStack stack = slot.getItem();
        if (!stack.is(ConductivityMod.MECHANICAL_SWORD)) return;
        int inventorySlot = slot.index;
        player.openMenu(new SimpleMenuProvider((id, inventory, ignored) ->
                new dev.conductivity.SwordMenu(id, inventory, inventorySlot),
                Component.translatable("item.conductivity.mechanical_sword")));
        if (player.containerMenu instanceof dev.conductivity.SwordMenu menu) {
            ServerPlayNetworking.send(player, new SwordMenuPayload(menu.containerId, inventorySlot,
                    menu.getItems(), menu.getCarried()));
        }
        ci.cancel();
    }
}
