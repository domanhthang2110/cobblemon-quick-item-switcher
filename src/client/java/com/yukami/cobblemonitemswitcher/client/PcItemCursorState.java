package com.yukami.cobblemonitemswitcher.client;

import net.minecraft.item.ItemStack;

public final class PcItemCursorState {
	private static ItemStack carriedStack = ItemStack.EMPTY;

	private PcItemCursorState() {
	}

	public static ItemStack getCarriedStack() {
		return carriedStack;
	}

	public static void setCarriedStack(ItemStack stack) {
		carriedStack = stack == null ? ItemStack.EMPTY : stack.copy();
	}

	public static boolean hasCarriedStack() {
		return !carriedStack.isEmpty();
	}

	public static void clear() {
		carriedStack = ItemStack.EMPTY;
	}
}
