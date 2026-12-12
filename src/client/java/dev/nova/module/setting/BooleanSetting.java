package dev.nova.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class BooleanSetting extends Setting {
	private boolean value;

	public BooleanSetting(String name, boolean defaultValue) {
		super(name);
		this.value = defaultValue;
	}

	public boolean get() {
		return value;
	}

	public void set(boolean value) {
		this.value = value;
	}

	public void toggle() {
		this.value = !this.value;
	}

	@Override
	public JsonElement serialize() {
		return new JsonPrimitive(value);
	}

	@Override
	public void deserialize(JsonElement element) {
		if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isBoolean()) {
			this.value = element.getAsBoolean();
		}
	}
}
