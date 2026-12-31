package dev.conductivity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public record AnalysisPayload(String kind, CompoundTag blockState, UUID entityId, Component title,
                              List<Component> lines, int descriptionLine, boolean descriptionMissing)
        implements CustomPacketPayload {
    public static final Type<AnalysisPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath("conductivity", "analyzer"));
    public static final StreamCodec<RegistryFriendlyByteBuf, AnalysisPayload> CODEC = StreamCodec.of(
            (buf, payload) -> payload.write(buf), AnalysisPayload::new);

    public AnalysisPayload(RegistryFriendlyByteBuf buf) {
        this(buf.readUtf(), buf.readBoolean() ? buf.readNbt() : null,
                buf.readBoolean() ? buf.readUUID() : null,
                ComponentSerialization.STREAM_CODEC.decode(buf), readLines(buf), buf.readVarInt(), buf.readBoolean());
    }

    private static List<Component> readLines(RegistryFriendlyByteBuf buf) {
        int count = buf.readVarInt();
        List<Component> lines = new ArrayList<>(count);
        for (int i = 0; i < count; i++) lines.add(ComponentSerialization.STREAM_CODEC.decode(buf));
        return lines;
    }

    private void write(RegistryFriendlyByteBuf buf) {
        buf.writeUtf(kind);
        buf.writeBoolean(blockState != null);
        if (blockState != null) buf.writeNbt(blockState);
        buf.writeBoolean(entityId != null);
        if (entityId != null) buf.writeUUID(entityId);
        ComponentSerialization.STREAM_CODEC.encode(buf, title);
        buf.writeVarInt(lines.size());
        for (Component line : lines) ComponentSerialization.STREAM_CODEC.encode(buf, line);
        buf.writeVarInt(descriptionLine);
        buf.writeBoolean(descriptionMissing);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
