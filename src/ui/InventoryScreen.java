package ui;

import java.util.List;

import org.joml.Vector4f;

import items.Inventory;
import items.ItemDefinition;
import renderEngine.DisplayManager;

public class InventoryScreen {

	private static final int COLUMNS = 4;
	private static final float SLOT_WIDTH = 170;
	private static final float SLOT_HEIGHT = 70;
	private static final float GAP = 10;
	private static final float PADDING = 20;
	private static final float HEADER_HEIGHT = 60; // space for the title and hint above the slots

	private static final float TITLE_SIZE = 28;
	private static final float HINT_SIZE = 16;
	private static final float NAME_SIZE = 18;
	private static final float COUNT_SIZE = 18;

	private static final Vector4f DIM_COLOUR = new Vector4f(0, 0, 0, 0.35f);
	private static final Vector4f PANEL_COLOUR = new Vector4f(0.08f, 0.08f, 0.08f, 0.9f);
	private static final Vector4f SLOT_COLOUR = new Vector4f(1, 1, 1, 0.08f);
	private static final Vector4f HOVER_COLOUR = new Vector4f(1, 1, 1, 0.2f);
	private static final Vector4f SELECTED_COLOUR = new Vector4f(1, 0.85f, 0.3f, 0.45f);
	private static final Vector4f COUNT_COLOUR = new Vector4f(1, 0.85f, 0.3f, 1);
	private static final Vector4f HINT_COLOUR = new Vector4f(1, 1, 1, 0.6f);

	private boolean open = false;

	public void toggle() { open = !open; }
	public void close() { open = false; }
	public boolean isOpen() { return open; }

	public void render(UIRenderer ui, Inventory inventory, ItemDefinition selectedType, float mouseX, float mouseY) {
		if (!open) return;

		List<ItemDefinition> items = inventory.getOwnedItems();
		ItemDefinition hovered = getSlotAt(inventory, mouseX, mouseY);

		float panelX = getPanelX();
		float panelY = getPanelY(items.size());
		float panelWidth = getPanelWidth();

		ui.drawRect(0, 0, DisplayManager.getWidth(), DisplayManager.getHeight(), DIM_COLOUR);
		ui.drawRect(panelX, panelY, panelWidth, getPanelHeight(items.size()), PANEL_COLOUR);

		drawCentred(ui, "Inventory", panelX, panelWidth, panelY + PADDING, TITLE_SIZE, UIRenderer.WHITE);
		String hint = items.isEmpty() ? "You don't own any items" : "Click an item to place it - E to close";
		drawCentred(ui, hint, panelX, panelWidth, panelY + PADDING + TITLE_SIZE + 4, HINT_SIZE, HINT_COLOUR);

		for (int i = 0; i < items.size(); i++) {
			ItemDefinition item = items.get(i);
			float x = getSlotX(i);
			float y = getSlotY(i, items.size());

			Vector4f background = SLOT_COLOUR;
			if (item == selectedType) background = SELECTED_COLOUR;
			else if (item == hovered) background = HOVER_COLOUR;
			ui.drawRect(x, y, SLOT_WIDTH, SLOT_HEIGHT, background);

			drawCentred(ui, item.name(), x, SLOT_WIDTH, y + 12, NAME_SIZE, UIRenderer.WHITE);
			drawCentred(ui, "x" + inventory.getCount(item), x, SLOT_WIDTH, y + 40, COUNT_SIZE, COUNT_COLOUR);
		}
	}

	public ItemDefinition getSlotAt(Inventory inventory, float mouseX, float mouseY) {
		if (!open) return null;

		List<ItemDefinition> items = inventory.getOwnedItems();
		for (int i = 0; i < items.size(); i++) {
			float x = getSlotX(i);
			float y = getSlotY(i, items.size());
			if (mouseX >= x && mouseX <= x + SLOT_WIDTH && mouseY >= y && mouseY <= y + SLOT_HEIGHT) {
				return items.get(i);
			}
		}
		return null;
	}

	private void drawCentred(UIRenderer ui, String text, float boxX, float boxWidth, float y, float size, Vector4f colour) {
		float x = boxX + (boxWidth - ui.getTextWidth(text, size)) / 2;
		ui.drawText(text, x, y, size, colour);
	}

	private float getSlotX(int index) {
		return getPanelX() + PADDING + (index % COLUMNS) * (SLOT_WIDTH + GAP);
	}

	private float getSlotY(int index, int itemCount) {
		return getPanelY(itemCount) + PADDING + HEADER_HEIGHT + (index / COLUMNS) * (SLOT_HEIGHT + GAP);
	}

	private int getRows(int itemCount) {
		return Math.max(1, (itemCount + COLUMNS - 1) / COLUMNS); // round up, keep one empty row when there are no items
	}

	private float getPanelWidth() {
		return COLUMNS * SLOT_WIDTH + (COLUMNS - 1) * GAP + 2 * PADDING;
	}

	private float getPanelHeight(int itemCount) {
		int rows = getRows(itemCount);
		return HEADER_HEIGHT + rows * SLOT_HEIGHT + (rows - 1) * GAP + 2 * PADDING;
	}

	private float getPanelX() {
		return (DisplayManager.getWidth() - getPanelWidth()) / 2;
	}

	private float getPanelY(int itemCount) {
		return (DisplayManager.getHeight() - getPanelHeight(itemCount)) / 2;
	}
}
