package com.yukami.cobblemonitemswitcher.net.payload;

import com.yukami.cobblemonitemswitcher.CobblemonQuickItemSwitcher;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record PcReturnCursorPayload() implements CustomPayload {
	public static final PcReturnCursorPayload INSTANCE = new PcReturnCursorPayload();
	public static final Id<PcReturnCursorPayload> TYPE = new Id<>(Identifier.of(CobblemonQuickItemSwitcher.MOD_ID, "pc_return_cursor"));
	public static final PacketCodec<PacketByteBuf, PcReturnCursorPayload> CODEC = CustomPayload.codecOf(PcReturnCursorPayload::write, PcReturnCursorPayload::new);

	private PcReturnCursorPayload(PacketByteBuf buffer) {
		this();
	}

	private void write(PacketByteBuf buffer) {
	}

	@Override
	public Id<? extends CustomPayload> getId() {
		return TYPE;
	}
}
