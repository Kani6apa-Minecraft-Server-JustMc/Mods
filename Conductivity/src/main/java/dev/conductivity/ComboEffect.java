package dev.conductivity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class ComboEffect extends MobEffect {
    public ComboEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xF2C14E);
    }

    @Override
    public void onMobHurt(ServerLevel level, LivingEntity target, int amplifier, DamageSource source, float amount) {
        if (target.damageCooldownTime > 0) target.damageCooldownTime = Math.max(1, target.damageCooldownTime / 2);
    }
}
