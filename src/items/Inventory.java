package items;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Inventory {
	private final Map<ItemDefinition, Integer> counts = new LinkedHashMap<>(); 

	public int getCount(ItemDefinition item) {
		return counts.getOrDefault(item, 0);
	}

	public void add(ItemDefinition item, int amount) {
		counts.put(item, getCount(item) + amount);
	}

	public boolean take(ItemDefinition item) {
		if (getCount(item) == 0) {
			return false;
		}
			
		counts.put(item, getCount(item) - 1);
		return true;
	}

	public List<ItemDefinition> getOwnedItems() {
		List<ItemDefinition> items = new ArrayList<>();
		for (Map.Entry<ItemDefinition, Integer> entry : counts.entrySet()) {
			if (entry.getValue() > 0) {
				items.add(entry.getKey());
			}
		}

		return items;
	}
}
