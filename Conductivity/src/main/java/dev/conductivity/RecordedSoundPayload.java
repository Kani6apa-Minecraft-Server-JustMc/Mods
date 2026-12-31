package dev.conductivity;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record RecordedSoundPayload(String sound, String source, float volume, float pitch)
        implements CustomPacketPayload {
    public static final Type<RecordedSoundPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath("conductivity", "recorded_sound"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RecordedSoundPayload> CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeUtf(payload.sound());
                buf.writeUtf(payload.source());
                buf.writeFloat(payload.volume());
                buf.writeFloat(payload.pitch());
            }, RecordedSoundPayload::new);

    public RecordedSoundPayload(RegistryFriendlyByteBuf buf) {
        this(buf.readUtf(), buf.readUtf(), buf.readFloat(), buf.readFloat());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
