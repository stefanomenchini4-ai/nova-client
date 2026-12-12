package dev.nova.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.Locale;

public class NumberSetting extends Setting {
	private double value;
	private final double min;
	private final double max;
	private final double step;

	public NumberSetting(String name, double defaultValue, double min, double max, double step) {
		super(name);
		this.min = min;
		this.max = max;
		this.step = step;
		this.value = defaultValue;
	}

	public double get() {
		return value;
	}

	public int getInt() {
		return (int) Math.round(value);
	}

	public double min() {
		return min;
	}

	public double max() {
		return max;
	}

	public void set(double newValue) {
		double snapped = Math.round((newValue - min) / step) * step + min;
		double rounded = Math.round(snapped * 10000.0) / 10000.0;
		this.value = Math.max(min, Math.min(max, rounded));
	}

	public String display() {
		int decimals = step >= 1.0 ? 0 : (step >= 0.1 ? 1 : 2);
		return String.format(Locale.ROOT, "%." + decimals + "f", value);
	}

	@Override
	public JsonElement serialize() {
		return new JsonPrimitive(value);
	}

	@Override
	public void deserialize(JsonElement element) {
		if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
			set(element.getAsDouble());
		}
	}
}
