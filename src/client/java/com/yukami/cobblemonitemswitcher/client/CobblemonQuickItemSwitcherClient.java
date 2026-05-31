package com.yukami.cobblemonitemswitcher.client;

import com.cobblemon.mod.common.client.gui.pc.PCGUI;
import com.yukami.cobblemonitemswitcher.net.payload.PcCursorSyncPayload;
import com.yukami.cobblemonitemswitcher.net.payload.PcReturnCursorPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;

public class CobblemonQuickItemSwitcherClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		ClientPlayNetworking.registerGlobalReceiver(PcCursorSyncPayload.TYPE, (payload, context) -> context.client().execute(() -> {
			PcItemCursorState.setCarriedStack(payload.cursorStack());
		}));

		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			if (screen instanceof PCGUI) {
				ScreenEvents.remove(screen).register(removedScreen -> {
					if (PcItemCursorState.hasCarriedStack()) {
						ClientPlayNetworking.send(PcReturnCursorPayload.INSTANCE);
						PcItemCursorState.clear();
					}
				});
			}
		});
	}
}