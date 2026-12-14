package dev.nova.module.movement;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.setting.BooleanSetting;

/** No te frena usar un ítem (comer, arco, escudo), ni las telarañas, el soul sand o la miel. Solo en tu cliente. */
public class NoSlowdown extends Module {
	public static NoSlowdown INSTANCE;

	private final BooleanSetting items = add(new BooleanSetting("Items", true));
	private final BooleanSetting webs = add(new BooleanSetting("Webs", true));
	private final BooleanSetting blocks = add(new BooleanSetting("Soul sand / miel", true));

	public NoSlowdown() {
		super("NoSlowdown", "Evita la lentitud al usar ítems y al pisar telarañas, soul sand o miel (en un servidor se nota).", Category.MOVEMENT);
		INSTANCE = this;
	}

	public boolean items() {
		return items.get();
	}

	public boolean webs() {
		return webs.get();
	}

	public boolean blocks() {
		return blocks.get();
	}
}
