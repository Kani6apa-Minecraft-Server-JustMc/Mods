package dev.conductivity.mixin;

import dev.conductivity.MechanicalSwordItem;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Inject(method = "isEnchantable", at = @At("HEAD"), cancellable = true)
    private void conductivity$notEnchantable(CallbackInfoReturnable<Boolean> cir) {
        if (((ItemStack) (Object) this).getItem() instanceof MechanicalSwordItem) cir.setReturnValue(false);
    }

    @Inject(method = "enchant", at = @At("HEAD"), cancellable = true)
    private void conductivity$noEnchant(Holder<Enchantment> enchantment, int level, CallbackInfo ci) {
        if (((ItemStack) (Object) this).getItem() instanceof MechanicalSwordItem) ci.cancel();
    }
}
