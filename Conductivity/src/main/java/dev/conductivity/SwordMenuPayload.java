package dev.conductivity;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public record SwordMenuPayload(int containerId, int swordSlot, List<ItemStack> items, ItemStack carried)
        implements CustomPacketPayload {
    public static final Type<SwordMenuPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(ConductivityMod.MOD_ID, "sword_menu"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SwordMenuPayload> CODEC = StreamCodec.of(
            SwordMenuPayload::write, SwordMenuPayload::new);

    private SwordMenuPayload(RegistryFriendlyByteBuf buf) {
        this(buf.readVarInt(), buf.readVarInt(), ItemStack.OPTIONAL_LIST_STREAM_CODEC.decode(buf),
                ItemStack.OPTIONAL_STREAM_CODEC.decode(buf));
    }


    private static void write(RegistryFriendlyByteBuf buf, SwordMenuPayload payload) {
        buf.writeVarInt(payload.containerId);
        buf.writeVarInt(payload.swordSlot);
        ItemStack.OPTIONAL_LIST_STREAM_CODEC.encode(buf, payload.items);
        ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, payload.carried);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
