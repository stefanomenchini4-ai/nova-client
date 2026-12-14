package dev.nova.module.movement;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.setting.NumberSetting;

/**
 * Acelera (o frena) el reloj del cliente: el juego corre más rápido o más lento visto desde tu pantalla.
 * Solo cambia el ritmo de TU cliente; en un servidor, ir muy por encima de 1.0 se nota (movés más rápido que
 * lo permitido) y puede ser rechazado o detectado.
 */
public class GameTimer extends Module {
	public static GameTimer INSTANCE;

	private static long lastReal = Long.MIN_VALUE;
	private static double virtual;

	private final NumberSetting speed = add(new NumberSetting("Speed", 1.5, 0.1, 5.0, 0.1));

	public GameTimer() {
		super("Timer", "Cambia la velocidad del reloj del juego en tu cliente (1.0 = normal).", Category.MOVEMENT);
		INSTANCE = this;
	}

	/** Lo llama el mixin del reloj de Minecraft con la hora real; devuelve la hora "virtual" ya escalada. */
	public static long scale(long realNow) {
		if (lastReal == Long.MIN_VALUE) {
			lastReal = realNow;
			virtual = realNow;
			return realNow;
		}
		double factor = INSTANCE != null && INSTANCE.isEnabled() ? INSTANCE.speed.get() : 1.0;
		virtual += (realNow - lastReal) * factor;
		lastReal = realNow;
		return (long) virtual;
	}
}
