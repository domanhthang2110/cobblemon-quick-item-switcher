package com.yukami.cobblemonitemswitcher.net.payload;

import com.yukami.cobblemonitemswitcher.CobblemonQuickItemSwitcher;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record PcCursorSyncPayload(ItemStack cursorStack) implements CustomPayload {
	public static final Id<PcCursorSyncPayload> TYPE = new Id<>(Identifier.of(CobblemonQuickItemSwitcher.MOD_ID, "pc_cursor_sync"));
	public static final PacketCodec<RegistryByteBuf, PcCursorSyncPayload> CODEC = CustomPayload.codecOf(PcCursorSyncPayload::write, PcCursorSyncPayload::new);

	private PcCursorSyncPayload(RegistryByteBuf buffer) {
		this(ItemStack.OPTIONAL_PACKET_CODEC.decode(buffer));
	}

	private void write(RegistryByteBuf buffer) {
		ItemStack.OPTIONAL_PACKET_CODEC.encode(buffer, cursorStack == null ? ItemStack.EMPTY : cursorStack);
	}

	@Override
	public Id<? extends CustomPayload> getId() {
		return TYPE;
	}
}
