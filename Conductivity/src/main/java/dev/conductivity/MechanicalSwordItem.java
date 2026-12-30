package dev.conductivity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.List;
import java.util.function.Consumer;

public class MechanicalSwordItem extends Item {
    private static final String MODULE_TAG = "SwordModule";
    private static final String REDSTONE_TAG = "RedstoneLevel";

    public MechanicalSwordItem(Properties properties) {
        super(properties);
    }

    public static String getModule(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? "" : data.copyTag().getStringOr(MODULE_TAG, "");
    }

    public static void setModule(ItemStack stack, String module) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            if (module == null || module.isEmpty()) tag.remove(MODULE_TAG);
            else tag.putString(MODULE_TAG, module);
        });
        updateAttributes(stack);
    }

    private static void updateAttributes(ItemStack stack) {
        var modifiers = stack.get(DataComponents.ATTRIBUTE_MODIFIERS);
        if (modifiers == null) return;
        List<net.minecraft.world.item.component.ItemAttributeModifiers.Entry> entries = new java.util.ArrayList<>();
        for (var entry : modifiers.modifiers()) {
            if (!entry.modifier().id().equals(ConductivityMod.SWORD_MODULE_SPEED_ID)) entries.add(entry);
        }
        if (ConductivityMod.SWORD_MODULE_ID.equals(getModule(stack))) {
            entries.add(new net.minecraft.world.item.component.ItemAttributeModifiers.Entry(
                    net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED,
                    new net.minecraft.world.entity.ai.attributes.AttributeModifier(ConductivityMod.SWORD_MODULE_SPEED_ID,
                            1.6, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE),
                    net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND));
        }
        stack.set(DataComponents.ATTRIBUTE_MODIFIERS,
                new net.minecraft.world.item.component.ItemAttributeModifiers(entries));
    }

    @Override
    public float getAttackDamageBonus(Entity target, float damage, DamageSource source) {
        if (!(source.getEntity() instanceof LivingEntity attacker)) return 0.0f;
        float penalty = RedstoneUtils.damagePenalty(attacker.level(), attacker.blockPosition(), 4);
        return -penalty;
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (ConductivityMod.SWORD_MODULE_ID.equals(getModule(stack)) && target.level() instanceof ServerLevel) {
            target.addEffect(new MobEffectInstance(ConductivityMod.COMBO, 30), attacker);
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, EquipmentSlot slot) {
        int power = RedstoneUtils.nearbyPower(level, entity.blockPosition(), 4);
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            if (tag.getIntOr(REDSTONE_TAG, -1) != power) tag.putInt(REDSTONE_TAG, power);
        });
        var modelData = stack.get(DataComponents.CUSTOM_MODEL_DATA);
        Float currentValue = modelData == null ? null : modelData.getFloat(0);
        int current = currentValue == null ? -1 : currentValue.intValue();
        if (current != power) {
            stack.set(DataComponents.CUSTOM_MODEL_DATA, new net.minecraft.world.item.component.CustomModelData(
                    List.of((float) power), List.of(), List.of(), List.of()));
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        tooltip.accept(Component.translatable("item.conductivity.mechanical_sword.description")
                .withStyle(ChatFormatting.GRAY));
        String module = getModule(stack);
        if (!module.isEmpty()) {
            var identifier = net.minecraft.resources.Identifier.tryParse(module);
            var item = identifier == null ? null : net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(identifier);
            if (item != null) tooltip.accept(Component.translatable("item.conductivity.sword.module",
                    new ItemStack(item).getHoverName()).withStyle(ChatFormatting.GRAY));
        }
        tooltip.accept(Component.translatable("item.conductivity.mechanical_sword.redstone")
                .withStyle(ChatFormatting.DARK_RED));
    }

}
