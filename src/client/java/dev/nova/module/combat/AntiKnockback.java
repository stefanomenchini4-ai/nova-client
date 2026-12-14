package dev.nova.module.combat;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.setting.NumberSetting;

public class AntiKnockback extends Module {
	public static AntiKnockback INSTANCE;

	private final NumberSetting reduction = add(new NumberSetting("Reduction %", 60, 0, 100, 5));

	public AntiKnockback() {
		super("AntiKnockback", "Reduce el empuje que recibís al ser golpeado.", Category.COMBAT);
		INSTANCE = this;
	}

	/** Fracción (0 a 1) del empuje a quitar; usado por el mixin de LivingEntity. */
	public double reductionFraction() {
		return Math.max(0.0, Math.min(1.0, reduction.get() / 100.0));
	}
}
