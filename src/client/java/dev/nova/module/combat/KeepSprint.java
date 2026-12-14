package dev.nova.module.combat;

import dev.nova.module.Category;
import dev.nova.module.Module;
import net.minecraft.client.player.LocalPlayer;

/** Evita que el sprint se corte al golpear a alguien, mientras sigas apretando avanzar. */
public class KeepSprint extends Module {
	public KeepSprint() {
		super("KeepSprint", "El sprint no se corta al atacar mientras avances.", Category.COMBAT);
	}

	@Override
	public void onTick() {
		LocalPlayer player = mc.player;
		if (player.input.forwardImpulse > 0.0F && !player.isUsingItem() && !player.horizontalCollision
				&& player.getFoodData().getFoodLevel() > 6) {
			player.setSprinting(true);
		}
	}
}
