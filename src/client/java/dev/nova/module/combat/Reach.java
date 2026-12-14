package dev.nova.module.combat;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.setting.NumberSetting;

/**
 * Alcance extendido hasta 6 bloques (el máximo que acepta un servidor vanilla para interactuar). "Distance" es el
 * alcance para bloques; con Distance mayor a 3, a las entidades les llegás hasta 6. No manda nada raro al servidor:
 * si un servidor tiene su propio límite menor, el golpe simplemente no cuenta.
 */
public class Reach extends Module {
	public static Reach INSTANCE;

	private final NumberSetting distance = add(new NumberSetting("Distance", 5.0, 3.0, 6.0, 0.5));

	public Reach() {
		super("Reach", "Alcance de hasta 6 bloques: bloques según Distance, entidades hasta 6 si Distance > 3.", Category.COMBAT);
		INSTANCE = this;
	}

	public double distance() {
		return distance.get();
	}
}
