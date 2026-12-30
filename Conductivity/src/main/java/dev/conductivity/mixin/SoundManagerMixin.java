package dev.conductivity.mixin;

import dev.conductivity.ConductivityMod;
import dev.conductivity.DejaVuDiscItem;
import dev.conductivity.RecordedSoundPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SoundManager.class)
public abstract class SoundManagerMixin {
    @Inject(method = "play", at = @At("HEAD"))
    private void conductivity$recordSound(SoundInstance sound,
                                          CallbackInfoReturnable<SoundEngine.PlayResult> cir) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || sound.getSource() == SoundSource.MUSIC) return;
        if (sound.getIdentifier() == null || sound.getIdentifier().equals(ConductivityMod.DEJA_VU_SOUND.location())) return;
        if (!DejaVuDiscItem.hasInInventory(minecraft.player)) return;
        ClientPlayNetworking.send(new RecordedSoundPayload(sound.getIdentifier().toString(),
                sound.getSource().name(), sound.getVolume(), sound.getPitch()));
    }
}
