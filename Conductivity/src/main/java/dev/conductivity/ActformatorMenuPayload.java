package dev.conductivity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public record ActformatorMenuPayload(int containerId, BlockPos pos, boolean breaker, boolean sound,
                                    List<ItemStack> items, ItemStack carried) implements CustomPacketPayload {
    public static final Type<ActformatorMenuPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(ConductivityMod.MOD_ID, "actformator_menu"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ActformatorMenuPayload> CODEC = StreamCodec.of(
            ActformatorMenuPayload::write, ActformatorMenuPayload::new);

    private ActformatorMenuPayload(RegistryFriendlyByteBuf buf) {
        this(buf.readVarInt(), BlockPos.of(buf.readLong()), buf.readBoolean(), buf.readBoolean(),
                ItemStack.OPTIONAL_LIST_STREAM_CODEC.decode(buf), ItemStack.OPTIONAL_STREAM_CODEC.decode(buf));
    }

    private static void write(RegistryFriendlyByteBuf buf, ActformatorMenuPayload payload) {
        buf.writeVarInt(payload.containerId);
        buf.writeLong(payload.pos.asLong());
        buf.writeBoolean(payload.breaker);
        buf.writeBoolean(payload.sound);
        ItemStack.OPTIONAL_LIST_STREAM_CODEC.encode(buf, payload.items);
        ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, payload.carried);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
