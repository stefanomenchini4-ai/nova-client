package dev.nova.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.List;

/** Ajuste de opción múltiple: guarda un índice y expone el texto de la opción elegida. */
public class ListSetting extends Setting {
	private final List<String> options;
	private int index;

	public ListSetting(String name, List<String> options, int defaultIndex) {
		super(name);
		this.options = options;
		this.index = Math.max(0, Math.min(defaultIndex, options.size() - 1));
	}

	public String get() {
		return options.get(index);
	}

	public int getIndex() {
		return index;
	}

	public void next() {
		index = (index + 1) % options.size();
	}

	public void previous() {
		index = (index - 1 + options.size()) % options.size();
	}

	@Override
	public JsonElement serialize() {
		return new JsonPrimitive(index);
	}

	@Override
	public void deserialize(JsonElement element) {
		if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
			int value = element.getAsInt();
			if (value >= 0 && value < options.size()) {
				index = value;
			}
		}
	}
}
