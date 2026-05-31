package com.yukami.cobblemonitemswitcher.net.payload;

import com.yukami.cobblemonitemswitcher.CobblemonQuickItemSwitcher;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.UUID;

public record PcSwapHeldItemPayload(UUID pokemonId, int box, int slot) implements CustomPayload {
	public static final Id<PcSwapHeldItemPayload> TYPE = new Id<>(Identifier.of(CobblemonQuickItemSwitcher.MOD_ID, "pc_swap_held_item"));
	public static final PacketCodec<PacketByteBuf, PcSwapHeldItemPayload> CODEC = CustomPayload.codecOf(PcSwapHeldItemPayload::write, PcSwapHeldItemPayload::new);

	private PcSwapHeldItemPayload(PacketByteBuf buffer) {
		this(buffer.readUuid(), buffer.readVarInt(), buffer.readVarInt());
	}

	private void write(PacketByteBuf buffer) {
		buffer.writeUuid(pokemonId);
		buffer.writeVarInt(box);
		buffer.writeVarInt(slot);
	}

	@Override
	public Id<? extends CustomPayload> getId() {
		return TYPE;
	}
}
