package com.yukami.cobblemonitemswitcher.net;

import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ServerPcCursorStore {
	private static final Map<UUID, ItemStack> CURSORS = new ConcurrentHashMap<>();

	private ServerPcCursorStore() {
	}

	public static ItemStack get(ServerPlayerEntity player) {
		return CURSORS.getOrDefault(player.getUuid(), ItemStack.EMPTY).copy();
	}

	public static void set(ServerPlayerEntity player, ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			CURSORS.remove(player.getUuid());
		} else {
			CURSORS.put(player.getUuid(), stack.copy());
		}
	}

	public static void clear(ServerPlayerEntity player) {
		CURSORS.remove(player.getUuid());
	}
}
