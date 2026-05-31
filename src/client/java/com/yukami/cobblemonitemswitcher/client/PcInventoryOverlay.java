package com.yukami.cobblemonitemswitcher.client;

import com.cobblemon.mod.common.client.gui.pc.PCGUI;
import com.yukami.cobblemonitemswitcher.net.payload.PcInventoryClickPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

public final class PcInventoryOverlay {
    private static final Identifier INVENTORY_TEXTURE = Identifier.ofVanilla("textures/gui/container/inventory.png");
    private static final int TEXTURE_CROP_X      = 0;
    private static final int TEXTURE_CROP_Y      = 80;

    private static final int PANEL_WIDTH         = 176;
    private static final int PANEL_HEIGHT        = 86;

    private static final int SLOT_SIZE           = 18;
    private static final int SLOT_INNER_SIZE     = 16;
    private static final int SLOT_INNER_OFFSET   =  1;
    private static final int SLOTS_COLS          =  9;
    private static final int MAIN_ROWS           =  3;
    private static final int MAIN_SLOT_START     =  9;

    private static final int GRID_OFFSET_X       =  7;
    private static final int GRID_OFFSET_Y       =  3;
    private static final int HOTBAR_OFFSET_Y     = 61;

    private static final int PANEL_GAP = 0;

    private static final int CURSOR_ITEM_OFFSET  =  8;
    private static final float CURSOR_ITEM_Z     = 600.0F;

    private static final int HOVER_COLOR         = 0x80FFFFFF;

    public static boolean showInventory = false;

    public static final int INV_HEIGHT_EXTRA = PANEL_HEIGHT;

    private PcInventoryOverlay() {
    }

    public static int left(int screenWidth) {
        return (screenWidth - PANEL_WIDTH) / 2 - 3;
    }

    public static int top(int screenHeight) {
        return ((screenHeight - PCGUI.BASE_HEIGHT) / 2) + PCGUI.BASE_HEIGHT + PANEL_GAP;
    }

    public static void render(DrawContext graphics, int screenWidth, int screenHeight, int mouseX, int mouseY) {
        if (!showInventory) {
            return;
        }
        MinecraftClient minecraft = MinecraftClient.getInstance();
        if (minecraft.player == null) {
            return;
        }

        int left = left(screenWidth);
        int top  = top(screenHeight);
        PlayerInventory inventory = minecraft.player.getInventory();

        graphics.drawTexture(INVENTORY_TEXTURE, left, top, TEXTURE_CROP_X, TEXTURE_CROP_Y, PANEL_WIDTH, PANEL_HEIGHT);
        if (minecraft.currentScreen instanceof PCGUI pcgui && pcgui.getStorage().getGrabbedSlot() != null) {
            renderMainGrid(graphics, inventory, left, top, -1, -1, false);
            renderHotbar(graphics, inventory, left, top, -1, -1, false);
            return;
        }

        ItemStack hoveredStack = ItemStack.EMPTY;

        ItemStack fromMain   = renderMainGrid(graphics, inventory, left, top, mouseX, mouseY, true);
        ItemStack fromHotbar = renderHotbar(graphics, inventory, left, top, mouseX, mouseY, true);
        if (fromMain   != null) hoveredStack = fromMain;
        if (fromHotbar != null) hoveredStack = fromHotbar;

        ItemStack carried = PcItemCursorState.getCarriedStack();
        if (!carried.isEmpty()) {
            graphics.getMatrices().push();
            graphics.getMatrices().translate(0.0F, 0.0F, CURSOR_ITEM_Z);
            graphics.drawItem(carried, mouseX - CURSOR_ITEM_OFFSET, mouseY - CURSOR_ITEM_OFFSET);
            graphics.drawItemInSlot(minecraft.textRenderer, carried, mouseX - CURSOR_ITEM_OFFSET, mouseY - CURSOR_ITEM_OFFSET);
            graphics.getMatrices().pop();
        } else if (!hoveredStack.isEmpty()) {
            graphics.drawItemTooltip(minecraft.textRenderer, hoveredStack, mouseX, mouseY);
        }
    }

    private static ItemStack renderMainGrid(DrawContext graphics, PlayerInventory inventory,
                                            int left, int top, int mouseX, int mouseY, boolean interactive) {
        ItemStack hovered = null;
        for (int row = 0; row < MAIN_ROWS; row++) {
            for (int col = 0; col < SLOTS_COLS; col++) {
                int slotIndex = MAIN_SLOT_START + row * SLOTS_COLS + col;
                int x = left + GRID_OFFSET_X + col * SLOT_SIZE;
                int y = top  + GRID_OFFSET_Y + row * SLOT_SIZE;
                ItemStack stack = renderSlot(graphics, inventory, slotIndex, x, y, mouseX, mouseY, interactive);
                if (stack != null) hovered = stack;
            }
        }
        return hovered;
    }

    private static ItemStack renderHotbar(DrawContext graphics, PlayerInventory inventory,
                                          int left, int top, int mouseX, int mouseY, boolean interactive) {
        ItemStack hovered = null;
        int hotbarY = top + HOTBAR_OFFSET_Y;
        for (int col = 0; col < SLOTS_COLS; col++) {
            int x = left + GRID_OFFSET_X + col * SLOT_SIZE;
            ItemStack stack = renderSlot(graphics, inventory, col, x, hotbarY, mouseX, mouseY, interactive);
            if (stack != null) hovered = stack;
        }
        return hovered;
    }

    private static ItemStack renderSlot(DrawContext graphics, PlayerInventory inventory,
                                        int slotIndex, int x, int y, int mouseX, int mouseY, boolean interactive) {
        MinecraftClient minecraft = MinecraftClient.getInstance();
        int innerX = x + SLOT_INNER_OFFSET;
        int innerY = y + SLOT_INNER_OFFSET;

        boolean hovered = interactive && isInside(mouseX, mouseY, innerX, innerY, SLOT_INNER_SIZE, SLOT_INNER_SIZE);
        if (hovered) {
            graphics.fill(innerX, innerY, innerX + SLOT_INNER_SIZE, innerY + SLOT_INNER_SIZE, HOVER_COLOR);
        }

        ItemStack stack = inventory.getStack(slotIndex);
        if (!stack.isEmpty()) {
            graphics.drawItem(stack, innerX, innerY);
            graphics.drawItemInSlot(minecraft.textRenderer, stack, innerX, innerY);
            if (hovered) return stack;
        }
        return null;
    }

    public static boolean mouseClicked(int screenWidth, int screenHeight, double mouseX, double mouseY, int button) {
        if (!showInventory) {
            return false;
        }
        int slot = slotAt(screenWidth, screenHeight, mouseX, mouseY);
        if (slot < 0) {
            return false;
        }
        ClientPlayNetworking.send(new PcInventoryClickPayload(slot, button));
        return true;
    }

    private static int slotAt(int screenWidth, int screenHeight, double mouseX, double mouseY) {
        int left = left(screenWidth);
        int top  = top(screenHeight);

        for (int row = 0; row < MAIN_ROWS; row++) {
            for (int col = 0; col < SLOTS_COLS; col++) {
                int x = left + GRID_OFFSET_X + col * SLOT_SIZE + SLOT_INNER_OFFSET;
                int y = top  + GRID_OFFSET_Y + row * SLOT_SIZE + SLOT_INNER_OFFSET;
                if (isInside(mouseX, mouseY, x, y, SLOT_INNER_SIZE, SLOT_INNER_SIZE)) {
                    return MAIN_SLOT_START + row * SLOTS_COLS + col;
                }
            }
        }

        int hotbarY = top + HOTBAR_OFFSET_Y;
        for (int col = 0; col < SLOTS_COLS; col++) {
            int x = left + GRID_OFFSET_X + col * SLOT_SIZE + SLOT_INNER_OFFSET;
            int y = hotbarY + SLOT_INNER_OFFSET;
            if (isInside(mouseX, mouseY, x, y, SLOT_INNER_SIZE, SLOT_INNER_SIZE)) {
                return col;
            }
        }

        return -1;
    }

    private static boolean isInside(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }
}
