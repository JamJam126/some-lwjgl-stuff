package ui;

import java.util.List;

import org.joml.Vector4f;

import items.Inventory;
import items.ItemDefinition;
import items.Items;
import renderEngine.DisplayManager;

public class ShopScreen {

	private static final int COLUMNS = 4;
	private static final float SLOT_WIDTH = 170;
	private static final float SLOT_HEIGHT = 80;
	private static final float GAP = 10;
	private static final float PADDING = 20;
	private static final float HEADER_HEIGHT = 60; // space for the title and hint above the slots

	private static final float TITLE_SIZE = 28;
	private static final float HINT_SIZE = 16;
	private static final float NAME_SIZE = 18;
	private static final float PRICE_SIZE = 18;
	private static final float OWNED_SIZE = 14;

	private static final Vector4f DIM_COLOUR = new Vector4f(0, 0, 0, 0.35f);
	private static final Vector4f PANEL_COLOUR = new Vector4f(0.08f, 0.08f, 0.08f, 0.9f);
	private static final Vector4f SLOT_COLOUR = new Vector4f(1, 1, 1, 0.08f);
	private static final Vector4f HOVER_COLOUR = new Vector4f(1, 1, 1, 0.2f);
	private static final Vector4f PRICE_COLOUR = new Vector4f(1, 0.85f, 0.3f, 1);
	private static final Vector4f TOO_EXPENSIVE_COLOUR = new Vector4f(1, 0.35f, 0.35f, 1);
	private static final Vector4f FADED_COLOUR = new Vector4f(1, 1, 1, 0.4f);
	private static final Vector4f HINT_COLOUR = new Vector4f(1, 1, 1, 0.6f);

	private static final List<ItemDefinition> ITEMS = Items.ALL;

	private boolean open = false;

	public void toggle() { open = !open; }
	public void close() { open = false; }
	public boolean isOpen() { return open; }

	public void render(UIRenderer ui, Inventory inventory, int money, float mouseX, float mouseY) {
		if (!open) return;

		ItemDefinition hovered = getSlotAt(mouseX, mouseY);

		float panelX = getPanelX();
		float panelY = getPanelY();
		float panelWidth = getPanelWidth();

		ui.drawRect(0, 0, DisplayManager.getWidth(), DisplayManager.getHeight(), DIM_COLOUR);
		ui.drawRect(panelX, panelY, panelWidth, getPanelHeight(), PANEL_COLOUR);

		drawCentred(ui, "Shop", panelX, panelWidth, panelY + PADDING, TITLE_SIZE, UIRenderer.WHITE);
		drawCentred(ui, "Click an item to buy it - B to close", panelX, panelWidth, panelY + PADDING + TITLE_SIZE + 4, HINT_SIZE, HINT_COLOUR);

		for (int i = 0; i < ITEMS.size(); i++) {
			ItemDefinition item = ITEMS.get(i);
			float x = getSlotX(i);
			float y = getSlotY(i);
			boolean canAfford = money >= item.price();

			ui.drawRect(x, y, SLOT_WIDTH, SLOT_HEIGHT, item == hovered ? HOVER_COLOUR : SLOT_COLOUR);

			// Items the player can't afford are faded, with the price in red
			drawCentred(ui, item.name(), x, SLOT_WIDTH, y + 10, NAME_SIZE, canAfford ? UIRenderer.WHITE : FADED_COLOUR);
			drawCentred(ui, "$" + item.price(), x, SLOT_WIDTH, y + 34, PRICE_SIZE, canAfford ? PRICE_COLOUR : TOO_EXPENSIVE_COLOUR);
			drawCentred(ui, "Owned: " + inventory.getCount(item), x, SLOT_WIDTH, y + 58, OWNED_SIZE, HINT_COLOUR);
		}
	}

	public ItemDefinition getSlotAt(float mouseX, float mouseY) {
		if (!open) return null;

		for (int i = 0; i < ITEMS.size(); i++) {
			float x = getSlotX(i);
			float y = getSlotY(i);
			if (mouseX >= x && mouseX <= x + SLOT_WIDTH && mouseY >= y && mouseY <= y + SLOT_HEIGHT) {
				return ITEMS.get(i);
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

	private float getSlotY(int index) {
		return getPanelY() + PADDING + HEADER_HEIGHT + (index / COLUMNS) * (SLOT_HEIGHT + GAP);
	}

	private int getRows() {
		return (ITEMS.size() + COLUMNS - 1) / COLUMNS; // round up
	}

	private float getPanelWidth() {
		return COLUMNS * SLOT_WIDTH + (COLUMNS - 1) * GAP + 2 * PADDING;
	}

	private float getPanelHeight() {
		int rows = getRows();
		return HEADER_HEIGHT + rows * SLOT_HEIGHT + (rows - 1) * GAP + 2 * PADDING;
	}

	private float getPanelX() {
		return (DisplayManager.getWidth() - getPanelWidth()) / 2;
	}

	private float getPanelY() {
		return (DisplayManager.getHeight() - getPanelHeight()) / 2;
	}
}
