package com.yukami.cobblemonitemswitcher.net.payload;

import com.yukami.cobblemonitemswitcher.CobblemonQuickItemSwitcher;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record PcInventoryClickPayload(int slotIndex, int button) implements CustomPayload {
	public static final Id<PcInventoryClickPayload> TYPE = new Id<>(Identifier.of(CobblemonQuickItemSwitcher.MOD_ID, "pc_inventory_click"));
	public static final PacketCodec<PacketByteBuf, PcInventoryClickPayload> CODEC = CustomPayload.codecOf(PcInventoryClickPayload::write, PcInventoryClickPayload::new);

	private PcInventoryClickPayload(PacketByteBuf buffer) {
		this(buffer.readVarInt(), buffer.readVarInt());
	}

	private void write(PacketByteBuf buffer) {
		buffer.writeVarInt(slotIndex);
		buffer.writeVarInt(button);
	}

	@Override
	public Id<? extends CustomPayload> getId() {
		return TYPE;
	}
}
