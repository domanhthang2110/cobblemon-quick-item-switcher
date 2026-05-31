package com.yukami.cobblemonitemswitcher.client.mixin;

import com.cobblemon.mod.common.api.storage.pc.PCPosition;
import com.cobblemon.mod.common.api.storage.party.PartyPosition;
import com.cobblemon.mod.common.client.gui.pc.BoxStorageSlot;
import com.cobblemon.mod.common.client.gui.pc.PCGUI;
import com.cobblemon.mod.common.client.gui.pc.PartyStorageSlot;
import com.cobblemon.mod.common.client.gui.pc.StorageWidget;
import com.yukami.cobblemonitemswitcher.client.PcItemCursorState;
import com.yukami.cobblemonitemswitcher.net.payload.PcSwapHeldItemPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.ArrayList;

@Mixin(value = StorageWidget.class, remap = false)
public abstract class StorageWidgetMixin {
	@Shadow @Final private ArrayList<BoxStorageSlot> boxSlots;
	@Shadow @Final private ArrayList<PartyStorageSlot> partySlots;
	@Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true, remap = true)
	private void cobblemonQuickItemSwitcher$rightClickHeldItem(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
		if (button != 1) {
			return;
		}
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.currentScreen instanceof PCGUI pcgui && pcgui.getStorage().getGrabbedSlot() != null) {
			return;
		}
		for (BoxStorageSlot slot : boxSlots) {
			if (!slot.isHovered((int) mouseX, (int) mouseY) || slot.getPokemon() == null) {
				continue;
			}
			PCPosition position = slot.getPosition();
			ClientPlayNetworking.send(new PcSwapHeldItemPayload(slot.getPokemon().getUuid(), position.getBox(), position.getSlot()));
			cir.setReturnValue(true);
			return;
		}
		for (PartyStorageSlot slot : partySlots) {
			if (!slot.isHovered((int) mouseX, (int) mouseY) || slot.getPokemon() == null) {
				continue;
			}
			PartyPosition position = slot.getPosition();
			ClientPlayNetworking.send(new PcSwapHeldItemPayload(slot.getPokemon().getUuid(), -1, position.getSlot()));
			cir.setReturnValue(true);
			return;
		}
	}

	@Inject(method = "onStorageSlotClicked", at = @At("HEAD"), cancellable = true)
	private void cobblemonQuickItemSwitcher$onStorageSlotClicked(net.minecraft.client.gui.widget.ButtonWidget button, CallbackInfo ci) {
		if (PcItemCursorState.hasCarriedStack()) {
			ci.cancel();
		}
	}
}
