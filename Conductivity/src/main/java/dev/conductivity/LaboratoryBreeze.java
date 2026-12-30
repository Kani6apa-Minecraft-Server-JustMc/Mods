package dev.conductivity;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Prediction;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.function.Consumer;

public class LaboratoryBreeze extends Breeze {
    public LaboratoryBreeze(EntityType<? extends LaboratoryBreeze> type, Level level) {
        super(type, level);
    }

    @Override
    protected int getBaseExperienceReward(ServerLevel level) {
        return 0;
    }

    @Override
    public boolean shouldDropExperience() {
        return false;
    }

    @Override
    public ItemEntity drop(ItemStack stack, boolean around, Prediction prediction) {
        return null;
    }

    @Override
    public void dropFromLootTable(ServerLevel level, DamageSource source, boolean recentHit,
                                  ResourceKey<LootTable> lootTable) {
    }

    @Override
    public void dropFromLootTable(ServerLevel level, DamageSource source, boolean recentHit,
                                  ResourceKey<LootTable> lootTable, Consumer<ItemStack> consumer) {
    }
}
