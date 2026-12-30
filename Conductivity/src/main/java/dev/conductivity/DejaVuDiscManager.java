package dev.conductivity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class DejaVuDiscManager {
    public static final long RECORD_TICKS = 2400;
    private static final int MAX_RECORDS = 512;
    private static final Map<JukeboxBlockEntity, Playback> PLAYBACKS = new HashMap<>();
    private static final Map<ActformatorKey, Integer> ACTFORMATOR_INDICES = new HashMap<>();

    private record ActformatorKey(ResourceKey<Level> dimension, BlockPos pos) {
    }

    private DejaVuDiscManager() {
    }

    public record RecordedSound(String sound, String source, float volume, float pitch, long time) {
    }

    private static final class Playback {
        private final JukeboxBlockEntity jukebox;
        private ItemStack disc;
        private long startedAt;
        private int next;

        private Playback(JukeboxBlockEntity jukebox, ItemStack disc, long startedAt) {
            this.jukebox = jukebox;
            this.disc = disc.copy();
            this.startedAt = startedAt;
        }
    }

    public static void record(ServerPlayer player, RecordedSoundPayload payload) {
        if (!DejaVuDiscItem.hasInInventory(player)) return;
        long now = player.level().getGameTime();
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.is(ConductivityMod.DEJA_VU_DISC)) continue;
            List<RecordedSound> sounds = new ArrayList<>(read(stack));
            sounds.removeIf(sound -> sound.time() < now - RECORD_TICKS);
            sounds.add(new RecordedSound(payload.sound(), payload.source(), payload.volume(), payload.pitch(), now));
            if (sounds.size() > MAX_RECORDS) sounds.removeFirst();
            write(stack, sounds);
        }
        player.containerMenu.broadcastChanges();
    }

    public static void start(JukeboxBlockEntity jukebox) {
        Level level = jukebox.getLevel();
        if (level == null || level.isClientSide()) return;
        ItemStack stack = jukebox.getTheItem();
        if (stack == null || !stack.is(ConductivityMod.DEJA_VU_DISC)) {
            stop(jukebox);
            return;
        }
        PLAYBACKS.put(jukebox, new Playback(jukebox, stack, level.getGameTime()));
    }

    public static void stop(JukeboxBlockEntity jukebox) {
        PLAYBACKS.remove(jukebox);
    }

    public static void tick(MinecraftServer server) {
        for (Playback playback : List.copyOf(PLAYBACKS.values())) {
            JukeboxBlockEntity jukebox = playback.jukebox;
            Level level = jukebox.getLevel();
            ItemStack current = jukebox.getTheItem();
            if (level == null || current == null || !current.is(ConductivityMod.DEJA_VU_DISC)) {
                PLAYBACKS.remove(jukebox);
                continue;
            }
            long now = level.getGameTime();
            if (!ItemStack.isSameItemSameComponents(current, playback.disc)) {
                playback.disc = current.copy();
                playback.startedAt = now;
                playback.next = 0;
            }
            List<RecordedSound> sounds = read(current);
            while (playback.next < sounds.size()) {
                RecordedSound sound = sounds.get(playback.next);
                long offset = Math.max(0, sound.time() - (playback.startedAt - RECORD_TICKS));
                if (now - playback.startedAt < offset) break;
                play(level, jukebox.getBlockPos(), sound);
                playback.next++;
            }
        }
    }

    public static boolean playNext(Level level, BlockPos pos, ItemStack stack) {
        long now = level.getGameTime();
        List<RecordedSound> sounds = read(stack).stream()
                .filter(sound -> sound.time() >= now - RECORD_TICKS).toList();
        if (sounds.isEmpty()) return false;
        ActformatorKey key = new ActformatorKey(level.dimension(), pos);
        int index = ACTFORMATOR_INDICES.getOrDefault(key, 0) % sounds.size();
        play(level, pos, sounds.get(index));
        ACTFORMATOR_INDICES.put(key, (index + 1) % sounds.size());
        return true;
    }

    private static void play(Level level, BlockPos pos, RecordedSound sound) {
        Identifier identifier = Identifier.tryParse(sound.sound());
        if (identifier == null) return;
        SoundEvent event = BuiltInRegistries.SOUND_EVENT.getValue(identifier);
        if (event == null) return;
        SoundSource source;
        try {
            source = SoundSource.valueOf(sound.source());
        } catch (IllegalArgumentException exception) {
            source = SoundSource.BLOCKS;
        }
        level.playSound(null, pos, event, source, sound.volume(), sound.pitch());
    }

    private static List<RecordedSound> read(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return List.of();
        List<RecordedSound> result = new ArrayList<>();
        for (Tag tag : data.copyTag().getListOrEmpty("RecordedSounds")) {
            if (!(tag instanceof CompoundTag compound)) continue;
            result.add(new RecordedSound(compound.getStringOr("Sound", ""),
                    compound.getStringOr("Source", SoundSource.BLOCKS.name()),
                    compound.getFloatOr("Volume", 1.0f), compound.getFloatOr("Pitch", 1.0f),
                    compound.getLongOr("Time", 0L)));
        }
        return result;
    }

    private static void write(ItemStack stack, List<RecordedSound> sounds) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            ListTag list = new ListTag();
            for (RecordedSound sound : sounds) {
                CompoundTag compound = new CompoundTag();
                compound.putString("Sound", sound.sound());
                compound.putString("Source", sound.source());
                compound.putFloat("Volume", sound.volume());
                compound.putFloat("Pitch", sound.pitch());
                compound.putLong("Time", sound.time());
                list.add(compound);
            }
            tag.put("RecordedSounds", list);
        });
    }
}
