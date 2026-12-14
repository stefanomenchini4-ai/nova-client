package dev.nova.module.combat;

import dev.nova.module.Category;
import dev.nova.module.Module;

/** Quita la pausa de medio segundo que el juego te impone después de golpear al aire. */
public class NoMissDelay extends Module {
	public static NoMissDelay INSTANCE;

	public NoMissDelay() {
		super("NoMissDelay", "Sin pausa después de fallar un golpe al aire.", Category.COMBAT);
		INSTANCE = this;
	}
}
