package dev.nova.module.render;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.setting.NumberSetting;

public class Zoom extends Module {
	public static Zoom INSTANCE;

	private final NumberSetting factor = add(new NumberSetting("Factor", 3.0, 1.5, 10.0, 0.5));

	public Zoom() {
		super("Zoom", "Acerca la vista. Asignale una tecla con click medio.", Category.RENDER);
		INSTANCE = this;
	}

	public double factor() {
		return factor.get();
	}
}
