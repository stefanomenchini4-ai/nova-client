package dev.nova.module.player;

import dev.nova.module.Category;
import dev.nova.module.Module;

public class Creative extends Module {
	public Creative() {
		super("Creative", "Ejecuta /gamemode creative (requiere trucos u OP).", Category.PLAYER);
	}

	@Override
	protected void onEnable() {
		send("gamemode creative");
	}

	@Override
	protected void onDisable() {
		send("gamemode survival");
	}

	private void send(String command) {
		if (mc.player != null) {
			mc.player.connection.sendCommand(command);
		}
	}
}
