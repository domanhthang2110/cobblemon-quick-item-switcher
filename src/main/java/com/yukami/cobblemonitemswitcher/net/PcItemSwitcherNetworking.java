package com.yukami.cobblemonitemswitcher.net;

import com.cobblemon.mod.common.api.storage.pc.PCPosition;
import com.cobblemon.mod.common.api.storage.pc.link.PCLinkManager;
import com.cobblemon.mod.common.api.tags.CobblemonItemTags;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.yukami.cobblemonitemswitcher.net.payload.PcCursorSyncPayload;
import com.yukami.cobblemonitemswitcher.net.payload.PcInventoryClickPayload;
import com.yukami.cobblemonitemswitcher.net.payload.PcReturnCursorPayload;
import com.yukami.cobblemonitemswitcher.net.payload.PcSwapHeldItemPayload;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;

public final class PcItemSwitcherNetworking {

	private PcItemSwitcherNetworking() {
	}

	public static void registerServerReceivers() {
		ServerPlayNetworking.registerGlobalReceiver(PcInventoryClickPayload.TYPE, (payload, context) -> context.server().execute(() -> handleInventoryClick(context.player(), payload.slotIndex(), payload.button())));
		ServerPlayNetworking.registerGlobalReceiver(PcSwapHeldItemPayload.TYPE, (payload, context) -> context.server().execute(() -> handleSwapHeldItem(context.player(), payload)));
		ServerPlayNetworking.registerGlobalReceiver(PcReturnCursorPayload.TYPE, (payload, context) -> context.server().execute(() -> handleReturnCursor(context.player())));

		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			ServerPlayerEntity player = handler.getPlayer();
			returnCursorToInventoryOrDrop(player);
		});

		// Inventory is cleared on respawn, so the cursor item must be dropped instead of reinserted.
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
			if (entity instanceof ServerPlayerEntity player) {
				ItemStack cursor = ServerPcCursorStore.get(player);
				if (!cursor.isEmpty()) {
					player.dropItem(cursor, false);
					ServerPcCursorStore.clear(player);
				}
			}
		});
	}

	public static void registerPayloads() {
		PayloadTypeRegistry.playC2S().register(PcInventoryClickPayload.TYPE, PcInventoryClickPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(PcSwapHeldItemPayload.TYPE, PcSwapHeldItemPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(PcReturnCursorPayload.TYPE, PcReturnCursorPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(PcCursorSyncPayload.TYPE, PcCursorSyncPayload.CODEC);
	}

	private static void handleInventoryClick(ServerPlayerEntity serverPlayer, int slotIndex, int button) {
		PlayerInventory inventory = serverPlayer.getInventory();
		if (slotIndex < 0 || slotIndex >= inventory.main.size()) {
			sync(serverPlayer);
			return;
		}

		ItemStack cursor = ServerPcCursorStore.get(serverPlayer);
		ItemStack slot = inventory.getStack(slotIndex);

		if (button == 0) {
			if (cursor.isEmpty()) {
				if (!slot.isEmpty()) {
					ServerPcCursorStore.set(serverPlayer, slot.copy());
					inventory.setStack(slotIndex, ItemStack.EMPTY);
				}
			} else if (slot.isEmpty()) {
				inventory.setStack(slotIndex, cursor.copy());
				ServerPcCursorStore.clear(serverPlayer);
			} else if (ItemStack.areItemsAndComponentsEqual(cursor, slot) && slot.getCount() < slot.getMaxCount()) {
				int move = Math.min(cursor.getCount(), slot.getMaxCount() - slot.getCount());
				slot.increment(move);
				cursor.decrement(move);
				if (cursor.isEmpty()) {
					ServerPcCursorStore.clear(serverPlayer);
				} else {
					ServerPcCursorStore.set(serverPlayer, cursor);
				}
			} else {
				inventory.setStack(slotIndex, cursor.copy());
				ServerPcCursorStore.set(serverPlayer, slot.copy());
			}
		} else if (button == 1) {
			if (cursor.isEmpty()) {
				if (!slot.isEmpty()) {
					int take = (slot.getCount() + 1) / 2;
					if (take > 0) {
						ItemStack picked = slot.split(take);
						ServerPcCursorStore.set(serverPlayer, picked);
					}
				}
			} else if (slot.isEmpty()) {
				ItemStack place = cursor.copyWithCount(1);
				inventory.setStack(slotIndex, place);
				cursor.decrement(1);
				if (cursor.isEmpty()) {
					ServerPcCursorStore.clear(serverPlayer);
				} else {
					ServerPcCursorStore.set(serverPlayer, cursor);
				}
			} else if (ItemStack.areItemsAndComponentsEqual(cursor, slot) && slot.getCount() < slot.getMaxCount()) {
				slot.increment(1);
				cursor.decrement(1);
				if (cursor.isEmpty()) {
					ServerPcCursorStore.clear(serverPlayer);
				} else {
					ServerPcCursorStore.set(serverPlayer, cursor);
				}
			}
		}

		inventory.markDirty();
		sync(serverPlayer);
	}

	private static void handleSwapHeldItem(ServerPlayerEntity serverPlayer, PcSwapHeldItemPayload payload) {
		Pokemon pokemon = null;
		if (payload.box() >= 0) {
			PCPosition position = new PCPosition(payload.box(), payload.slot());
			var pc = PCLinkManager.INSTANCE.getPC(serverPlayer);
			if (pc == null || !pc.isValidPosition(position)) {
				sync(serverPlayer);
				return;
			}
			pokemon = pc.get(position);
		} else {
			var party = com.cobblemon.mod.common.Cobblemon.INSTANCE.getStorage().getParty(serverPlayer);
			if (payload.slot() < 0 || payload.slot() >= party.size()) {
				sync(serverPlayer);
				return;
			}
			pokemon = party.get(payload.slot());
		}

		if (pokemon == null || !pokemon.getUuid().equals(payload.pokemonId())) {
			sync(serverPlayer);
			return;
		}

		ItemStack cursor = ServerPcCursorStore.get(serverPlayer);
		ItemStack held = pokemon.heldItem();

		if (cursor.isEmpty() && held.isEmpty()) {
			sync(serverPlayer);
			return;
		}

		if (!cursor.isEmpty() && !isAllowedHeldItem(cursor)) {
			sync(serverPlayer);
			return;
		}

		if (!cursor.isEmpty() && !held.isEmpty() && cursor.getCount() > 1) {
			sync(serverPlayer);
			return;
		}

		ItemStack giving = cursor.isEmpty() ? ItemStack.EMPTY : cursor.copyWithCount(1);
		ItemStack returned = pokemon.swapHeldItem(giving, false, false);

		if (cursor.isEmpty()) {
			ServerPcCursorStore.set(serverPlayer, returned);
		} else if (returned.isEmpty()) {
			cursor.decrement(1);
			ServerPcCursorStore.set(serverPlayer, cursor);
		} else {
			ServerPcCursorStore.set(serverPlayer, returned);
		}

		sync(serverPlayer);
	}

	private static void handleReturnCursor(ServerPlayerEntity serverPlayer) {
		ItemStack cursor = ServerPcCursorStore.get(serverPlayer);
		if (!cursor.isEmpty()) {
			safeInsertOrDrop(serverPlayer, cursor);
			ServerPcCursorStore.clear(serverPlayer);
			serverPlayer.currentScreenHandler.sendContentUpdates();
		}
		ServerPlayNetworking.send(serverPlayer, new PcCursorSyncPayload(ItemStack.EMPTY));
	}

	private static boolean isAllowedHeldItem(ItemStack stack) {
		var blacklist = Registries.ITEM.getEntryList(CobblemonItemTags.BLACKLISTED_ITEMS_TO_HOLD).orElse(null);
		var whitelist = Registries.ITEM.getEntryList(CobblemonItemTags.WHITELISTED_ITEMS_TO_HOLD).orElse(null);
		boolean blacklisted = blacklist != null && blacklist.iterator().hasNext() && stack.isIn(CobblemonItemTags.BLACKLISTED_ITEMS_TO_HOLD);
		boolean whitelisted = whitelist == null || !whitelist.iterator().hasNext() || stack.isIn(CobblemonItemTags.WHITELISTED_ITEMS_TO_HOLD);
		return !blacklisted && whitelisted;
	}

	private static void returnCursorToInventoryOrDrop(ServerPlayerEntity player) {
		ItemStack cursor = ServerPcCursorStore.get(player);
		if (!cursor.isEmpty()) {
			safeInsertOrDrop(player, cursor);
			ServerPcCursorStore.clear(player);
		}
	}

	// PlayerInventory.insertStack can empty the passed stack even when insertion fails.
	private static void safeInsertOrDrop(ServerPlayerEntity player, ItemStack stack) {
		if (stack.isEmpty()) return;
		ItemStack remainder = stack.copy();
		PlayerInventory inv = player.getInventory();
		inv.insertStack(remainder);
		if (!remainder.isEmpty()) {
			player.dropItem(remainder, false);
		}
		inv.markDirty();
	}

	private static void sync(ServerPlayerEntity player) {
		ServerPlayNetworking.send(player, new PcCursorSyncPayload(ServerPcCursorStore.get(player)));
		player.currentScreenHandler.sendContentUpdates();
	}
}
