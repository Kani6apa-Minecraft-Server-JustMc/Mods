package dev.conductivity.mixin;

import dev.conductivity.ConductivityMod;
import dev.conductivity.DejaVuDiscManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.storage.ValueInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(JukeboxBlockEntity.class)
public abstract class JukeboxBlockEntityMixin {
    @Inject(method = "setTheItem", at = @At("TAIL"))
    private void conductivity$startDisc(ItemStack stack, CallbackInfo ci) {
        JukeboxBlockEntity jukebox = (JukeboxBlockEntity) (Object) this;
        if (stack.is(ConductivityMod.DEJA_VU_DISC)) DejaVuDiscManager.start(jukebox);
        else DejaVuDiscManager.stop(jukebox);
    }

    @Inject(method = "setSongItemWithoutPlaying", at = @At("TAIL"))
    private void conductivity$resumeDisc(ItemStack stack, CallbackInfo ci) {
        JukeboxBlockEntity jukebox = (JukeboxBlockEntity) (Object) this;
        if (stack.is(ConductivityMod.DEJA_VU_DISC)) DejaVuDiscManager.start(jukebox);
        else DejaVuDiscManager.stop(jukebox);
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void conductivity$resumeLoadedDisc(ValueInput input, CallbackInfo ci) {
        JukeboxBlockEntity jukebox = (JukeboxBlockEntity) (Object) this;
        ItemStack stack = jukebox.getTheItem();
        if (stack.is(ConductivityMod.DEJA_VU_DISC)) DejaVuDiscManager.start(jukebox);
        else DejaVuDiscManager.stop(jukebox);
    }

    @Inject(method = "setRemoved", at = @At("HEAD"))
    private void conductivity$stopDisc(CallbackInfo ci) {
        DejaVuDiscManager.stop((JukeboxBlockEntity) (Object) this);
    }
}
