package dev.nova.module.player;

import dev.nova.module.Category;
import dev.nova.module.Module;
import net.minecraft.client.gui.screens.DeathScreen;

public class AutoRespawn extends Module {
	public AutoRespawn() {
		super("AutoRespawn", "Reaparece automáticamente al morir.", Category.PLAYER);
	}

	@Override
	public void onTick() {
		if (mc.screen instanceof DeathScreen && mc.player.isDeadOrDying()) {
			mc.player.respawn();
		}
	}
}
