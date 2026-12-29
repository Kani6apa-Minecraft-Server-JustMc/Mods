package dev.conductivity;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class SoundEffectModule {
    private SoundEffectModule() {
    }

    public static SoundEvent soundOf(ItemStack stack) {
        Component customName = stack.get(DataComponents.CUSTOM_NAME);
        if (customName != null) {
            Identifier id = Identifier.tryParse(customName.getString());
            if (id != null) {
                SoundEvent custom = BuiltInRegistries.SOUND_EVENT.getValue(id);
                if (custom != null) return custom;
            }
        }

        Item item = stack.getItem();
        String id = BuiltInRegistries.ITEM.getKey(item).getPath();
        return switch (id) {
            case "bell" -> SoundEvents.BELL_BLOCK;
            case "note_block" -> SoundEvents.NOTE_BLOCK_BELL.value();
            case "cobblestone", "stone" -> SoundEvents.STONE_PLACE;
            case "glass" -> SoundEvents.GLASS_PLACE;
            case "honey_block" -> SoundEvents.HONEY_BLOCK_PLACE;
            case "slime_block" -> SoundEvents.SLIME_BLOCK_PLACE;
            case "iron_chestplate" -> SoundEvents.ARMOR_EQUIP_IRON.value();
            case "fishing_rod" -> SoundEvents.FISHING_BOBBER_RETRIEVE;
            case "bow" -> SoundEvents.ARROW_SHOOT;
            case "elytra" -> SoundEvents.ELYTRA_FLYING;
            case "rotten_flesh" -> SoundEvents.NOTE_BLOCK_IMITATE_ZOMBIE.value();
            case "music_disc_13" -> SoundEvents.MUSIC_DISC_13.value();
            case "music_disc_cat" -> SoundEvents.MUSIC_DISC_CAT.value();
            case "music_disc_blocks" -> SoundEvents.MUSIC_DISC_BLOCKS.value();
            case "music_disc_chirp" -> SoundEvents.MUSIC_DISC_CHIRP.value();
            case "music_disc_far" -> SoundEvents.MUSIC_DISC_FAR.value();
            case "music_disc_mall" -> SoundEvents.MUSIC_DISC_MALL.value();
            case "music_disc_mellohi" -> SoundEvents.MUSIC_DISC_MELLOHI.value();
            case "music_disc_stal" -> SoundEvents.MUSIC_DISC_STAL.value();
            case "music_disc_strad" -> SoundEvents.MUSIC_DISC_STRAD.value();
            case "music_disc_ward" -> SoundEvents.MUSIC_DISC_WARD.value();
            case "music_disc_11" -> SoundEvents.MUSIC_DISC_11.value();
            case "music_disc_wait" -> SoundEvents.MUSIC_DISC_WAIT.value();
            default -> item instanceof BlockItem blockItem
                    ? blockItem.getBlock().defaultBlockState().getSoundType().getPlaceSound()
                    : null;
        };
    }
}
