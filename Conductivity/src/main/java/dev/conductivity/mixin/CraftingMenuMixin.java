package dev.conductivity.mixin;

import dev.conductivity.RecipeTemplateManager;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CraftingMenu.class)
public abstract class CraftingMenuMixin {
    @Shadow
    @Final
    private Player player;

    @Shadow
    public abstract Slot getResultSlot();

    @Inject(method = "slotChangedCraftingGrid", at = @At("HEAD"), cancellable = true)
    private static void conductivity$lockRecipeBookRecipe(AbstractContainerMenu menu, ServerLevel level,
                                                          Player player, CraftingContainer craftSlots,
                                                          ResultContainer resultSlots,
                                                          RecipeHolder<CraftingRecipe> recipe, CallbackInfo ci) {
        if (!(player instanceof ServerPlayer serverPlayer) || recipe == null
                || RecipeTemplateManager.isRecipeAllowed(serverPlayer, recipe.id())) return;
        resultSlots.setItem(0, ItemStack.EMPTY);
        serverPlayer.connection.send(new ClientboundContainerSetSlotPacket(menu.containerId,
                menu.incrementStateId(), 0, ItemStack.EMPTY));
        ci.cancel();
    }

    @Inject(method = "slotsChanged", at = @At("TAIL"))
    private void conductivity$lockUnknownRecipe(Container container, CallbackInfo ci) {
        conductivity$clearLockedResult();
    }

    @Inject(method = "finishPlacingRecipe", at = @At("TAIL"))
    private void conductivity$lockPlacedRecipe(ServerLevel level, RecipeHolder<CraftingRecipe> recipe,
                                               CallbackInfo ci) {
        conductivity$clearLockedResult();
    }

    private void conductivity$clearLockedResult() {
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        ItemStack result = getResultSlot().getItem();
        if (result.isEmpty() || RecipeTemplateManager.isCraftAllowed(serverPlayer, result)) return;
        getResultSlot().set(ItemStack.EMPTY);
        serverPlayer.connection.send(new ClientboundContainerSetSlotPacket(
                ((CraftingMenu) (Object) this).containerId, ((CraftingMenu) (Object) this).incrementStateId(),
                0, ItemStack.EMPTY));
    }
}
