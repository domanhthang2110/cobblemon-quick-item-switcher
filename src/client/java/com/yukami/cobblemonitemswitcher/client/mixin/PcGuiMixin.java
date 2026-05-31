package com.yukami.cobblemonitemswitcher.client.mixin;

import com.cobblemon.mod.common.client.gui.pc.PCGUI;
import com.cobblemon.mod.common.client.gui.pc.IconButton;
import com.yukami.cobblemonitemswitcher.client.PcInventoryOverlay;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = PCGUI.class, remap = false)
public abstract class PcGuiMixin extends Screen {

	protected PcGuiMixin(Text title) {
		super(title);
	}

	@Unique
	private static final Identifier INVENTORY_BUTTON_TEXTURE =
			Identifier.of("cobblemon-quick-item-switcher", "textures/gui/pc_icon_inventory.png");

	@Inject(method = "init", at = @At("HEAD"), remap = true)
	private void cobblemonQuickItemSwitcher$initHead(CallbackInfo ci) {
		PCGUI self = (PCGUI) (Object) this;
		if (PcInventoryOverlay.showInventory) {
			self.height = self.height - PcInventoryOverlay.INV_HEIGHT_EXTRA;
		}
	}

	@Inject(method = "init", at = @At("TAIL"), remap = true)
	private void cobblemonQuickItemSwitcher$initTail(CallbackInfo ci) {
		PCGUI self = (PCGUI) (Object) this;
		int x = (self.width - PCGUI.BASE_WIDTH) / 2;
		int y = (self.height - PCGUI.BASE_HEIGHT) / 2;

		IconButton toggleButton = new IconButton(
				x + 234, y + 186,
				20, 20,
				INVENTORY_BUTTON_TEXTURE,
				null, null,
				"toggle_inventory",
				btn -> {
					int currentBox = self.getStorage().getBox();
					PcInventoryOverlay.showInventory = !PcInventoryOverlay.showInventory;
					((IconButton) btn).setHighlighted(PcInventoryOverlay.showInventory);
					// Reinitializing rebuilds Cobblemon's storage widget, so restore the live box afterward.
					int trueHeight = MinecraftClient.getInstance().getWindow().getScaledHeight();
					self.init(MinecraftClient.getInstance(), self.width, trueHeight);
					self.getStorage().setBox(currentBox);
				}
		);
		toggleButton.setHighlighted(PcInventoryOverlay.showInventory);

		this.addDrawableChild(toggleButton);
	}

	@Inject(method = "render", at = @At("TAIL"), remap = true)
	private void cobblemonQuickItemSwitcher$renderTail(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		PCGUI self = (PCGUI) (Object) this;
		PcInventoryOverlay.render(context, self.width, self.height, mouseX, mouseY);
	}

	@Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true, remap = true)
	private void cobblemonQuickItemSwitcher$mouseClickedHead(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
		PCGUI self = (PCGUI) (Object) this;
		if (self.getStorage().getGrabbedSlot() != null) {
			return;
		}
		if (PcInventoryOverlay.mouseClicked(self.width, self.height, mouseX, mouseY, button)) {
			cir.setReturnValue(true);
		}
	}
}
