package dev.nova.module.movement;

import dev.nova.module.Category;
import dev.nova.module.Module;
import net.minecraft.client.player.LocalPlayer;

public class AutoSprint extends Module {
	public AutoSprint() {
		super("AutoSprint", "Corrés automáticamente al avanzar.", Category.MOVEMENT);
	}

	@Override
	public void onTick() {
		LocalPlayer player = mc.player;
		if (player.input.forwardImpulse > 0.0F && !player.horizontalCollision
				&& !player.isUsingItem() && !player.isShiftKeyDown()) {
			player.setSprinting(true);
		}
	}
}
