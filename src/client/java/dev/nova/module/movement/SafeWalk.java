package dev.nova.module.movement;

import dev.nova.module.Category;
import dev.nova.module.Module;

/** No te caés por los bordes: se comporta como si estuvieras agachado al borde, pero sin ir lento. */
public class SafeWalk extends Module {
	public static SafeWalk INSTANCE;

	public SafeWalk() {
		super("SafeWalk", "No te caés al caminar por el borde de un bloque (sin necesidad de agacharte).", Category.MOVEMENT);
		INSTANCE = this;
	}
}
