package dev.conductivity;

import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class StickyEffect extends MobEffect {
    public StickyEffect() {
        super(MobEffectCategory.NEUTRAL, 0xC49A6C);
        addAttributeModifier(Attributes.MOVEMENT_SPEED,
                Identifier.fromNamespaceAndPath(ConductivityMod.MOD_ID, "sticky_speed"),
                -0.08, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }
}
